package com.test.usersapi.controller;

import com.test.usersapi.dto.LoginRequestDTO;
import com.test.usersapi.model.User;
import com.test.usersapi.security.JwtUtil;
import com.test.usersapi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@Tag(name = "Auth", description = "Authentication endpoints")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    @Operation(summary = "Login with tax_id and password")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {
        Optional<User> userOpt = userService.findByTaxId(request.getTaxId());

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }

        User user = userOpt.get();
        boolean validPassword = userService.validatePassword(request.getPassword(), user.getPassword());

        if (!validPassword) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }

        String token = jwtUtil.generateToken(user.getTaxId());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "taxId", user.getTaxId(),
                "name",  user.getName()
        ));
    }
}