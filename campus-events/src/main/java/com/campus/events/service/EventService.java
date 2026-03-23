package com.campus.events.service;

import com.campus.events.model.Event;
import com.campus.events.model.Event.Category;
import com.campus.events.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Event business logic.
 * All database access goes through the repository.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;

    // --------------------------------------------------------
    // READ operations
    // --------------------------------------------------------

    /**
     * Retrieve all upcoming events (today or later), sorted by date.
     */
    public List<Event> getUpcomingEvents() {
        log.debug("Fetching upcoming events from {}", LocalDate.now());
        return eventRepository.findByDateGreaterThanEqualOrderByDateAscTimeAsc(LocalDate.now());
    }

    /**
     * Retrieve all events (for admin view), sorted newest first.
     */
    public List<Event> getAllEvents() {
        return eventRepository.findAllByOrderByDateDesc();
    }

    /**
     * Find a single event by its ID.
     */
    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    /**
     * Search events by keyword (searches title, description, venue).
     */
    public List<Event> searchEvents(String keyword) {
        log.debug("Searching events with keyword: {}", keyword);
        return eventRepository.searchByKeyword(keyword);
    }

    /**
     * Filter events by category (upcoming only).
     */
    public List<Event> getEventsByCategory(Category category) {
        log.debug("Filtering events by category: {}", category);
        return eventRepository.findByCategoryAndDateGreaterThanEqualOrderByDateAsc(
                category, LocalDate.now());
    }

    /**
     * Filter and search: apply category filter and/or keyword search.
     * Either parameter can be null to skip that filter.
     */
    public List<Event> filterEvents(String keyword, Category category) {
        if (keyword != null && !keyword.isBlank() && category != null) {
            // Both filters: search by keyword then filter by category in memory
            return searchEvents(keyword).stream()
                    .filter(e -> e.getCategory() == category)
                    .toList();
        } else if (keyword != null && !keyword.isBlank()) {
            return searchEvents(keyword);
        } else if (category != null) {
            return getEventsByCategory(category);
        } else {
            return getUpcomingEvents();
        }
    }

    // --------------------------------------------------------
    // WRITE operations
    // --------------------------------------------------------

    /**
     * Save (create or update) an event.
     */
    @Transactional
    public Event saveEvent(Event event) {
        log.info("Saving event: {}", event.getTitle());
        return eventRepository.save(event);
    }

    /**
     * Delete an event by ID.
     * Also deletes all associated registrations (CascadeType.ALL).
     */
    @Transactional
    public void deleteEvent(Long id) {
        log.info("Deleting event with ID: {}", id);
        eventRepository.deleteById(id);
    }

    // --------------------------------------------------------
    // Dashboard statistics
    // --------------------------------------------------------

    public long countUpcomingEvents() {
        return eventRepository.countByDateGreaterThanEqual(LocalDate.now());
    }

    public long countTotalEvents() {
        return eventRepository.count();
    }
}
