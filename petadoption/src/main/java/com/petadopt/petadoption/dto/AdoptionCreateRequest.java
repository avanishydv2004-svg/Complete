package com.petadopt.petadoption.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

// Adopt form ka data
public class AdoptionCreateRequest {

    @NotNull(message = "User id is required")
    private Long userId;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Enter a valid 10-digit mobile number")
    private String mobile;

    @NotBlank(message = "Residential address is required")
    private String address;

    @NotBlank(message = "Housing type is required")
    private String housingType;

    @NotBlank(message = "Please select if you have other pets")
    @Pattern(regexp = "Yes|No", message = "Other pets must be Yes or No")
    private String hasOtherPets;

    @NotBlank(message = "Please tell us why you want to adopt")
    private String reason;

    // Adoption se pehle shelter me meeting (date aur time)
    @NotBlank(message = "Please choose a meeting date")
    @Pattern(regexp = "^[0-9]{4}-[0-9]{2}-[0-9]{2}$", message = "Enter a valid date")
    private String meetingDate;

    @NotBlank(message = "Please choose a meeting time")
    @Pattern(
        regexp = "^(10:00 AM|11:00 AM|12:00 PM|01:00 PM|02:00 PM|03:00 PM|04:00 PM|05:00 PM)$",
        message = "Select a valid meeting time"
    )
    private String meetingTime;

    @Valid
    @NotEmpty(message = "At least one pet is required")
    private List<OrderItemRequest> items;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getHousingType() {
        return housingType;
    }

    public void setHousingType(String housingType) {
        this.housingType = housingType;
    }

    public String getHasOtherPets() {
        return hasOtherPets;
    }

    public void setHasOtherPets(String hasOtherPets) {
        this.hasOtherPets = hasOtherPets;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getMeetingDate() {
        return meetingDate;
    }

    public void setMeetingDate(String meetingDate) {
        this.meetingDate = meetingDate;
    }

    public String getMeetingTime() {
        return meetingTime;
    }

    public void setMeetingTime(String meetingTime) {
        this.meetingTime = meetingTime;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }
}