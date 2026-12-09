package com.petadopt.petadoption.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.petadopt.petadoption.dto.PaymentOrderResponse;
import com.petadopt.petadoption.exception.BadRequestException;

// Razorpay se baat karne wali service: order banana aur payment verify karna
@Service
public class RazorpayService {

    private static final String API_URL = "https://api.razorpay.com/v1";

    // Keys application.properties se aati hain (GitHub par nahi jaati)
    @Value("${razorpay.key-id:}")
    private String keyId;

    @Value("${razorpay.key-secret:}")
    private String keySecret;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    // Step 1: Razorpay par order banao (amount rupees me, Razorpay ko paise me bhejte hain)
    public PaymentOrderResponse createOrder(int amountInRupees, String receipt) {

        checkKeys();

        long amountInPaise = amountInRupees * 100L;

        String body = "{\"amount\":" + amountInPaise
                + ",\"currency\":\"INR\",\"receipt\":\"" + receipt + "\"}";

        HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL + "/orders"))
                .header("Content-Type", "application/json")
                .header("Authorization", basicAuth())
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        String response = send(request);

        String orderId = find(response, "\"id\"\\s*:\\s*\"(order_[A-Za-z0-9]+)\"");

        if (orderId == null) {
            throw new BadRequestException("Could not create the payment order. Please try again");
        }

        return new PaymentOrderResponse(orderId, amountInPaise, "INR", keyId);
    }

    // Step 2: Payment ke baad check karo ki payment asli hai aur amount sahi hai
    public void verifyPayment(String orderId, String paymentId, String signature, int expectedRupees) {

        checkKeys();

        if (isBlank(orderId) || isBlank(paymentId) || isBlank(signature)) {
            throw new BadRequestException("Online payment details are missing");
        }

        if (!orderId.matches("^order_[A-Za-z0-9]+$")) {
            throw new BadRequestException("Invalid payment order");
        }

        // Signature = HMAC-SHA256 of "order_id|payment_id" with Key Secret
        String expectedSignature = hmacSha256(orderId + "|" + paymentId);

        boolean signatureMatches = MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8));

        if (!signatureMatches) {
            throw new BadRequestException("Payment verification failed. If money was deducted, please contact us");
        }

        // Razorpay par jo order bana tha, uski amount humari amount se match honi chahiye
        HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL + "/orders/" + orderId))
                .header("Authorization", basicAuth())
                .GET()
                .build();

        String response = send(request);

        String amount = find(response, "\"amount\"\\s*:\\s*(\\d+)");

        if (amount == null || Long.parseLong(amount) != expectedRupees * 100L) {
            throw new BadRequestException("Paid amount does not match the order amount");
        }
    }

    private String send(HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 401) {
                throw new BadRequestException(
                        "Razorpay keys are wrong. Check razorpay.key-id and razorpay.key-secret");
            }

            if (response.statusCode() >= 400) {
                String reason = find(response.body(), "\"description\"\\s*:\\s*\"([^\"]*)\"");
                throw new BadRequestException("Razorpay error: " + (reason != null ? reason : response.statusCode()));
            }

            return response.body();

        } catch (IOException e) {
            throw new BadRequestException("Could not reach Razorpay. Check the internet connection");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BadRequestException("Payment was interrupted. Please try again");
        }
    }

    private String hmacSha256(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (GeneralSecurityException e) {
            throw new BadRequestException("Could not verify the payment");
        }
    }

    private String basicAuth() {
        String credentials = keyId + ":" + keySecret;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    private String find(String text, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }

    private void checkKeys() {
        if (isBlank(keyId) || isBlank(keySecret)) {
            throw new BadRequestException(
                    "Razorpay keys are not set. Add razorpay.key-id and razorpay.key-secret in application.properties");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}