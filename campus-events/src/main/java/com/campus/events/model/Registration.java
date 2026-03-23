package com.campus.events.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entity representing a student's registration for an event.
 * Maps to the `registrations` table in the database.
 */
@Entity
@Table(
    name = "registrations",
    // Prevent duplicate registrations: one student per event
    uniqueConstraints = @UniqueConstraint(
        name = "uk_event_student",
        columnNames = {"event_id", "student_email"}
    )
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The event this registration belongs to.
     * Many registrations → one event.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @NotBlank(message = "Student name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(name = "student_name", nullable = false, length = 100)
    private String studentName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Column(name = "student_email", nullable = false, length = 150)
    private String studentEmail;

    @NotBlank(message = "Student ID is required")
    @Pattern(regexp = "^[A-Za-z0-9]{4,20}$",
             message = "Student ID must be 4–20 alphanumeric characters")
    @Column(name = "student_id", nullable = false, length = 20)
    private String studentId;

    /**
     * Automatically set to the current timestamp when a registration is created.
     */
    @CreationTimestamp
    @Column(name = "registered_at", nullable = false, updatable = false)
    private LocalDateTime registeredAt;
}
