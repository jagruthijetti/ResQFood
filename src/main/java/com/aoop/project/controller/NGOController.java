/*handles NGO registration and profile management.

It will allow us to:
- Register an NGO.
- View all registered NGOs.
- Find an NGO by ID.
- Find an NGO by user ID.
- Find NGOs by city
 */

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

import com.aoop.project.model.NGO;
import com.aoop.project.service.NGOService;

@RestController
@RequestMapping("/api/ngos")
public class NGOController {

    private final NGOService ngoService;

    public NGOController(NGOService ngoService) {
        this.ngoService = ngoService;
    }

    // Create NGO profile
    @PostMapping
    public ResponseEntity<NGO> createNGO(@RequestBody NGO ngo) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ngoService.createNGO(ngo));
    }

    // Get all NGOs
    @GetMapping
    public ResponseEntity<List<NGO>> getAllNGOs() {
        return ResponseEntity.ok(ngoService.getAllNGOs());
    }

    // Get NGO by ID
    @GetMapping("/{id}")
    public ResponseEntity<NGO> getNGOById(@PathVariable String id) {
        return ResponseEntity.ok(ngoService.getNGOById(id));
    }

    // Get NGO by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<NGO> getNGOByUserId(
            @PathVariable String userId) {
        return ResponseEntity.ok(ngoService.getNGOByUserId(userId));
    }

    // Get NGOs by city
    @GetMapping("/city/{city}")
    public ResponseEntity<List<NGO>> getNGOsByCity(
            @PathVariable String city) {
        return ResponseEntity.ok(ngoService.getNGOsByCity(city));
    }

    // Get NGOs by verification status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<NGO>> getNGOsByVerificationStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(
                ngoService.getNGOsByVerificationStatus(status));
    }
}
