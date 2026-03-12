package com.test.usersapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {

    private String id;
    private String email;
    private String name;
    private String phone;
    private String taxId;
    private String createdAt;
    private List<AddressDTO> addresses;
}