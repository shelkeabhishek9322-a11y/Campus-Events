package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.model.Registration;
import com.campus.events.service.EventService;
import com.campus.events.service.RegistrationService;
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
 * Controller for all admin pages (protected by Spring Security).
 * Requires ROLE_ADMIN to access any /admin/** endpoint.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final EventService eventService;
    private final RegistrationService registrationService;

    // --------------------------------------------------------
    // Dashboard
    // --------------------------------------------------------

    /**
     * GET /admin/dashboard
     * Main admin overview with statistics.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalEvents", eventService.countTotalEvents());
        model.addAttribute("upcomingEvents", eventService.countUpcomingEvents());
        model.addAttribute("totalRegistrations", registrationService.countTotalRegistrations());
        model.addAttribute("recentEvents", eventService.getAllEvents());
        model.addAttribute("pageTitle", "Admin Dashboard");
        return "admin/dashboard";
    }

    // --------------------------------------------------------
    // Event Management
    // --------------------------------------------------------

    /**
     * GET /admin/events
     * List all events for management.
     */
    @GetMapping("/events")
    public String manageEvents(Model model) {
        model.addAttribute("events", eventService.getAllEvents());
        model.addAttribute("pageTitle", "Manage Events");
        return "admin/events";
    }

    /**
     * GET /admin/events/new
     * Show the create event form.
     */
    @GetMapping("/events/new")
    public String newEventForm(Model model) {
        model.addAttribute("event", new Event());
        model.addAttribute("categories", Event.Category.values());
        model.addAttribute("pageTitle", "Create New Event");
        model.addAttribute("formAction", "/admin/events/save");
        model.addAttribute("isEdit", false);
        return "admin/event-form";
    }

    /**
     * GET /admin/events/{id}/edit
     * Show the edit event form pre-populated with existing data.
     */
    @GetMapping("/events/{id}/edit")
    public String editEventForm(@PathVariable Long id, Model model,
                                RedirectAttributes redirectAttributes) {
        Optional<Event> eventOpt = eventService.getEventById(id);

        if (eventOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Event not found.");
            return "redirect:/admin/events";
        }

        model.addAttribute("event", eventOpt.get());
        model.addAttribute("categories", Event.Category.values());
        model.addAttribute("pageTitle", "Edit Event");
        model.addAttribute("formAction", "/admin/events/" + id + "/update");
        model.addAttribute("isEdit", true);
        return "admin/event-form";
    }

    /**
     * POST /admin/events/save
     * Create a new event.
     */
    @PostMapping("/events/save")
    public String createEvent(
            @Valid @ModelAttribute("event") Event event,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", Event.Category.values());
            model.addAttribute("formAction", "/admin/events/save");
            model.addAttribute("isEdit", false);
            model.addAttribute("pageTitle", "Create New Event");
            return "admin/event-form";
        }

        eventService.saveEvent(event);
        redirectAttributes.addFlashAttribute("successMessage",
                "Event \"" + event.getTitle() + "\" created successfully!");
        return "redirect:/admin/events";
    }

    /**
     * POST /admin/events/{id}/update
     * Update an existing event.
     */
    @PostMapping("/events/{id}/update")
    public String updateEvent(
            @PathVariable Long id,
            @Valid @ModelAttribute("event") Event event,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", Event.Category.values());
            model.addAttribute("formAction", "/admin/events/" + id + "/update");
            model.addAttribute("isEdit", true);
            model.addAttribute("pageTitle", "Edit Event");
            return "admin/event-form";
        }

        event.setId(id); // ensure we update the correct record
        eventService.saveEvent(event);
        redirectAttributes.addFlashAttribute("successMessage",
                "Event \"" + event.getTitle() + "\" updated successfully!");
        return "redirect:/admin/events";
    }

    /**
     * POST /admin/events/{id}/delete
     * Delete an event (and all its registrations via cascade).
     */
    @PostMapping("/events/{id}/delete")
    public String deleteEvent(@PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        Optional<Event> eventOpt = eventService.getEventById(id);
        String title = eventOpt.map(Event::getTitle).orElse("Unknown");

        eventService.deleteEvent(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Event \"" + title + "\" deleted successfully.");
        return "redirect:/admin/events";
    }

    // --------------------------------------------------------
    // Registration Management
    // --------------------------------------------------------

    /**
     * GET /admin/registrations
     * View all registrations across all events.
     */
    @GetMapping("/registrations")
    public String viewAllRegistrations(Model model) {
        List<Registration> registrations = registrationService.getAllRegistrations();
        model.addAttribute("registrations", registrations);
        model.addAttribute("pageTitle", "All Registrations");
        return "admin/registrations";
    }

    /**
     * GET /admin/events/{id}/registrations
     * View registrations for a specific event.
     */
    @GetMapping("/events/{id}/registrations")
    public String viewEventRegistrations(@PathVariable Long id, Model model,
                                          RedirectAttributes redirectAttributes) {
        Optional<Event> eventOpt = eventService.getEventById(id);
        if (eventOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Event not found.");
            return "redirect:/admin/events";
        }

        List<Registration> registrations = registrationService.getRegistrationsForEvent(id);
        model.addAttribute("event", eventOpt.get());
        model.addAttribute("registrations", registrations);
        model.addAttribute("pageTitle", "Registrations — " + eventOpt.get().getTitle());
        return "admin/event-registrations";
    }

    /**
     * POST /admin/registrations/{id}/delete
     * Remove a specific registration.
     */
    @PostMapping("/registrations/{id}/delete")
    public String deleteRegistration(@PathVariable Long id,
                                     @RequestParam(required = false) Long eventId,
                                     RedirectAttributes redirectAttributes) {
        registrationService.deleteRegistration(id);
        redirectAttributes.addFlashAttribute("successMessage", "Registration removed.");

        if (eventId != null) {
            return "redirect:/admin/events/" + eventId + "/registrations";
        }
        return "redirect:/admin/registrations";
    }
}
