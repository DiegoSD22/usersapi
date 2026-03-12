package com.test.usersapi.service;

import com.test.usersapi.dto.AddressDTO;
import com.test.usersapi.dto.UserRequestDTO;
import com.test.usersapi.dto.UserResponseDTO;
import com.test.usersapi.model.Address;
import com.test.usersapi.model.User;
import com.test.usersapi.util.AesUtil;
import com.test.usersapi.util.DateUtil;
import com.test.usersapi.util.PhoneValidator;
import com.test.usersapi.util.RfcValidator;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final List<User> users = new ArrayList<>();

    public UserService() {
        initUsers();
    }

    // ─── Init 3 default users ───────────────────────────────────────────────

    private void initUsers() {
        List<Address> addresses1 = List.of(
                Address.builder().id(1).name("workaddress").street("street No. 1").countryCode("UK").build(),
                Address.builder().id(2).name("homeaddress").street("street No. 2").countryCode("AU").build()
        );
        List<Address> addresses2 = List.of(
                Address.builder().id(1).name("workaddress").street("street No. 3").countryCode("US").build(),
                Address.builder().id(2).name("homeaddress").street("street No. 4").countryCode("MX").build()
        );
        List<Address> addresses3 = List.of(
                Address.builder().id(1).name("workaddress").street("street No. 5").countryCode("CA").build(),
                Address.builder().id(2).name("homeaddress").street("street No. 6").countryCode("FR").build()
        );

        users.add(User.builder()
                .id(UUID.randomUUID().toString())
                .email("user1@mail.com")
                .name("user1")
                .phone("+1 5555555555")
                .password(AesUtil.encrypt("7c4a8d09ca3762af61e59520943dc26494f8941b"))
                .taxId("AARR990101XXX")
                .createdAt("01-01-2026 00:00:00")
                .addresses(addresses1)
                .build());

        users.add(User.builder()
                .id(UUID.randomUUID().toString())
                .email("user2@mail.com")
                .name("user2")
                .phone("+1 5555555556")
                .password(AesUtil.encrypt("7c4a8d09ca3762af61e59520943dc26494f8941b"))
                .taxId("BBRR990101XXX")
                .createdAt("01-01-2026 00:00:00")
                .addresses(addresses2)
                .build());

        users.add(User.builder()
                .id(UUID.randomUUID().toString())
                .email("user3@mail.com")
                .name("user3")
                .phone("+1 5555555557")
                .password(AesUtil.encrypt("7c4a8d09ca3762af61e59520943dc26494f8941b"))
                .taxId("CCRR990101XXX")
                .createdAt("01-01-2026 00:00:00")
                .addresses(addresses3)
                .build());
    }

    // ─── Get all users (sorted) ──────────────────────────────────────────────

    public List<UserResponseDTO> getUsers(String sortedBy) {
        List<User> result = new ArrayList<>(users);

        if (sortedBy != null && !sortedBy.isBlank()) {
            Comparator<User> comparator = switch (sortedBy.toLowerCase()) {
                case "email"      -> Comparator.comparing(User::getEmail);
                case "id"         -> Comparator.comparing(User::getId);
                case "name"       -> Comparator.comparing(User::getName);
                case "phone"      -> Comparator.comparing(User::getPhone);
                case "tax_id"     -> Comparator.comparing(User::getTaxId);
                case "created_at" -> Comparator.comparing(User::getCreatedAt);
                default           -> Comparator.comparing(User::getName);
            };
            result.sort(comparator);
        }

        return result.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    // ─── Get users filtered ──────────────────────────────────────────────────

    public List<UserResponseDTO> getFiltered(String filter) {
        // filter format: attribute+operator+value
        String[] parts = filter.split("\\+");
        if (parts.length != 3) throw new IllegalArgumentException("Invalid filter format. Use: attribute+operator+value");

        String attribute = parts[0].toLowerCase().trim();
        String operator  = parts[1].toLowerCase().trim();
        String value     = parts[2].trim();

        List<User> result = users.stream()
                .filter(user -> matchesFilter(user, attribute, operator, value))
                .collect(Collectors.toList());

        return result.stream().map(this::toResponseDTO).collect(Collectors.toList());
    }

    private boolean matchesFilter(User user, String attribute, String operator, String value) {
        String fieldValue = switch (attribute) {
            case "email"      -> user.getEmail();
            case "id"         -> user.getId();
            case "name"       -> user.getName();
            case "phone"      -> user.getPhone();
            case "tax_id"     -> user.getTaxId();
            case "created_at" -> user.getCreatedAt();
            default -> throw new IllegalArgumentException("Invalid attribute: " + attribute);
        };

        if (fieldValue == null) return false;

        return switch (operator) {
            case "co" -> fieldValue.toLowerCase().contains(value.toLowerCase());   // contains
            case "eq" -> fieldValue.equalsIgnoreCase(value);                        // equals
            case "sw" -> fieldValue.toLowerCase().startsWith(value.toLowerCase()); // starts with
            case "ew" -> fieldValue.toLowerCase().endsWith(value.toLowerCase());   // ends with
            default   -> throw new IllegalArgumentException("Invalid operator: " + operator + ". Use: co, eq, sw, ew");
        };
    }

    // ─── Create user ─────────────────────────────────────────────────────────

    public UserResponseDTO createUser(UserRequestDTO dto) {
        // Validate phone AndresFormat
        if (!PhoneValidator.isValidAndresFormat(dto.getPhone())) {
            throw new IllegalArgumentException("Phone number does not meet AndresFormat validation");
        }

        // Validate RFC format
        if (!RfcValidator.isValidRfc(dto.getTaxId())) {
            throw new IllegalArgumentException("Tax ID does not have a valid RFC format");
        }

        // Validate unique taxId
        boolean taxIdExists = users.stream()
                .anyMatch(u -> u.getTaxId().equalsIgnoreCase(dto.getTaxId()));
        if (taxIdExists) {
            throw new IllegalArgumentException("Tax ID already exists: " + dto.getTaxId());
        }

        List<Address> addresses = dto.getAddresses() != null
                ? dto.getAddresses().stream().map(this::toAddressModel).collect(Collectors.toList())
                : new ArrayList<>();

        User user = User.builder()
                .id(UUID.randomUUID().toString())
                .email(dto.getEmail())
                .name(dto.getName())
                .phone(dto.getPhone())
                .password(AesUtil.encrypt(dto.getPassword()))
                .taxId(dto.getTaxId())
                .createdAt(DateUtil.getCurrentTimeMadagascar())
                .addresses(addresses)
                .build();

        users.add(user);
        return toResponseDTO(user);
    }

    // ─── Update user ─────────────────────────────────────────────────────────

    public UserResponseDTO updateUser(String id, Map<String, Object> updates) {
        User user = users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + id));

        updates.forEach((key, value) -> {
            switch (key.toLowerCase()) {
                case "email"    -> user.setEmail((String) value);
                case "name"     -> user.setName((String) value);
                case "phone"    -> {
                    String phone = (String) value;
                    if (!PhoneValidator.isValidAndresFormat(phone))
                        throw new IllegalArgumentException("Phone number does not meet AndresFormat validation");
                    user.setPhone(phone);
                }
                case "password" -> user.setPassword(AesUtil.encrypt((String) value));
                case "tax_id"   -> {
                    String taxId = (String) value;
                    if (!RfcValidator.isValidRfc(taxId))
                        throw new IllegalArgumentException("Tax ID does not have a valid RFC format");
                    boolean taxIdExists = users.stream()
                            .anyMatch(u -> u.getTaxId().equalsIgnoreCase(taxId) && !u.getId().equals(id));
                    if (taxIdExists)
                        throw new IllegalArgumentException("Tax ID already exists: " + taxId);
                    user.setTaxId(taxId);
                }
                default -> throw new IllegalArgumentException("Invalid field: " + key);
            }
        });

        return toResponseDTO(user);
    }

    // ─── Delete user ─────────────────────────────────────────────────────────

    public void deleteUser(String id) {
        boolean removed = users.removeIf(u -> u.getId().equals(id));
        if (!removed) throw new NoSuchElementException("User not found with id: " + id);
    }

    // ─── Auth ─────────────────────────────────────────────────────────────────

    public Optional<User> findByTaxId(String taxId) {
        return users.stream()
                .filter(u -> u.getTaxId().equalsIgnoreCase(taxId))
                .findFirst();
    }

    public boolean validatePassword(String rawPassword, String encryptedPassword) {
        try {
            String decrypted = AesUtil.decrypt(encryptedPassword);
            return decrypted.equals(rawPassword);
        } catch (Exception e) {
            return false;
        }
    }

    // ─── Mappers ──────────────────────────────────────────────────────────────

    private UserResponseDTO toResponseDTO(User user) {
        List<AddressDTO> addressDTOs = user.getAddresses() != null
                ? user.getAddresses().stream().map(this::toAddressDTO).collect(Collectors.toList())
                : new ArrayList<>();

        return UserResponseDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .phone(user.getPhone())
                .taxId(user.getTaxId())
                .createdAt(user.getCreatedAt())
                .addresses(addressDTOs)
                .build();
    }

    private AddressDTO toAddressDTO(Address address) {
        return AddressDTO.builder()
                .id(address.getId())
                .name(address.getName())
                .street(address.getStreet())
                .countryCode(address.getCountryCode())
                .build();
    }

    private Address toAddressModel(AddressDTO dto) {
        return Address.builder()
                .id(dto.getId())
                .name(dto.getName())
                .street(dto.getStreet())
                .countryCode(dto.getCountryCode())
                .build();
    }
}