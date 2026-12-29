package com.aoop.project.controller;

import com.aoop.project.dto.NGOInput;
import com.aoop.project.model.NGO;
import com.aoop.project.service.NGOService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ngos")
public class NGOController {
    private final NGOService profiles;

    public NGOController(NGOService profiles) {
        this.profiles = profiles;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NGO create(@Valid @RequestBody NGOInput input) {
        return profiles.create(input);
    }

    @GetMapping("/me")
    public NGO mine() {
        return profiles.mine();
    }

    @GetMapping("/{id}")
    public NGO byId(@PathVariable String id) {
        return profiles.byId(id);
    }

    @GetMapping("/user/{userId}")
    public NGO byUser(@PathVariable String userId) {
        return profiles.byUser(userId);
    }

    @GetMapping
    public List<NGO> all() {
        return profiles.all();
    }

    @GetMapping("/city/{city}")
    public List<NGO> byCity(@PathVariable String city) {
        return profiles.byCity(city);
    }

    @GetMapping("/status/{status}")
    public List<NGO> byStatus(@PathVariable String status) {
        return profiles.byStatus(status);
    }
}
