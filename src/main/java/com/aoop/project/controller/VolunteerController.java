package com.aoop.project.controller;

import com.aoop.project.dto.VolunteerInput;
import com.aoop.project.model.Volunteer;
import com.aoop.project.service.VolunteerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/volunteers")
public class VolunteerController {
    private final VolunteerService profiles;

    public VolunteerController(VolunteerService profiles) {
        this.profiles = profiles;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Volunteer create(@Valid @RequestBody VolunteerInput input) {
        return profiles.create(input);
    }

    @GetMapping("/me")
    public Volunteer mine() {
        return profiles.mine();
    }

    @GetMapping("/{id}")
    public Volunteer byId(@PathVariable String id) {
        return profiles.byId(id);
    }

    @GetMapping("/user/{userId}")
    public Volunteer byUser(@PathVariable String userId) {
        return profiles.byUser(userId);
    }

    @GetMapping
    public List<Volunteer> all() {
        return profiles.all();
    }

    @GetMapping("/city/{city}")
    public List<Volunteer> byCity(@PathVariable String city) {
        return profiles.byCity(city);
    }

    @GetMapping("/status/{status}")
    public List<Volunteer> byStatus(@PathVariable String status) {
        return profiles.byStatus(status);
    }

    @PutMapping("/me/availability")
    public Volunteer availability(@Valid @RequestBody VolunteerInput.Availability input) {
        return profiles.availability(input);
    }
}
