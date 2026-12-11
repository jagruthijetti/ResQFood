
package com.aoop.project.controller;

import com.aoop.project.model.Delivery;
import com.aoop.project.service.DeliveryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@CrossOrigin(origins = "*")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    // Create delivery from an approved request
    @PostMapping("/request/{requestId}")
    public ResponseEntity<?> createDelivery(
            @PathVariable String requestId) {

        try {
            Delivery delivery =
                    deliveryService.createDelivery(requestId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(delivery);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Get all deliveries
    @GetMapping
    public ResponseEntity<List<Delivery>> getAllDeliveries() {
        return ResponseEntity.ok(
                deliveryService.getAllDeliveries());
    }

    // Get available deliveries
    @GetMapping("/available")
    public ResponseEntity<List<Delivery>> getAvailableDeliveries() {
        return ResponseEntity.ok(
                deliveryService.getAvailableDeliveries());
    }

    // Get delivery by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getDeliveryById(
            @PathVariable String id) {

        try {
            return ResponseEntity.ok(
                    deliveryService.getDeliveryById(id));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Get deliveries by volunteer
    @GetMapping("/volunteer/{volunteerId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByVolunteer(
            @PathVariable String volunteerId) {

        return ResponseEntity.ok(
                deliveryService.getDeliveriesByVolunteer(volunteerId));
    }

    // Get deliveries by NGO
    @GetMapping("/ngo/{ngoId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByNGO(
            @PathVariable String ngoId) {

        return ResponseEntity.ok(
                deliveryService.getDeliveriesByNGO(ngoId));
    }

    // Get deliveries by donor
    @GetMapping("/donor/{donorId}")
    public ResponseEntity<List<Delivery>> getDeliveriesByDonor(
            @PathVariable String donorId) {

        return ResponseEntity.ok(
                deliveryService.getDeliveriesByDonor(donorId));
    }

    // Volunteer accepts delivery
    @PutMapping("/{deliveryId}/accept/{volunteerId}")
    public ResponseEntity<?> acceptDelivery(
            @PathVariable String deliveryId,
            @PathVariable String volunteerId) {

        try {
            return ResponseEntity.ok(
                    deliveryService.acceptDelivery(
                            deliveryId, volunteerId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Volunteer confirms pickup
    @PutMapping("/{deliveryId}/pickup/{volunteerId}")
    public ResponseEntity<?> markAsPickedUp(
            @PathVariable String deliveryId,
            @PathVariable String volunteerId) {

        try {
            return ResponseEntity.ok(
                    deliveryService.markAsPickedUp(
                            deliveryId, volunteerId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Volunteer confirms transit
    @PutMapping("/{deliveryId}/transit/{volunteerId}")
    public ResponseEntity<?> markAsInTransit(
            @PathVariable String deliveryId,
            @PathVariable String volunteerId) {

        try {
            return ResponseEntity.ok(
                    deliveryService.markAsInTransit(
                            deliveryId, volunteerId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Volunteer confirms delivery completion
    @PutMapping("/{deliveryId}/complete/{volunteerId}")
    public ResponseEntity<?> completeDelivery(
            @PathVariable String deliveryId,
            @PathVariable String volunteerId) {

        try {
            return ResponseEntity.ok(
                    deliveryService.completeDelivery(
                            deliveryId, volunteerId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}

