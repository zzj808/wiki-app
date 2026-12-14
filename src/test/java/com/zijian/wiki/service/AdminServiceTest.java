/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.service;

import com.zijian.wiki.model.Admin;
import com.zijian.wiki.repository.AdminRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test for the login logic inside AdminService.
 * The repository is mocked so the test runs without a database.
 */
@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private AdminRepository adminRepository;

    private AdminService adminService;
    private PasswordService passwordService;

    @BeforeEach
    void setUp() {
        passwordService = new PasswordService();
        adminService = new AdminService(adminRepository, passwordService);
    }

    @Test
    @DisplayName("Login succeeds with the right username and password")
    void loginSucceeds() {
        Admin stored = new Admin("1", passwordService.hash("1"));
        when(adminRepository.findByUsername("1")).thenReturn(Optional.of(stored));

        assertTrue(adminService.authenticate("1", "1").isPresent());
    }

    @Test
    @DisplayName("Login fails when the password is wrong")
    void loginFailsWithWrongPassword() {
        Admin stored = new Admin("1", passwordService.hash("1"));
        when(adminRepository.findByUsername("1")).thenReturn(Optional.of(stored));

        assertTrue(adminService.authenticate("1", "2").isEmpty());
    }

    @Test
    @DisplayName("Login fails when the username does not exist")
    void loginFailsWithUnknownUser() {
        when(adminRepository.findByUsername("nobody")).thenReturn(Optional.empty());

        assertTrue(adminService.authenticate("nobody", "1").isEmpty());
    }

    @Test
    @DisplayName("Empty input is rejected before the repository is queried")
    void blankInputIsRejected() {
        assertTrue(adminService.authenticate("  ", "1").isEmpty());
        assertTrue(adminService.authenticate("1", "").isEmpty());

        verify(adminRepository, never()).findByUsername(any());
    }

    @Test
    @DisplayName("Registering an existing username throws an error")
    void registerRejectsDuplicateUsername() {
        when(adminRepository.existsByUsername("zijian")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> adminService.register("zijian", "123"));
        verify(adminRepository, never()).save(any(Admin.class));
    }
}
