package com.aoop.project.controller;

import com.aoop.project.dto.DonationInput;
import com.aoop.project.model.FoodDonation;
import com.aoop.project.service.FoodDonationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donations")
public class FoodDonationController {
    private final FoodDonationService donations;

    public FoodDonationController(FoodDonationService donations) {
        this.donations = donations;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodDonation add(@Valid @RequestBody DonationInput input) {
        return donations.addDonation(input);
    }

    @GetMapping
    public List<FoodDonation> mine() {
        return donations.mine();
    }

    @GetMapping("/available")
    public List<FoodDonation> available() {
        return donations.available();
    }

    @GetMapping("/received")
    public List<FoodDonation> received() {
        return donations.received();
    }

    @GetMapping("/donor/{donorId}")
    public List<FoodDonation> byDonor(@PathVariable String donorId) {
        return donations.byDonor(donorId);
    }

    @GetMapping("/{id}")
    public FoodDonation get(@PathVariable String id) {
        return donations.get(id);
    }

    @PutMapping("/{id}")
    public FoodDonation update(@PathVariable String id, @Valid @RequestBody DonationInput input) {
        return donations.update(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        donations.delete(id);
    }
}
