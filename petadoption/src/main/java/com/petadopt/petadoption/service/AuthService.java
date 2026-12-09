package com.petadopt.petadoption.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.petadopt.petadoption.dto.LoginRequest;
import com.petadopt.petadoption.dto.ProfileUpdateRequest;
import com.petadopt.petadoption.dto.RegisterRequest;
import com.petadopt.petadoption.dto.ResetPasswordRequest;
import com.petadopt.petadoption.dto.UserResponse;
import com.petadopt.petadoption.entity.User;
import com.petadopt.petadoption.enums.Role;
import com.petadopt.petadoption.exception.BadRequestException;
import com.petadopt.petadoption.exception.FieldException;
import com.petadopt.petadoption.exception.ResourceNotFoundException;
import com.petadopt.petadoption.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register
    public UserResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new FieldException("username", "Username already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new FieldException("email", "This email is already registered");
        }

        if (userRepository.existsByMobile(request.getMobile())) {
            throw new FieldException("mobile", "This mobile number is already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());
        user.setAddress(request.getAddress());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        return toResponse(userRepository.save(user));
    }

    // Login
    public UserResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new FieldException("username", "Invalid username"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new FieldException("password", "Invalid password");
        }

        return toResponse(user);
    }

    // Password bhul gaye: username, email aur mobile teeno ek hi account ke hon to naya password set hota hai
    public void resetPassword(ResetPasswordRequest request) {

        String notMatchMessage = "Username, email and mobile number do not match our records";

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException(notMatchMessage));

        boolean emailMatches = user.getEmail() != null
                && user.getEmail().equalsIgnoreCase(request.getEmail());

        boolean mobileMatches = user.getMobile() != null
                && user.getMobile().equals(request.getMobile());

        if (!emailMatches || !mobileMatches) {
            throw new BadRequestException(notMatchMessage);
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new FieldException("newPassword", "New password must be different from the old password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // Profile edit: sirf email, mobile aur address badal sakte hain.
    // Username aur password yahan se kabhi nahi badalte.
    public UserResponse updateProfile(Long id, ProfileUpdateRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new FieldException("email", "This email is already registered");
        }

        if (userRepository.existsByMobileAndIdNot(request.getMobile(), id)) {
            throw new FieldException("mobile", "This mobile number is already registered");
        }

        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());
        user.setAddress(request.getAddress());

        return toResponse(userRepository.save(user));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getMobile(),
                user.getAddress(),
                user.getRole());
    }
}