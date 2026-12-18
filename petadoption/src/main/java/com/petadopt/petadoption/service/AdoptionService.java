package com.petadopt.petadoption.service;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petadopt.petadoption.dto.AdoptionCreateRequest;
import com.petadopt.petadoption.dto.OrderItemRequest;
import com.petadopt.petadoption.dto.PaymentOrderRequest;
import com.petadopt.petadoption.dto.PaymentOrderResponse;
import com.petadopt.petadoption.dto.PaymentRequest;
import com.petadopt.petadoption.entity.AdoptionRequest;
import com.petadopt.petadoption.entity.Pet;
import com.petadopt.petadoption.exception.BadRequestException;
import com.petadopt.petadoption.exception.FieldException;
import com.petadopt.petadoption.exception.ResourceNotFoundException;
import com.petadopt.petadoption.repository.AdoptionRequestRepository;
import com.petadopt.petadoption.repository.PetRepository;
import com.petadopt.petadoption.repository.UserRepository;

@Service
public class AdoptionService {

    private final AdoptionRequestRepository adoptionRepository;
    private final PetRepository petRepository;
    private final UserRepository userRepository;
    private final RazorpayService razorpayService;

    public AdoptionService(AdoptionRequestRepository adoptionRepository,
                           PetRepository petRepository,
                           UserRepository userRepository,
                           RazorpayService razorpayService) {
        this.adoptionRepository = adoptionRepository;
        this.petRepository = petRepository;
        this.userRepository = userRepository;
        this.razorpayService = razorpayService;
    }

