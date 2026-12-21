
package com.aoop.project.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.aoop.project.model.Delivery;
import com.aoop.project.service.DeliveryService;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    // Create delivery
    @PostMapping("/request/{requestId}")
    public ResponseEntity<Delivery> createDelivery(
            @PathVariable String requestId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deliveryService.createDelivery(requestId));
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
    public ResponseEntity<Delivery> getDeliveryById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                deliveryService.getDeliveryById(id));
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

    // Accept delivery
    @PutMapping("/{deliveryId}/accept/{volunteerId}")
    public ResponseEntity<Delivery> acceptDelivery(
            @PathVariable String deliveryId,
            @PathVariable String volunteerId) {

        return ResponseEntity.ok(
                deliveryService.acceptDelivery(deliveryId, volunteerId));
    }

    // Mark as picked up
    @PutMapping("/{deliveryId}/pickup/{volunteerId}")
    public ResponseEntity<Delivery> markAsPickedUp(
            @PathVariable String deliveryId,
            @PathVariable String volunteerId) {

        return ResponseEntity.ok(
                deliveryService.markAsPickedUp(deliveryId, volunteerId));
    }

    // Mark as in transit
    @PutMapping("/{deliveryId}/transit/{volunteerId}")
    public ResponseEntity<Delivery> markAsInTransit(
            @PathVariable String deliveryId,
            @PathVariable String volunteerId) {

        return ResponseEntity.ok(
                deliveryService.markAsInTransit(deliveryId, volunteerId));
    }

    // Complete delivery
    @PutMapping("/{deliveryId}/complete/{volunteerId}")
    public ResponseEntity<Delivery> completeDelivery(
            @PathVariable String deliveryId,
            @PathVariable String volunteerId) {

        return ResponseEntity.ok(
                deliveryService.completeDelivery(deliveryId, volunteerId));
    }
}
