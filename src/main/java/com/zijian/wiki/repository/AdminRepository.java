/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.repository;

import com.zijian.wiki.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for admin accounts. Spring Data JPA generates the SQL, so no
 * implementation class is required. The method name is translated into
 * "select * from admin where username = ?".
 */
public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByUsername(String username);

    boolean existsByUsername(String username);

    List<Admin> findAllByOrderByUsernameAsc();
}
