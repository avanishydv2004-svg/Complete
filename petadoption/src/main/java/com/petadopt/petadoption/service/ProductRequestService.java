package com.petadopt.petadoption.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petadopt.petadoption.dto.OrderItemRequest;
import com.petadopt.petadoption.dto.PaymentOrderRequest;
import com.petadopt.petadoption.dto.PaymentOrderResponse;
import com.petadopt.petadoption.dto.PaymentRequest;
import com.petadopt.petadoption.dto.ProductOrderCreateRequest;
import com.petadopt.petadoption.entity.Product;
import com.petadopt.petadoption.entity.ProductRequest;
import com.petadopt.petadoption.exception.BadRequestException;
import com.petadopt.petadoption.exception.ResourceNotFoundException;
import com.petadopt.petadoption.repository.ProductRepository;
import com.petadopt.petadoption.repository.ProductRequestRepository;
import com.petadopt.petadoption.repository.UserRepository;

@Service
public class ProductRequestService {

    private final ProductRequestRepository productRequestRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final RazorpayService razorpayService;

    public ProductRequestService(ProductRequestRepository productRequestRepository,
                                 ProductRepository productRepository,
                                 UserRepository userRepository,
                                 RazorpayService razorpayService) {
        this.productRequestRepository = productRequestRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.razorpayService = razorpayService;
    }

