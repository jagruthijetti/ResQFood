
package com.aoop.project.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aoop.project.model.Volunteer;
import com.aoop.project.service.VolunteerService;

@RestController
@RequestMapping("/api/volunteers")
public class VolunteerController {

    private final VolunteerService volunteerService;

    public VolunteerController(VolunteerService volunteerService) {
        this.volunteerService = volunteerService;
    }

    // Create volunteer profile
    @PostMapping
    public ResponseEntity<Volunteer> createVolunteer(
            @RequestBody Volunteer volunteer) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(volunteerService.createVolunteer(volunteer));
    }

    // Get all volunteers
    @GetMapping
    public ResponseEntity<List<Volunteer>> getAllVolunteers() {

        return ResponseEntity.ok(
                volunteerService.getAllVolunteers());
    }

    // Get volunteer by ID
    @GetMapping("/{id}")
    public ResponseEntity<Volunteer> getVolunteerById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                volunteerService.getVolunteerById(id));
    }

    // Get volunteer by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<Volunteer> getVolunteerByUserId(
            @PathVariable String userId) {

        return ResponseEntity.ok(
                volunteerService.getVolunteerByUserId(userId));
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
    public ResponseEntity<List<Volunteer>> getVolunteersByVerificationStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                volunteerService.getVolunteersByVerificationStatus(status));
    }
}
