
package com.aoop.project.controller;

import com.aoop.project.model.Volunteer;
import com.aoop.project.service.VolunteerService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/volunteers")
@CrossOrigin(origins = "*")
public class VolunteerController {

    private final VolunteerService volunteerService;

    public VolunteerController(VolunteerService volunteerService) {
        this.volunteerService = volunteerService;
    }

    // Register volunteer profile
    @PostMapping
    public ResponseEntity<?> registerVolunteer(
            @RequestBody Volunteer volunteer) {

        try {
            Volunteer savedVolunteer =
                    volunteerService.registerVolunteer(volunteer);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedVolunteer);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Get all volunteers
    @GetMapping
    public ResponseEntity<List<Volunteer>> getAllVolunteers() {
        return ResponseEntity.ok(
                volunteerService.getAllVolunteers());
    }

    // Get volunteer by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getVolunteerById(
            @PathVariable String id) {

        try {
            return ResponseEntity.ok(
                    volunteerService.getVolunteerById(id));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Get volunteer by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getVolunteerByUserId(
            @PathVariable String userId) {

        try {
            return ResponseEntity.ok(
                    volunteerService.getVolunteerByUserId(userId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Get volunteers by city
    @GetMapping("/city/{city}")
    public ResponseEntity<List<Volunteer>> getVolunteersByCity(
            @PathVariable String city) {

        return ResponseEntity.ok(
                volunteerService.getVolunteersByCity(city));
    }

    // Get volunteers by verification status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Volunteer>> getVolunteersByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                volunteerService.getVolunteersByStatus(status));
    }
}

