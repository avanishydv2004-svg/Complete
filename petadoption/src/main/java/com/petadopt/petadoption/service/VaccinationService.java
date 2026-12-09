package com.petadopt.petadoption.service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petadopt.petadoption.dto.VaccinationCreateRequest;
import com.petadopt.petadoption.entity.User;
import com.petadopt.petadoption.entity.VaccinationRequest;
import com.petadopt.petadoption.exception.BadRequestException;
import com.petadopt.petadoption.exception.FieldException;
import com.petadopt.petadoption.exception.ResourceNotFoundException;
import com.petadopt.petadoption.repository.UserRepository;
import com.petadopt.petadoption.repository.VaccinationRequestRepository;

@Service
public class VaccinationService {

    private final VaccinationRequestRepository vaccinationRepository;
    private final UserRepository userRepository;

    public VaccinationService(VaccinationRequestRepository vaccinationRepository,
                              UserRepository userRepository) {
        this.vaccinationRepository = vaccinationRepository;
        this.userRepository = userRepository;
    }

    // User ka form submit
    @Transactional
    public VaccinationRequest createRequest(VaccinationCreateRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id " + request.getUserId()));

        checkPreferredDate(request.getPreferredDate());

        VaccinationRequest vaccination = new VaccinationRequest();
        vaccination.setUserId(user.getId());
        vaccination.setSubmittedBy(user.getUsername());

        vaccination.setPetType(request.getPetType().trim());
        vaccination.setPetName(cleanOptional(request.getPetName()));
        vaccination.setApproxAge(request.getApproxAge().trim());
        vaccination.setVaccineType(request.getVaccineType().trim());
        vaccination.setPreferredDate(request.getPreferredDate());
        vaccination.setContactNumber(request.getContactNumber());
        vaccination.setAddress(request.getAddress().trim());
        vaccination.setNotes(cleanOptional(request.getNotes()));
        vaccination.setImage(request.getImage());

        vaccination.setStatus("Pending");
        vaccination.setCreatedAt(System.currentTimeMillis());

        return vaccinationRepository.save(vaccination);
    }

    // Admin: saari requests
    public List<VaccinationRequest> getAllRequests() {
        return vaccinationRepository.findAllByOrderByIdDesc();
    }

    // User: sirf apni requests
    public List<VaccinationRequest> getUserRequests(Long userId) {
        return vaccinationRepository.findByUserIdOrderByIdDesc(userId);
    }

    // Admin: "Completed" button (ek baar hone ke baad kuch nahi badalta)
    @Transactional
    public VaccinationRequest markAsCompleted(Long id) {

        VaccinationRequest vaccination = vaccinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vaccination request not found with id " + id));

        if ("Completed".equals(vaccination.getStatus())) {
            return vaccination;
        }

        if ("Cancelled".equals(vaccination.getStatus())) {
            throw new BadRequestException("This request was cancelled by the user");
        }

        vaccination.setStatus("Completed");
        return vaccinationRepository.save(vaccination);
    }

    // User: "Cancel" button (sirf jab tak vaccination Completed nahi hui)
    @Transactional
    public VaccinationRequest cancelRequest(Long id, Long userId) {

        VaccinationRequest vaccination = vaccinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vaccination request not found with id " + id));

        if (!vaccination.getUserId().equals(userId)) {
            throw new BadRequestException("This request does not belong to you");
        }

        // Dobara dabane par kuch nahi badalta
        if ("Cancelled".equals(vaccination.getStatus())) {
            return vaccination;
        }

        if ("Completed".equals(vaccination.getStatus())) {
            throw new BadRequestException("This vaccination is already completed, so it cannot be cancelled");
        }

        vaccination.setStatus("Cancelled");
        return vaccinationRepository.save(vaccination);
    }

    // Date sahi honi chahiye aur aaj se pehle ki nahi
    private void checkPreferredDate(String preferredDate) {
        try {
            LocalDate date = LocalDate.parse(preferredDate);
            if (date.isBefore(LocalDate.now())) {
                throw new FieldException("preferredDate", "Date cannot be in the past");
            }
        } catch (DateTimeException e) {
            throw new FieldException("preferredDate", "Enter a valid date");
        }
    }

    // Khali ya sirf space wali value ko null bana deta hai
    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}