
package com.aoop.project.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.aoop.project.model.NGO;
import com.aoop.project.model.Volunteer;
import com.aoop.project.service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Get all NGOs
    @GetMapping("/ngos")
    public ResponseEntity<List<NGO>> getAllNGOs() {
        return ResponseEntity.ok(adminService.getAllNGOs());
    }

    // Get pending NGOs
    @GetMapping("/ngos/pending")
    public ResponseEntity<List<NGO>> getPendingNGOs() {
        return ResponseEntity.ok(
                adminService.getPendingNGOs());
    }

    // Approve NGO
    @PutMapping("/ngos/{ngoId}/approve")
    public ResponseEntity<NGO> approveNGO(
            @PathVariable String ngoId) {

        return ResponseEntity.ok(
                adminService.approveNGO(ngoId));
    }

    // Reject NGO
    @PutMapping("/ngos/{ngoId}/reject")
    public ResponseEntity<NGO> rejectNGO(
            @PathVariable String ngoId) {

        return ResponseEntity.ok(
                adminService.rejectNGO(ngoId));
    }

    // Get all volunteers
    @GetMapping("/volunteers")
    public ResponseEntity<List<Volunteer>> getAllVolunteers() {
        return ResponseEntity.ok(
                adminService.getAllVolunteers());
    }

    // Get pending volunteers
    @GetMapping("/volunteers/pending")
    public ResponseEntity<List<Volunteer>> getPendingVolunteers() {
        return ResponseEntity.ok(
                adminService.getPendingVolunteers());
    }

    // Approve volunteer
    @PutMapping("/volunteers/{volunteerId}/approve")
    public ResponseEntity<Volunteer> approveVolunteer(
            @PathVariable String volunteerId) {

        return ResponseEntity.ok(
                adminService.approveVolunteer(volunteerId));
    }

    // Reject volunteer
    @PutMapping("/volunteers/{volunteerId}/reject")
    public ResponseEntity<Volunteer> rejectVolunteer(
            @PathVariable String volunteerId) {

        return ResponseEntity.ok(
                adminService.rejectVolunteer(volunteerId));
    }
}
