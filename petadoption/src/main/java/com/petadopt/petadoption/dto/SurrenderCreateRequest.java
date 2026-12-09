package com.petadopt.petadoption.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// "Send a Pet to Adoption Shelter" form ka data
public class SurrenderCreateRequest {

    @NotNull(message = "User id is required")
    private Long userId;

    @NotBlank(message = "Animal type is required")
    private String petType;

    // Optional
    private String petName;

    @NotBlank(message = "Approximate age is required")
    private String approxAge;

    @NotBlank(message = "Location is required")
    @Size(max = 500, message = "Location is too long")
    private String foundLocation;

    @NotNull(message = "Enter a valid 10-digit contact number")
    @Pattern(regexp = "^[0-9]{10}$", message = "Enter a valid 10-digit contact number")
    private String contactNumber;

    @NotBlank(message = "Reason is required")
    @Size(max = 1000, message = "Reason is too long")
    private String reason;

    // Optional
    @Size(max = 1000, message = "Notes are too long")
    private String notes;

    // Photo zaroori hai (JPG / PNG / WEBP, text ke roop me)
    @NotBlank(message = "Pet photo is required")
    @Pattern(regexp = "^data:image/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+$",
             message = "Upload a valid JPG, PNG or WEBP photo")
    @Size(max = 2000000, message = "Photo is too large, please choose a smaller photo")
    private String image;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPetType() {
        return petType;
    }

    public void setPetType(String petType) {
        this.petType = petType;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public String getApproxAge() {
        return approxAge;
    }

    public void setApproxAge(String approxAge) {
        this.approxAge = approxAge;
    }

    public String getFoundLocation() {
        return foundLocation;
    }

    public void setFoundLocation(String foundLocation) {
        this.foundLocation = foundLocation;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}