    // Step 1: Order form submit
    @Transactional
    public List<ProductRequest> createRequests(ProductOrderCreateRequest request) {

        userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + request.getUserId()));

        List<ProductRequest> saved = new ArrayList<>();

        for (OrderItemRequest item : request.getItems()) {

            Product product = productRepository.findById(item.getItemId())
                    .orElseThrow(() -> new BadRequestException(
                            "Product with id " + item.getItemId() + " is no longer available"));

            if (!"Available".equals(product.getStatus()) || product.getStock() < 1) {
                throw new BadRequestException(product.getName() + " is out of stock");
            }

            if (item.getQuantity() > product.getStock()) {
                throw new BadRequestException(
                        "Only " + product.getStock() + " " + product.getName() + " available");
            }

            ProductRequest order = new ProductRequest();
            order.setUserId(request.getUserId());

            // Product ka data aur price database se aata hai
            order.setProductId(product.getId());
            order.setProductName(product.getName());
            order.setProductImage(product.getImage());
            order.setUnitPrice(product.getFee());
            order.setQuantity(item.getQuantity());

            order.setFullName(request.getFullName());
            order.setEmail(request.getEmail());
            order.setMobile(request.getMobile());
            order.setAddress(request.getAddress());

            order.setStatus("Pending");
            order.setCreatedAt(System.currentTimeMillis());

            saved.add(productRequestRepository.save(order));
        }

        return saved;
    }

    // Step 2a: Razorpay order (total price database se nikalta hai)
    @Transactional(readOnly = true)
    public PaymentOrderResponse createPaymentOrder(PaymentOrderRequest request) {

        int total = 0;

        for (Long requestId : request.getRequestIds()) {
            ProductRequest order = getUnpaidRequest(requestId, request.getUserId());
            checkProductBeforePayment(order);
            total += order.getUnitPrice() * order.getQuantity();
        }

        String receipt = "order_" + request.getUserId() + "_" + System.currentTimeMillis();

        return razorpayService.createOrder(total, receipt);
    }

    // Step 2b: Payment (stock yahin kam hota hai)
    @Transactional
    public List<ProductRequest> pay(PaymentRequest request) {

        String mode = request.getPaymentMode();

        if (!"online".equals(mode) && !"cod".equals(mode)) {
            throw new BadRequestException("Payment mode must be online or cod");
        }

        // Online payment: pehle Razorpay ki signature aur amount check
        if ("online".equals(mode)) {
            int total = 0;

            for (Long requestId : request.getRequestIds()) {
                ProductRequest order = getUnpaidRequest(requestId, request.getUserId());
                total += order.getUnitPrice() * order.getQuantity();
            }

            razorpayService.verifyPayment(
                    request.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    request.getRazorpaySignature(),
                    total);
        }

        List<ProductRequest> result = new ArrayList<>();

        for (Long requestId : request.getRequestIds()) {

            ProductRequest order = getUnpaidRequest(requestId, request.getUserId());

            // Payment ke waqt dobara product, price aur stock check
            Product product = checkProductBeforePayment(order);

            int newStock = product.getStock() - order.getQuantity();
            product.setStock(newStock);

            if (newStock == 0) {
                product.setStatus("Out of Stock");
            }

            productRepository.save(product);

            order.setPaymentMode(mode);

            if ("online".equals(mode)) {
                // upi_id column me ab Razorpay ki payment id (pay_...) save hoti hai
                order.setUpiId(request.getRazorpayPaymentId());
                order.setPaymentStatus("Paid");
            } else {
                order.setPaymentStatus("Cash on Delivery");
            }

            result.add(productRequestRepository.save(order));
        }

        return result;
    }

    public List<ProductRequest> getAllRequests() {
        return productRequestRepository.findAllByOrderByIdDesc();
    }

    public List<ProductRequest> getUserRequests(Long userId) {
        return productRequestRepository.findByUserIdOrderByIdDesc(userId);
    }

    // Admin: "Delivered" button (ek baar hone ke baad kuch nahi badalta)
    @Transactional
    public ProductRequest markAsDelivered(Long id) {

        ProductRequest order = productRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product request not found with id " + id));

        if ("Delivered".equals(order.getStatus())) {
            return order;
        }

        if ("Cancelled".equals(order.getStatus())) {
            throw new BadRequestException("This order was cancelled by the user");
        }

        order.setStatus("Delivered");
        return productRequestRepository.save(order);
    }

    // User: "Cancel" button (sirf delivery se pehle, aur jab tak online paisa nahi gaya)
    @Transactional
    public ProductRequest cancelRequest(Long id, Long userId) {

        ProductRequest order = productRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product request not found with id " + id));

        if (!order.getUserId().equals(userId)) {
            throw new BadRequestException("This request does not belong to you");
        }

        // Dobara dabane par kuch nahi badalta
        if ("Cancelled".equals(order.getStatus())) {
            return order;
        }

        if ("Delivered".equals(order.getStatus())) {
            throw new BadRequestException("This order is already delivered, so it cannot be cancelled");
        }

        if ("Paid".equals(order.getPaymentStatus())) {
            throw new BadRequestException(
                    "Online paid orders cannot be cancelled here. Please contact the shelter");
        }

        // Cash on Delivery tha to payment ke waqt stock kam hua tha, wo wapas jodo
        if ("Cash on Delivery".equals(order.getPaymentStatus())) {
            productRepository.findById(order.getProductId()).ifPresent(product -> {
                product.setStock(product.getStock() + order.getQuantity());

                if ("Out of Stock".equals(product.getStatus())) {
                    product.setStatus("Available");
                }

                productRepository.save(product);
            });
        }

        order.setStatus("Cancelled");
        return productRequestRepository.save(order);
    }

    // Request mili, usi user ki hai, aur abhi payment nahi hua
    private ProductRequest getUnpaidRequest(Long requestId, Long userId) {

        ProductRequest order = productRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product request not found with id " + requestId));

        if (!order.getUserId().equals(userId)) {
            throw new BadRequestException("This request does not belong to you");
        }

        if ("Cancelled".equals(order.getStatus())) {
            throw new BadRequestException("Request " + requestId + " was cancelled");
        }

        if (order.getPaymentStatus() != null) {
            throw new BadRequestException("Payment is already completed for request " + requestId);
        }

        return order;
    }

    // Product abhi bhi hai, price wahi hai, stock kaafi hai
    private Product checkProductBeforePayment(ProductRequest order) {

        Product product = productRepository.findById(order.getProductId())
                .orElseThrow(() -> new BadRequestException(
                        order.getProductName() + " is no longer available"));

        // Form bharne ke baad admin ne price badli ho to payment rok do aur naya price batao
        if (!product.getFee().equals(order.getUnitPrice())) {
            throw new BadRequestException("Price of " + product.getName() + " has changed from Rs. "
                    + order.getUnitPrice() + " to Rs. " + product.getFee()
                    + ". Please go back and place the order again");
        }

        if (product.getStock() < order.getQuantity()) {
            throw new BadRequestException("Not enough stock for " + product.getName());
        }

        return product;
    }
}