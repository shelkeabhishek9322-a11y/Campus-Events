package com.campus.events.repository;

import com.campus.events.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Admin CRUD operations.
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Find an admin by username (used by Spring Security for authentication).
     */
    Optional<Admin> findByUsername(String username);

    /**
     * Check if an admin with the given username already exists.
     */
    boolean existsByUsername(String username);
}
