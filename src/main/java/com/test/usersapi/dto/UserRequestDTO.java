package com.test.usersapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Phone is required")
    @Pattern(
            regexp = "^(\\+?[0-9]{1,3}[\\s.-]?)?([0-9]{10})$",
            message = "Phone must be 10 digits and optionally include country code (AndresFormat)"
    )
    private String phone;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Tax ID is required")
    @Pattern(
            regexp = "^[A-Z&Ñ]{3,4}[0-9]{6}[A-Z0-9]{3}$",
            message = "Tax ID must have RFC format"
    )
    private String taxId;

    private List<AddressDTO> addresses;
}