    // Step 1: Adopt form submit + shelter me meeting book (abhi koi payment nahi)
    @Transactional
    public List<AdoptionRequest> createRequests(AdoptionCreateRequest request) {

        userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + request.getUserId()));

        checkMeetingDate(request.getMeetingDate());

        List<AdoptionRequest> saved = new ArrayList<>();

        for (OrderItemRequest item : request.getItems()) {

            Pet pet = petRepository.findById(item.getItemId())
                    .orElseThrow(() -> new BadRequestException(
                            "Pet with id " + item.getItemId() + " is no longer available"));

            if (!"Available".equals(pet.getStatus()) || pet.getStock() < 1) {
                throw new BadRequestException(pet.getName() + " is not available for adoption");
            }

            AdoptionRequest adoption = new AdoptionRequest();
            adoption.setUserId(request.getUserId());

            // Pet ka data aur price database se aata hai (React ki bheji hui price par bharosa nahi)
            adoption.setPetId(pet.getId());
            adoption.setPetName(pet.getName());
            adoption.setPetImage(pet.getImage());
            adoption.setUnitPrice(pet.getFee());

            // Har pet ek hi jaanwar hai, isliye quantity hamesha 1
            adoption.setQuantity(1);

            adoption.setFullName(request.getFullName());
            adoption.setEmail(request.getEmail());
            adoption.setMobile(request.getMobile());
            adoption.setAddress(request.getAddress());
            adoption.setHousingType(request.getHousingType());
            adoption.setHasOtherPets(request.getHasOtherPets());
            adoption.setReason(request.getReason());

            // Adoption se pehle user shelter me pet se milega
            adoption.setMeetingDate(request.getMeetingDate());
            adoption.setMeetingTime(request.getMeetingTime());

            adoption.setStatus("Meeting Scheduled");
            adoption.setCreatedAt(System.currentTimeMillis());

            saved.add(adoptionRepository.save(adoption));
        }

        return saved;
    }

    // Step 2: Admin: "Meeting Done" button (user shelter me pet se mil chuka)
    @Transactional
    public AdoptionRequest markMeetingDone(Long id) {

        AdoptionRequest adoption = adoptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adoption request not found with id " + id));

        if ("Cancelled".equals(adoption.getStatus())) {
            throw new BadRequestException("This request was cancelled by the user");
        }

        // Sirf "Meeting Scheduled" ko badalte hain. Aage ke status (Done, Approved, Adopted) waise hi rehte hain.
        if (!"Meeting Scheduled".equals(adoption.getStatus())) {
            return adoption;
        }

        adoption.setStatus("Meeting Done");
        return adoptionRepository.save(adoption);
    }

    // Step 3a: Razorpay order (total price database se nikalta hai)
    @Transactional(readOnly = true)
    public PaymentOrderResponse createPaymentOrder(PaymentOrderRequest request) {

        int total = 0;

        for (Long requestId : request.getRequestIds()) {
            AdoptionRequest adoption = getUnpaidRequest(requestId, request.getUserId());
            checkPetBeforePayment(adoption);
            total += adoption.getUnitPrice() * adoption.getQuantity();
        }

        String receipt = "adopt_" + request.getUserId() + "_" + System.currentTimeMillis();

        return razorpayService.createOrder(total, receipt);
    }

    // Step 3b: Payment (pet yahin "Adopted" hota hai). Ye sirf meeting ke baad hota hai.
    @Transactional
    public List<AdoptionRequest> pay(PaymentRequest request) {

        String mode = request.getPaymentMode();

        if (!"online".equals(mode) && !"reserve".equals(mode)) {
            throw new BadRequestException("Payment mode must be online or reserve");
        }

        // Online payment: pehle Razorpay ki signature aur amount check
        if ("online".equals(mode)) {
            int total = 0;

            for (Long requestId : request.getRequestIds()) {
                AdoptionRequest adoption = getUnpaidRequest(requestId, request.getUserId());
                total += adoption.getUnitPrice() * adoption.getQuantity();
            }

            razorpayService.verifyPayment(
                    request.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    request.getRazorpaySignature(),
                    total);
        }

        List<AdoptionRequest> result = new ArrayList<>();

        for (Long requestId : request.getRequestIds()) {

            AdoptionRequest adoption = getUnpaidRequest(requestId, request.getUserId());

            // Payment ke waqt dobara pet, price aur stock check
            Pet pet = checkPetBeforePayment(adoption);

            // Har pet ek hi hota hai: adopt ya reserve hote hi stock 0 aur status "Adopted"
            pet.setStock(0);
            pet.setStatus("Adopted");
            petRepository.save(pet);

            adoption.setPaymentMode(mode);

            if ("online".equals(mode)) {
                // upi_id column me ab Razorpay ki payment id (pay_...) save hoti hai
                adoption.setUpiId(request.getRazorpayPaymentId());
                adoption.setPaymentStatus("Paid");
                adoption.setStatus("Approved");
            } else {
                // Adopt at Shelter: paisa shelter me dena hai
                adoption.setPaymentStatus("Reserved");
            }

            result.add(adoptionRepository.save(adoption));
        }

        return result;
    }

    // Admin: saari requests
    public List<AdoptionRequest> getAllRequests() {
        return adoptionRepository.findAllByOrderByIdDesc();
    }

    // User: sirf apni requests
    public List<AdoptionRequest> getUserRequests(Long userId) {
        return adoptionRepository.findByUserIdOrderByIdDesc(userId);
    }

    // Admin: "Adopted" button (ek baar hone ke baad kuch nahi badalta)
    @Transactional
    public AdoptionRequest markAsAdopted(Long id) {

        AdoptionRequest adoption = adoptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adoption request not found with id " + id));

        if ("Adopted".equals(adoption.getStatus())) {
            return adoption;
        }

        if ("Cancelled".equals(adoption.getStatus())) {
            throw new BadRequestException("This request was cancelled by the user");
        }

        if ("Meeting Scheduled".equals(adoption.getStatus())) {
            throw new BadRequestException("The meeting with the shelter is not completed yet");
        }

        adoption.setStatus("Adopted");
        return adoptionRepository.save(adoption);
    }

    // User: "Cancel" button (sirf adoption se pehle, aur jab tak online paisa nahi gaya)
    @Transactional
    public AdoptionRequest cancelRequest(Long id, Long userId) {

        AdoptionRequest adoption = adoptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adoption request not found with id " + id));

        if (!adoption.getUserId().equals(userId)) {
            throw new BadRequestException("This request does not belong to you");
        }

        // Dobara dabane par kuch nahi badalta
        if ("Cancelled".equals(adoption.getStatus())) {
            return adoption;
        }

        if ("Adopted".equals(adoption.getStatus())) {
            throw new BadRequestException("This pet is already adopted, so it cannot be cancelled");
        }

        if ("Paid".equals(adoption.getPaymentStatus())) {
            throw new BadRequestException(
                    "Online paid orders cannot be cancelled here. Please contact the shelter");
        }

        // Adopt at Shelter chuna tha to pet "Adopted" ho gaya tha, use wapas "Available" karo
        if ("Reserved".equals(adoption.getPaymentStatus())) {
            petRepository.findById(adoption.getPetId()).ifPresent(pet -> {
                pet.setStock(1);
                pet.setStatus("Available");
                petRepository.save(pet);
            });
        }

        adoption.setStatus("Cancelled");
        return adoptionRepository.save(adoption);
    }

    // Meeting kal ya uske baad ki ho, 30 din ke andar, aur Sunday na ho (shelter Mon-Sat khula hai)
    private void checkMeetingDate(String meetingDate) {
        try {
            LocalDate date = LocalDate.parse(meetingDate);
            LocalDate today = LocalDate.now();

            if (!date.isAfter(today)) {
                throw new FieldException("meetingDate", "Meeting date must be from tomorrow onwards");
            }

            if (date.isAfter(today.plusDays(30))) {
                throw new FieldException("meetingDate", "Please choose a date within the next 30 days");
            }

            if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                throw new FieldException("meetingDate",
                        "The shelter is closed on Sunday. Please choose Monday to Saturday");
            }
        } catch (DateTimeException e) {
            throw new FieldException("meetingDate", "Enter a valid date");
        }
    }

    // Request mili, usi user ki hai, meeting ho chuki hai, aur abhi payment nahi hua
    private AdoptionRequest getUnpaidRequest(Long requestId, Long userId) {

        AdoptionRequest adoption = adoptionRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Adoption request not found with id " + requestId));

        if (!adoption.getUserId().equals(userId)) {
            throw new BadRequestException("This request does not belong to you");
        }

        if ("Cancelled".equals(adoption.getStatus())) {
            throw new BadRequestException("Request " + requestId + " was cancelled");
        }

        if (adoption.getPaymentStatus() != null) {
            throw new BadRequestException("Payment is already completed for request " + requestId);
        }

        // Adoption se pehle shelter ke saath meeting zaroori hai
        if (!"Meeting Done".equals(adoption.getStatus())) {
            throw new BadRequestException(
                    "Please meet the pet at the shelter first. Adoption opens after the shelter marks your meeting as done");
        }

        return adoption;
    }

    // Pet abhi bhi hai, price wahi hai, aur kisi aur ne adopt nahi kiya
    private Pet checkPetBeforePayment(AdoptionRequest adoption) {

        Pet pet = petRepository.findById(adoption.getPetId())
                .orElseThrow(() -> new BadRequestException(
                        adoption.getPetName() + " is no longer available"));

        // Form bharne ke baad admin ne price badli ho to payment rok do aur naya price batao
        if (!pet.getFee().equals(adoption.getUnitPrice())) {
            throw new BadRequestException("Price of " + pet.getName() + " has changed from Rs. "
                    + adoption.getUnitPrice() + " to Rs. " + pet.getFee()
                    + ". Please go back and place the order again");
        }

        if (!"Available".equals(pet.getStatus()) || pet.getStock() < 1) {
            throw new BadRequestException(pet.getName() + " has already been adopted by someone else");
        }

        return pet;
    }
}