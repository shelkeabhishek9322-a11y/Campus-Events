package com.campus.events.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Entity representing a campus event.
 * Maps to the `events` table in the database.
 */
@Entity
@Table(name = "events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    @Column(nullable = false, length = 150)
    private String title;

    @NotBlank(message = "Description is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Event date is required")
    @FutureOrPresent(message = "Event date must be today or in the future")
    @Column(nullable = false)
    private LocalDate date;

    @NotNull(message = "Event time is required")
    @Column(nullable = false)
    private LocalTime time;

    @NotBlank(message = "Venue is required")
    @Size(max = 200, message = "Venue must be under 200 characters")
    @Column(nullable = false, length = 200)
    private String venue;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Category category;

    @NotNull(message = "Max attendees is required")
    @Min(value = 1, message = "Must allow at least 1 attendee")
    @Max(value = 10000, message = "Max attendees cannot exceed 10,000")
    @Column(name = "max_attendees", nullable = false)
    private Integer maxAttendees;

    /**
     * One event can have many registrations.
     * CascadeType.ALL: deleting an event also deletes its registrations.
     */
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Registration> registrations;

    // --------------------------------------------------------
    // Convenience / computed fields (not persisted)
    // --------------------------------------------------------

    /**
     * Returns the number of confirmed registrations for this event.
     */
    @Transient
    public int getRegistrationCount() {
        return registrations == null ? 0 : registrations.size();
    }

    /**
     * Returns true if the event still has available seats.
     */
    @Transient
    public boolean isAvailable() {
        return getRegistrationCount() < maxAttendees;
    }

    /**
     * Returns the number of remaining seats.
     */
    @Transient
    public int getRemainingSeats() {
        return maxAttendees - getRegistrationCount();
    }

    // --------------------------------------------------------
    // Enum for event categories
    // --------------------------------------------------------
    public enum Category {
        ACADEMIC("Academic"),
        SPORTS("Sports"),
        CULTURAL("Cultural"),
        TECH("Technology"),
        WORKSHOP("Workshop"),
        SEMINAR("Seminar"),
        SOCIAL("Social"),
        CAREER("Career & Internship"),
        OTHER("Other");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
