package com.pradnyeshchindarkar.spendsense.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pradnyeshchindarkar.spendsense.dto.AuthDTO;
import com.pradnyeshchindarkar.spendsense.dto.UserProfileDTO;
import com.pradnyeshchindarkar.spendsense.service.UserProfileService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class UserProfileController {
    private final UserProfileService userProfileService;

    @PostMapping("/register")
    public ResponseEntity<UserProfileDTO> registerUserProfile(@RequestBody UserProfileDTO userProfileDTO) {
        UserProfileDTO registeredProfile = userProfileService.registerUserProfile(userProfileDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredProfile);
    }

    @GetMapping("/activate")
    public ResponseEntity<String> activateUserProfile(@RequestParam String token) {
        boolean isActivate = userProfileService.activateProfile(token);
        if (isActivate) {
            return ResponseEntity.ok("Profile has been activated!");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Activation token is incorrect or not found");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody AuthDTO authDTO) {
        try {
            if (!userProfileService.isProfileActive(authDTO.getEmail())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","Account is not active. Please activate first."));
            }
            Map<String,Object> response = userProfileService.authenticateAndGenerateToken(authDTO);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message",e.getMessage()));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getProfile(){
        UserProfileDTO profile = userProfileService.getPublicProfile(null);
        return ResponseEntity.ok(profile);
    }
}