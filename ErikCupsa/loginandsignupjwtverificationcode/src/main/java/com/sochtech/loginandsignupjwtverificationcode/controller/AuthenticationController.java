package com.sochtech.loginandsignupjwtverificationcode.controller;

import com.sochtech.loginandsignupjwtverificationcode.dto.LoginUserDto;
import com.sochtech.loginandsignupjwtverificationcode.dto.RegisterUserDto;
import com.sochtech.loginandsignupjwtverificationcode.dto.VerifyUserDto;
import com.sochtech.loginandsignupjwtverificationcode.model.User;
import com.sochtech.loginandsignupjwtverificationcode.responses.LoginResponse;
import com.sochtech.loginandsignupjwtverificationcode.securityconfig.jwt.JwtUtils;
import com.sochtech.loginandsignupjwtverificationcode.service.AuthenticationService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequestMapping("/auth")
@RestController
public class AuthenticationController {

    private final JwtUtils jwtUtils;

    private final AuthenticationService authenticationService;

    public AuthenticationController(JwtUtils jwtUtils, AuthenticationService authenticationService) {
        this.jwtUtils = jwtUtils;
        this.authenticationService = authenticationService;
    }

    @PostMapping("/signup")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterUserDto registerUserDto) throws MessagingException {
        User registeredUser = authenticationService.signup(registerUserDto);
        log.info("registeredUser={}", registeredUser);
        if (registeredUser == null) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@Valid @RequestBody LoginUserDto loginUserDto) {
        User authenticatedUser = authenticationService.authenticate(loginUserDto);
        String jwtToken = jwtUtils.generateToken(authenticatedUser);
        LoginResponse loginResponse = new LoginResponse(jwtToken, jwtUtils.getExpirationTime());
        return  ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyUser(@Valid @RequestBody VerifyUserDto verifyUserDto) {
        try {
            authenticationService.verifyUser(verifyUserDto);
            return ResponseEntity.ok("Account verified successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PostMapping("/resend")
    public ResponseEntity<?> resendVerificationCode(@RequestParam String email) {
        try {
            authenticationService.resendVerificationCode(email);
            return ResponseEntity.ok("Verification code sent");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
