package com.aoop.project.controller;

import com.aoop.project.model.Delivery;
import com.aoop.project.service.DeliveryService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {
    private final DeliveryService deliveries;

    public DeliveryController(DeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    @GetMapping({"", "/volunteer/{ownerId}", "/ngo/{ownerId}", "/donor/{ownerId}"})
    public List<Delivery> mine(@PathVariable(required = false) String ownerId) {
        return deliveries.mine(ownerId);
    }

    @GetMapping("/available")
    public List<Delivery> available() {
        return deliveries.available();
    }

    @GetMapping("/{id}")
    public Delivery get(@PathVariable String id) {
        return deliveries.get(id);
    }

    @PutMapping({"/{id}/accept", "/{id}/accept/{volunteerId}"})
    public Delivery accept(@PathVariable String id, @PathVariable(required = false) String volunteerId) {
        return deliveries.accept(id, volunteerId);
    }

    @PutMapping({"/{id}/pickup", "/{id}/pickup/{volunteerId}"})
    public Delivery pickup(@PathVariable String id, @PathVariable(required = false) String volunteerId) {
        return deliveries.pickup(id, volunteerId);
    }

    @PutMapping({"/{id}/transit", "/{id}/transit/{volunteerId}"})
    public Delivery transit(@PathVariable String id, @PathVariable(required = false) String volunteerId) {
        return deliveries.transit(id, volunteerId);
    }

    @PutMapping({"/{id}/complete", "/{id}/complete/{volunteerId}"})
    public Delivery complete(@PathVariable String id, @PathVariable(required = false) String volunteerId) {
        return deliveries.complete(id, volunteerId);
    }
}
