package com.petadopt.petadoption.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petadopt.petadoption.dto.SurrenderCreateRequest;
import com.petadopt.petadoption.entity.SurrenderRequest;
import com.petadopt.petadoption.entity.User;
import com.petadopt.petadoption.exception.BadRequestException;
import com.petadopt.petadoption.exception.ResourceNotFoundException;
import com.petadopt.petadoption.repository.SurrenderRequestRepository;
import com.petadopt.petadoption.repository.UserRepository;

@Service
public class SurrenderService {

    private final SurrenderRequestRepository surrenderRepository;
    private final UserRepository userRepository;

    public SurrenderService(SurrenderRequestRepository surrenderRepository,
                            UserRepository userRepository) {
        this.surrenderRepository = surrenderRepository;
        this.userRepository = userRepository;
    }

    // User ka form submit
    @Transactional
    public SurrenderRequest createRequest(SurrenderCreateRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id " + request.getUserId()));

        SurrenderRequest surrender = new SurrenderRequest();
        surrender.setUserId(user.getId());
        surrender.setSubmittedBy(user.getUsername());

        surrender.setPetType(request.getPetType().trim());
        surrender.setPetName(cleanOptional(request.getPetName()));
        surrender.setApproxAge(request.getApproxAge().trim());
        surrender.setFoundLocation(request.getFoundLocation().trim());
        surrender.setContactNumber(request.getContactNumber());
        surrender.setReason(request.getReason().trim());
        surrender.setNotes(cleanOptional(request.getNotes()));
        surrender.setImage(request.getImage());

        surrender.setStatus("Pending");
        surrender.setCreatedAt(System.currentTimeMillis());

        return surrenderRepository.save(surrender);
    }

    // Admin: saari requests
    public List<SurrenderRequest> getAllRequests() {
        return surrenderRepository.findAllByOrderByIdDesc();
    }

    // User: sirf apni requests
    public List<SurrenderRequest> getUserRequests(Long userId) {
        return surrenderRepository.findByUserIdOrderByIdDesc(userId);
    }

    // Admin: "Reviewed" button (ek baar hone ke baad kuch nahi badalta)
    @Transactional
    public SurrenderRequest markAsReviewed(Long id) {

        SurrenderRequest surrender = surrenderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Surrender request not found with id " + id));

        if ("Reviewed".equals(surrender.getStatus())) {
            return surrender;
        }

        if ("Cancelled".equals(surrender.getStatus())) {
            throw new BadRequestException("This request was cancelled by the user");
        }

        surrender.setStatus("Reviewed");
        return surrenderRepository.save(surrender);
    }

    // User: "Cancel" button (sirf jab tak admin ne Reviewed nahi kiya)
    @Transactional
    public SurrenderRequest cancelRequest(Long id, Long userId) {

        SurrenderRequest surrender = surrenderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Surrender request not found with id " + id));

        if (!surrender.getUserId().equals(userId)) {
            throw new BadRequestException("This request does not belong to you");
        }

        // Dobara dabane par kuch nahi badalta
        if ("Cancelled".equals(surrender.getStatus())) {
            return surrender;
        }

        if ("Reviewed".equals(surrender.getStatus())) {
            throw new BadRequestException("The shelter has already reviewed this request, so it cannot be cancelled");
        }

        surrender.setStatus("Cancelled");
        return surrenderRepository.save(surrender);
    }

    // Khali ya sirf space wali value ko null bana deta hai
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}