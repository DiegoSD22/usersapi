package com.test.usersapi;

import com.test.usersapi.dto.UserRequestDTO;
import com.test.usersapi.dto.UserResponseDTO;
import com.test.usersapi.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    // ─── GET USERS ────────────────────────────────────────────────────────────

    @Test
    void testGetUsers_noSort_returnsAllUsers() {
        List<UserResponseDTO> users = userService.getUsers(null);
        assertEquals(3, users.size());
    }

    @Test
    void testGetUsers_sortedByName_returnsSortedList() {
        List<UserResponseDTO> users = userService.getUsers("name");
        assertEquals("user1", users.get(0).getName());
        assertEquals("user2", users.get(1).getName());
        assertEquals("user3", users.get(2).getName());
    }

    @Test
    void testGetUsers_sortedByEmail_returnsSortedList() {
        List<UserResponseDTO> users = userService.getUsers("email");
        assertEquals("user1@mail.com", users.get(0).getEmail());
    }

    @Test
    void testGetUsers_sortedByTaxId_returnsSortedList() {
        List<UserResponseDTO> users = userService.getUsers("tax_id");
        assertEquals("AARR990101XXX", users.get(0).getTaxId());
    }

    // ─── FILTER USERS ─────────────────────────────────────────────────────────

    @Test
    void testGetFiltered_contains_returnsMatchingUsers() {
        List<UserResponseDTO> users = userService.getFiltered("name+co+user");
        assertEquals(3, users.size());
    }

    @Test
    void testGetFiltered_equals_returnsOneUser() {
        List<UserResponseDTO> users = userService.getFiltered("tax_id+eq+AARR990101XXX");
        assertEquals(1, users.size());
        assertEquals("AARR990101XXX", users.get(0).getTaxId());
    }

    @Test
    void testGetFiltered_startsWith_returnsMatchingUsers() {
        List<UserResponseDTO> users = userService.getFiltered("email+sw+user");
        assertEquals(3, users.size());
    }

    @Test
    void testGetFiltered_endsWith_returnsMatchingUsers() {
        List<UserResponseDTO> users = userService.getFiltered("email+ew+mail.com");
        assertEquals(3, users.size());
    }

    @Test
    void testGetFiltered_invalidFormat_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                userService.getFiltered("invalid_filter")
        );
    }

    @Test
    void testGetFiltered_invalidOperator_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                userService.getFiltered("name+xx+user")
        );
    }

    // ─── CREATE USER ──────────────────────────────────────────────────────────

    @Test
    void testCreateUser_validUser_returnsCreatedUser() {
        UserRequestDTO dto = UserRequestDTO.builder()
                .email("user4@mail.com")
                .name("user4")
                .phone("+1 5555555558")
                .password("password123")
                .taxId("DDRR990101XXX")
                .build();

        UserResponseDTO created = userService.createUser(dto);

        assertNotNull(created.getId());
        assertEquals("user4@mail.com", created.getEmail());
        assertEquals("user4", created.getName());
        assertEquals("DDRR990101XXX", created.getTaxId());
    }

    @Test
    void testCreateUser_duplicateTaxId_throwsException() {
        UserRequestDTO dto = UserRequestDTO.builder()
                .email("user4@mail.com")
                .name("user4")
                .phone("+1 5555555558")
                .password("password123")
                .taxId("AARR990101XXX") // already exists
                .build();

        assertThrows(IllegalArgumentException.class, () ->
                userService.createUser(dto)
        );
    }

    @Test
    void testCreateUser_invalidPhone_throwsException() {
        UserRequestDTO dto = UserRequestDTO.builder()
                .email("user4@mail.com")
                .name("user4")
                .phone("123") // invalid phone
                .password("password123")
                .taxId("DDRR990101XXX")
                .build();

        assertThrows(IllegalArgumentException.class, () ->
                userService.createUser(dto)
        );
    }

    @Test
    void testCreateUser_invalidRfc_throwsException() {
        UserRequestDTO dto = UserRequestDTO.builder()
                .email("user4@mail.com")
                .name("user4")
                .phone("+1 5555555558")
                .password("password123")
                .taxId("INVALID") // invalid RFC
                .build();

        assertThrows(IllegalArgumentException.class, () ->
                userService.createUser(dto)
        );
    }

    // ─── UPDATE USER ──────────────────────────────────────────────────────────

    @Test
    void testUpdateUser_validUpdate_returnsUpdatedUser() {
        String id = userService.getUsers(null).get(0).getId();
        UserResponseDTO updated = userService.updateUser(id, Map.of("name", "updatedName"));
        assertEquals("updatedName", updated.getName());
    }

    @Test
    void testUpdateUser_userNotFound_throwsException() {
        assertThrows(NoSuchElementException.class, () ->
                userService.updateUser("non-existent-id", Map.of("name", "test"))
        );
    }

    @Test
    void testUpdateUser_invalidField_throwsException() {
        String id = userService.getUsers(null).get(0).getId();
        assertThrows(IllegalArgumentException.class, () ->
                userService.updateUser(id, Map.of("invalidField", "value"))
        );
    }

    // ─── DELETE USER ──────────────────────────────────────────────────────────

    @Test
    void testDeleteUser_existingUser_deletesSuccessfully() {
        String id = userService.getUsers(null).get(0).getId();
        userService.deleteUser(id);
        assertEquals(2, userService.getUsers(null).size());
    }

    @Test
    void testDeleteUser_userNotFound_throwsException() {
        assertThrows(NoSuchElementException.class, () ->
                userService.deleteUser("non-existent-id")
        );
    }

    // ─── AUTH ─────────────────────────────────────────────────────────────────

    @Test
    void testFindByTaxId_existingUser_returnsUser() {
        assertTrue(userService.findByTaxId("AARR990101XXX").isPresent());
    }

    @Test
    void testFindByTaxId_nonExistingUser_returnsEmpty() {
        assertTrue(userService.findByTaxId("XXXX000000XXX").isEmpty());
    }

    @Test
    void testValidatePassword_correctPassword_returnsTrue() {
        String encrypted = userService.findByTaxId("AARR990101XXX")
                .get().getPassword();
        assertTrue(userService.validatePassword(
                "7c4a8d09ca3762af61e59520943dc26494f8941b", encrypted
        ));
    }

    @Test
    void testValidatePassword_wrongPassword_returnsFalse() {
        String encrypted = userService.findByTaxId("AARR990101XXX")
                .get().getPassword();
        assertFalse(userService.validatePassword("wrongpassword", encrypted));
    }
}