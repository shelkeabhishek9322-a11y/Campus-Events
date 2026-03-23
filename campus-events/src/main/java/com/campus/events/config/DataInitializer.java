package com.campus.events.config;

import com.campus.events.model.Admin;
import com.campus.events.model.Event;
import com.campus.events.repository.AdminRepository;
import com.campus.events.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Seeds the database with:
 * 1. Default admin user (admin / admin123)
 * 2. Sample events for demonstration
 *
 * Only runs if the database is empty (idempotent).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final EventRepository eventRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedEvents();
    }

    private void seedAdmin() {
        if (!adminRepository.existsByUsername("admin")) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            adminRepository.save(admin);
            log.info("✅ Default admin created: admin / admin123");
        } else {
            log.info("Admin already exists, skipping seed.");
        }
    }

    private void seedEvents() {
        if (eventRepository.count() > 0) {
            log.info("Events already exist, skipping seed.");
            return;
        }

        LocalDate today = LocalDate.now();

        List<Event> sampleEvents = List.of(
            createEvent(
                "Annual Tech Symposium 2025",
                "Join us for a day of cutting-edge talks on AI, cloud computing, and cybersecurity. " +
                "Industry leaders and faculty present the latest research and trends.",
                today.plusDays(7), LocalTime.of(9, 0),
                "Engineering Auditorium, Block A",
                Event.Category.TECH, 300
            ),
            createEvent(
                "Inter-College Basketball Championship",
                "Root for your college team in the annual inter-college basketball championship. " +
                "Eight teams, two days of intense matches, and a grand finale.",
                today.plusDays(14), LocalTime.of(14, 0),
                "Main Sports Complex, Court 1",
                Event.Category.SPORTS, 500
            ),
            createEvent(
                "Career Fair — Spring Edition",
                "Meet 50+ top employers from tech, finance, and consulting. Bring your resume! " +
                "On-the-spot interviews available for pre-registered students.",
                today.plusDays(21), LocalTime.of(10, 0),
                "Student Activity Center",
                Event.Category.CAREER, 800
            ),
            createEvent(
                "Cultural Fest: Harmony 2025",
                "Three days of music, dance, drama, and art celebrating the diverse cultures " +
                "of our campus community. Open performances, competitions, and food stalls.",
                today.plusDays(30), LocalTime.of(17, 0),
                "Open Air Amphitheatre",
                Event.Category.CULTURAL, 2000
            ),
            createEvent(
                "Machine Learning Workshop",
                "A hands-on beginner-to-intermediate workshop on machine learning using Python and scikit-learn. " +
                "Bring your laptop! Prerequisites: basic Python knowledge.",
                today.plusDays(5), LocalTime.of(10, 0),
                "Computer Science Lab 3, Block B",
                Event.Category.WORKSHOP, 60
            ),
            createEvent(
                "Research Colloquium: Climate & Sustainability",
                "Faculty and PhD scholars present their latest research on climate change, " +
                "renewable energy, and sustainable campus initiatives. Q&A session follows.",
                today.plusDays(10), LocalTime.of(15, 30),
                "Seminar Hall 2, Administration Block",
                Event.Category.SEMINAR, 150
            ),
            createEvent(
                "Fresher's Welcome Party",
                "Welcome our newest batch of students with a fun evening of games, performances, " +
                "and food. All students welcome to join and celebrate with the freshers!",
                today.plusDays(3), LocalTime.of(18, 0),
                "Student Lounge & Courtyard",
                Event.Category.SOCIAL, 400
            ),
            createEvent(
                "Linear Algebra for Machine Learning",
                "An academic deep dive into the mathematical foundations behind ML models. " +
                "Covers matrix operations, eigenvectors, and SVD with practical examples.",
                today.plusDays(12), LocalTime.of(11, 0),
                "Lecture Hall 101, Mathematics Department",
                Event.Category.ACADEMIC, 100
            )
        );

        eventRepository.saveAll(sampleEvents);
        log.info("✅ Seeded {} sample events.", sampleEvents.size());
    }

    private Event createEvent(String title, String description, LocalDate date,
                               LocalTime time, String venue, Event.Category category,
                               int maxAttendees) {
        Event e = new Event();
        e.setTitle(title);
        e.setDescription(description);
        e.setDate(date);
        e.setTime(time);
        e.setVenue(venue);
        e.setCategory(category);
        e.setMaxAttendees(maxAttendees);
        return e;
    }
}
