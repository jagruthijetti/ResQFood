/* manage NGO registration and information.

It will allow us to:
- Register an NGO.
- Find an NGO by its ID.
- Find an NGO using its user ID.
- Find an NGO using its email.
- Find NGOs by city.
- View all registered NGOs.
*/


package com.aoop.project.service;

import com.aoop.project.model.NGO;
import com.aoop.project.repository.NGORepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NGOService {

    private final NGORepository ngoRepository;

    public NGOService(NGORepository ngoRepository) {
        this.ngoRepository = ngoRepository;
    }

    // Register a new NGO
    public NGO registerNGO(NGO ngo) {

        if (ngoRepository.findByUserId(ngo.getUserId()).isPresent()) {
            throw new RuntimeException("NGO already registered for this user");
        }

        return ngoRepository.save(ngo);
    }

    // Get NGO by ID
    public Optional<NGO> getNGOById(String id) {
        return ngoRepository.findById(id);
    }

    // Get NGO by user ID
    public Optional<NGO> getNGOByUserId(String userId) {
        return ngoRepository.findByUserId(userId);
    }

    // Get NGO by email
    public Optional<NGO> getNGOByEmail(String email) {
        return ngoRepository.findByEmail(email);
    }

    // Get NGOs by city
    public List<NGO> getNGOsByCity(String city) {
        return ngoRepository.findByCity(city);
    }

    // Get all NGOs
    public List<NGO> getAllNGOs() {
        return ngoRepository.findAll();
    }
}

