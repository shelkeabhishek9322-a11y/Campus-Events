package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.model.Registration;
import com.campus.events.service.EventService;
import com.campus.events.service.RegistrationService;
import com.campus.events.service.RegistrationService.RegistrationException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controller for all public-facing pages:
 * - Home page (/)
 * - Event listing (/events)
 * - Event search (/events/search)
 * - Event detail (/events/{id})
 * - Student registration (/events/{id}/register)
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class EventController {

    private final EventService eventService;
    private final RegistrationService registrationService;

    // --------------------------------------------------------
    // Home Page
    // --------------------------------------------------------

    /**
     * GET /
     * Home page — shows upcoming events and category filter UI.
     */
    @GetMapping("/")
    public String home(Model model) {
        List<Event> upcomingEvents = eventService.getUpcomingEvents();
        model.addAttribute("events", upcomingEvents);
        model.addAttribute("categories", Event.Category.values());
        model.addAttribute("pageTitle", "Home");
        return "index";
    }

    // --------------------------------------------------------
    // Event Listing & Search
    // --------------------------------------------------------

    /**
     * GET /events
     * List all upcoming events with optional category filter.
     */
    @GetMapping("/events")
    public String listEvents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Event.Category category,
            Model model) {

        List<Event> events = eventService.filterEvents(keyword, category);

        model.addAttribute("events", events);
        model.addAttribute("categories", Event.Category.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "All Events");
        return "events/list";
    }

    /**
     * GET /events/search
     * Search events — can also be accessed via the search bar.
     */
    @GetMapping("/events/search")
    public String searchEvents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Event.Category category,
            Model model) {
        return listEvents(keyword, category, model);
    }

    // --------------------------------------------------------
    // Event Detail
    // --------------------------------------------------------

    /**
     * GET /events/{id}
     * Show a single event's details and registration form.
     */
    @GetMapping("/events/{id}")
    public String eventDetail(@PathVariable Long id, Model model) {
        Optional<Event> eventOpt = eventService.getEventById(id);

        if (eventOpt.isEmpty()) {
            log.warn("Event not found for ID: {}", id);
            return "redirect:/?error=Event+not+found";
        }

        Event event = eventOpt.get();
        long registrationCount = registrationService.countRegistrations(id);

        model.addAttribute("event", event);
        model.addAttribute("registrationCount", registrationCount);
        model.addAttribute("registration", new Registration()); // blank form object
        model.addAttribute("pageTitle", event.getTitle());
        return "events/detail";
    }

    // --------------------------------------------------------
    // Student Registration
    // --------------------------------------------------------

    /**
     * POST /events/{id}/register
     * Process a student's registration submission.
     */
    @PostMapping("/events/{id}/register")
    public String registerForEvent(
            @PathVariable Long id,
            @Valid @ModelAttribute("registration") Registration registration,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        // If validation errors, reload the detail page with errors
        if (bindingResult.hasErrors()) {
            Optional<Event> eventOpt = eventService.getEventById(id);
            if (eventOpt.isEmpty()) {
                return "redirect:/";
            }
            Event event = eventOpt.get();
            long registrationCount = registrationService.countRegistrations(id);
            model.addAttribute("event", event);
            model.addAttribute("registrationCount", registrationCount);
            model.addAttribute("pageTitle", event.getTitle());
            return "events/detail";
        }

        try {
            registrationService.registerForEvent(id, registration);
            redirectAttributes.addFlashAttribute("successMessage",
                "🎉 You have successfully registered! See you at the event.");
        } catch (RegistrationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/events/" + id;
    }
}
