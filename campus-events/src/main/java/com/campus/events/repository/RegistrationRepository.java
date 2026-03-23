package com.campus.events.repository;

import com.campus.events.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Registration CRUD operations.
 */
@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    /**
     * Find all registrations for a given event.
     */
    List<Registration> findByEventIdOrderByRegisteredAtDesc(Long eventId);

    /**
     * Check if a student (by email) is already registered for a specific event.
     */
    boolean existsByEventIdAndStudentEmail(Long eventId, String studentEmail);

    /**
     * Find a specific registration by event and student email.
     */
    Optional<Registration> findByEventIdAndStudentEmail(Long eventId, String studentEmail);

    /**
     * Count total registrations for a given event.
     */
    long countByEventId(Long eventId);

    /**
     * Find all registrations by a specific student (by email).
     */
    List<Registration> findByStudentEmailOrderByRegisteredAtDesc(String studentEmail);

    /**
     * Total number of registrations across all events (for admin dashboard).
     */
    @Query("SELECT COUNT(r) FROM Registration r")
    long countAllRegistrations();
}
