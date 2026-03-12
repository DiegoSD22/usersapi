package com.test.usersapi.controller;

import com.test.usersapi.dto.UserRequestDTO;
import com.test.usersapi.dto.UserResponseDTO;
import com.test.usersapi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "User management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    @Autowired
    private UserService userService;

    // ─── GET /users?sortedBy= ─────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Get all users sorted or filtered",
            description = "Use sortedBy or filter query param, not both at the same time")
    public ResponseEntity<?> getUsers(
            @Parameter(description = "Sort by: email|id|name|phone|tax_id|created_at")
            @RequestParam(required = false) String sortedBy,

            @Parameter(description = "Filter: attribute+operator+value. Ex: name+co+user")
            @RequestParam(required = false) String filter
    ) {
        try {
            List<UserResponseDTO> result;

            if (filter != null && !filter.isBlank()) {
                result = userService.getFiltered(filter);
            } else {
                result = userService.getUsers(sortedBy);
            }

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ─── POST /users ──────────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create a new user")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserRequestDTO dto) {
        try {
            UserResponseDTO created = userService.createUser(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ─── PATCH /users/{id} ────────────────────────────────────────────────────

    @PatchMapping("/{id}")
    @Operation(summary = "Update user attributes by ID")
    public ResponseEntity<?> updateUser(
            @PathVariable String id,
            @RequestBody Map<String, Object> updates
    ) {
        try {
            UserResponseDTO updated = userService.updateUser(id, updates);
            return ResponseEntity.ok(updated);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ─── DELETE /users/{id} ───────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a user by ID")
    public ResponseEntity<?> deleteUser(@PathVariable String id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}