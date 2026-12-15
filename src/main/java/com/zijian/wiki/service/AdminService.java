/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.service;

import com.zijian.wiki.model.Admin;
import com.zijian.wiki.repository.AdminRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for administrator accounts: login checking and registration.
 * The controller never talks to the repository directly, it always goes through
 * this service.
 */
@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordService passwordService;

    // Constructor injection, preferred over field injection because it keeps the
    // class easy to unit test.
    public AdminService(AdminRepository adminRepository, PasswordService passwordService) {
        this.adminRepository = adminRepository;
        this.passwordService = passwordService;
    }

    /**
     * Checks the submitted username and password.
     *
     * @return the Admin when the credentials are correct, otherwise empty
     */
    public Optional<Admin> authenticate(String username, String plainPassword) {
        if (username == null || username.isBlank() || plainPassword == null || plainPassword.isEmpty()) {
            return Optional.empty();
        }
        Admin admin = adminRepository.findByUsername(username.trim()).orElse(null);
        if (admin == null) {
            return Optional.empty();
        }
        // The submitted password is hashed and compared with the stored hash.
        return passwordService.matches(plainPassword, admin.getPasswordHash())
                ? Optional.of(admin)
                : Optional.empty();
    }

    /**
     * Registers a new admin. The password is hashed before it reaches the database.
     */
    public Admin register(String username, String plainPassword) {
        String cleanName = username == null ? "" : username.trim();
        if (cleanName.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters");
        }
        if (plainPassword == null || plainPassword.length() < 3) {
            throw new IllegalArgumentException("Password must be at least 3 characters");
        }
        if (adminRepository.existsByUsername(cleanName)) {
            throw new IllegalArgumentException("That username is already taken");
        }
        return adminRepository.save(new Admin(cleanName, passwordService.hash(plainPassword)));
    }

    public boolean usernameExists(String username) {
        return username != null && adminRepository.existsByUsername(username.trim());
    }

    /** All registered accounts sorted by username, used by the manage accounts page. */
    public List<Admin> findAll() {
        return adminRepository.findAllByOrderByUsernameAsc();
    }

    public Optional<Admin> findById(Long id) {
        return adminRepository.findById(id);
    }

    /** Deletes an account. The controller stops the current account deleting itself. */
    @Transactional
    public void deleteById(Long id) {
        adminRepository.deleteById(id);
    }
}
