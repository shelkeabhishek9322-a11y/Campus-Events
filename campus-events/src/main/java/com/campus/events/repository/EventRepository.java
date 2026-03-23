package com.campus.events.repository;

import com.campus.events.model.Event;
import com.campus.events.model.Event.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Event CRUD operations.
 * Spring Data JPA generates the implementation automatically.
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Find all upcoming events (date >= today), ordered by date ascending.
     */
    List<Event> findByDateGreaterThanEqualOrderByDateAscTimeAsc(LocalDate date);

    /**
     * Find events by category.
     */
    List<Event> findByCategoryOrderByDateAscTimeAsc(Category category);

    /**
     * Find events on or after a specific date, filtered by category.
     */
    List<Event> findByCategoryAndDateGreaterThanEqualOrderByDateAsc(
            Category category, LocalDate date);

    /**
     * Full-text search across title, description, and venue.
     * Uses JPQL LIKE queries for broad compatibility.
     */
    @Query("SELECT e FROM Event e WHERE " +
           "LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.venue) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY e.date ASC, e.time ASC")
    List<Event> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Find events in a date range (inclusive).
     */
    List<Event> findByDateBetweenOrderByDateAscTimeAsc(LocalDate start, LocalDate end);

    /**
     * Find all events ordered by date (newest first) — for admin view.
     */
    List<Event> findAllByOrderByDateDesc();

    /**
     * Count upcoming events for the dashboard.
     */
    long countByDateGreaterThanEqual(LocalDate date);
}
