/*handles NGO registration and profile management.

It will allow us to:
- Register an NGO.
- View all registered NGOs.
- Find an NGO by ID.
- Find an NGO by user ID.
- Find NGOs by city
 */

package com.aoop.project.controller;

import com.aoop.project.model.NGO;
import com.aoop.project.service.NGOService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ngos")
@CrossOrigin(origins = "*")
public class NGOController {

    private final NGOService ngoService;

    public NGOController(NGOService ngoService) {
        this.ngoService = ngoService;
    }

    // Register a new NGO
    @PostMapping
    public ResponseEntity<?> registerNGO(@RequestBody NGO ngo) {

        try {
            NGO savedNGO = ngoService.registerNGO(ngo);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedNGO);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());

        } catch (IllegalStateException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Get all NGOs
    @GetMapping
    public ResponseEntity<List<NGO>> getAllNGOs() {
        return ResponseEntity.ok(ngoService.getAllNGOs());
    }

    // Get NGO by ID
    @GetMapping("/{id}")
    public ResponseEntity<NGO> getNGOById(@PathVariable String id) {

        Optional<NGO> ngo = ngoService.getNGOById(id);

        return ngo.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get NGO by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<NGO> getNGOByUserId(
            @PathVariable String userId) {

        Optional<NGO> ngo = ngoService.getNGOByUserId(userId);

        return ngo.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get NGOs by city
    @GetMapping("/city/{city}")
    public ResponseEntity<List<NGO>> getNGOsByCity(
            @PathVariable String city) {

        return ResponseEntity.ok(
                ngoService.getNGOsByCity(city)
        );
    }
}
