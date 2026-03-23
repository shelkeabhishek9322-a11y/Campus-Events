package com.campus.events.service;

import com.campus.events.model.Event;
import com.campus.events.model.Registration;
import com.campus.events.repository.EventRepository;
import com.campus.events.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for Registration business logic.
 * Handles all registration rules: duplicate checks, capacity checks, etc.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;

    // --------------------------------------------------------
    // Custom exception for registration failures
    // --------------------------------------------------------

    public static class RegistrationException extends RuntimeException {
        public RegistrationException(String message) {
            super(message);
        }
    }

    // --------------------------------------------------------
    // READ operations
    // --------------------------------------------------------

    /**
     * Get all registrations for a specific event.
     */
    public List<Registration> getRegistrationsForEvent(Long eventId) {
        return registrationRepository.findByEventIdOrderByRegisteredAtDesc(eventId);
    }

    /**
     * Check if a student is already registered for an event.
     */
    public boolean isAlreadyRegistered(Long eventId, String studentEmail) {
        return registrationRepository.existsByEventIdAndStudentEmail(eventId, studentEmail);
    }

    /**
     * Count registrations for a specific event.
     */
    public long countRegistrations(Long eventId) {
        return registrationRepository.countByEventId(eventId);
    }

    /**
     * Get all registrations across all events (admin view).
     */
    public List<Registration> getAllRegistrations() {
        return registrationRepository.findAll();
    }

    public long countTotalRegistrations() {
        return registrationRepository.countAllRegistrations();
    }

    // --------------------------------------------------------
    // WRITE operations
    // --------------------------------------------------------

    /**
     * Register a student for an event.
     * Validates: event exists, not full, not duplicate.
     *
     * @throws RegistrationException if any business rule is violated
     */
    @Transactional
    public Registration registerForEvent(Long eventId, Registration registration) {
        // 1. Verify event exists
        Optional<Event> eventOpt = eventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            throw new RegistrationException("Event not found with ID: " + eventId);
        }

        Event event = eventOpt.get();

        // 2. Check for duplicate registration
        if (registrationRepository.existsByEventIdAndStudentEmail(eventId, registration.getStudentEmail())) {
            throw new RegistrationException(
                "You are already registered for this event with email: " + registration.getStudentEmail());
        }

        // 3. Check capacity
        long currentCount = registrationRepository.countByEventId(eventId);
        if (currentCount >= event.getMaxAttendees()) {
            throw new RegistrationException("This event is fully booked. No more seats available.");
        }

        // 4. Link registration to event and save
        registration.setEvent(event);
        Registration saved = registrationRepository.save(registration);
        log.info("Registered {} ({}) for event '{}'",
                registration.getStudentName(), registration.getStudentEmail(), event.getTitle());
        return saved;
    }

    /**
     * Cancel/delete a registration by ID.
     */
    @Transactional
    public void deleteRegistration(Long registrationId) {
        log.info("Deleting registration ID: {}", registrationId);
        registrationRepository.deleteById(registrationId);
    }
}
