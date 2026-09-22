package com.pradnyeshchindarkar.spendsense.service;

import java.util.Map;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pradnyeshchindarkar.spendsense.dto.AuthDTO;
import com.pradnyeshchindarkar.spendsense.dto.UserProfileDTO;
import com.pradnyeshchindarkar.spendsense.entity.UserProfileEntity;
import com.pradnyeshchindarkar.spendsense.repository.UserProfileRepository;
import com.pradnyeshchindarkar.spendsense.util.JwtUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserProfileService {
    private final UserProfileRepository userProfileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtil;

    public UserProfileDTO registerUserProfile(UserProfileDTO userProfileDTO) {
        UserProfileEntity newProfile = parseToEntity(userProfileDTO);
        newProfile.setActivationToken(UUID.randomUUID().toString());
        newProfile = userProfileRepository.save(newProfile);
        String activationLink = "http://localhost:8080/api/v1/activate?token=" + newProfile.getActivationToken();
        String subject = "SpendSense - Activate your account";
        String body = "Click on the link to activate your account - " + activationLink;
        emailService.sendMail(newProfile.getEmail(), subject, body);
        return parseToDTO(newProfile);
    }

    public boolean activateProfile(String token) {
        return userProfileRepository.findByActivationToken(token)
                .map(profile -> {
                    profile.setIsActive(true);
                    userProfileRepository.save(profile);
                    return true;
                }).orElse(false);
    }

    public boolean isProfileActive(String email) {
        return userProfileRepository.findByEmail(email).map(t -> t.getIsActive()).orElse(false);
    }

    public UserProfileEntity getCurrentUserProfileEntity() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userProfileRepository.findByEmail(auth.getName()).orElseThrow(
                () -> new UsernameNotFoundException("Profile not found with the email: " + auth.getName()));
    }

    public UserProfileDTO getPublicProfile(String email) {
        UserProfileEntity currentUser = null;
        if (email == null) {
            currentUser = getCurrentUserProfileEntity();
        } else {
            currentUser = userProfileRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Profile not found with the email: " + email));
        }
        return UserProfileDTO.builder()
                .id(currentUser.getId())
                .fullName(currentUser.getFullName())
                .email(currentUser.getEmail())
                .profileImageUrl(currentUser.getProfileImageUrl())
                .createdAt(currentUser.getCreatedAt())
                .updatedAt(currentUser.getUpdatedAt())
                .build();
    }

    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword()));
            String token = jwtUtil.generateAccessToken(authDTO.getEmail());
            return Map.of(
                "token",token,
                "user",getPublicProfile(authDTO.getEmail())
            );
        } catch (Exception e) {
            throw new RuntimeException("Login error: "+e.getMessage());
        }
    }


    // Helper Methods
    public UserProfileEntity parseToEntity(UserProfileDTO userProfileDTO) {
        return UserProfileEntity.builder()
                .id(userProfileDTO.getId())
                .fullName(userProfileDTO.getFullName())
                .email(userProfileDTO.getEmail())
                .password(passwordEncoder.encode(userProfileDTO.getPassword()))
                .profileImageUrl(userProfileDTO.getProfileImageUrl())
                .createdAt(userProfileDTO.getCreatedAt())
                .updatedAt(userProfileDTO.getUpdatedAt())
                .build();
    }

    public UserProfileDTO parseToDTO(UserProfileEntity userProfileDTO) {
        return UserProfileDTO.builder()
                .id(userProfileDTO.getId())
                .fullName(userProfileDTO.getFullName())
                .email(userProfileDTO.getEmail())
                .profileImageUrl(userProfileDTO.getProfileImageUrl())
                .createdAt(userProfileDTO.getCreatedAt())
                .updatedAt(userProfileDTO.getUpdatedAt())
                .build();
    }
}
