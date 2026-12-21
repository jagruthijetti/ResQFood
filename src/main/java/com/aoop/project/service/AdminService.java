
package com.aoop.project.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.aoop.project.model.NGO;
import com.aoop.project.model.Volunteer;
import com.aoop.project.repository.NGORepository;
import com.aoop.project.repository.VolunteerRepository;

@Service
public class AdminService {

    private final NGORepository ngoRepository;
    private final VolunteerRepository volunteerRepository;

    public AdminService(
            NGORepository ngoRepository,
            VolunteerRepository volunteerRepository) {

        this.ngoRepository = ngoRepository;
        this.volunteerRepository = volunteerRepository;
    }

    // Get all NGOs
    public List<NGO> getAllNGOs() {
        return ngoRepository.findAll();
    }

    // Get all volunteers
    public List<Volunteer> getAllVolunteers() {
        return volunteerRepository.findAll();
    }

    // Get NGOs awaiting verification
    public List<NGO> getPendingNGOs() {
        return ngoRepository.findByVerificationStatus(
                NGO.STATUS_PENDING);
    }

    // Get volunteers awaiting verification
    public List<Volunteer> getPendingVolunteers() {
        return volunteerRepository.findByVerificationStatus(
                Volunteer.STATUS_PENDING);
    }

    // Approve an NGO
    public NGO approveNGO(String ngoId) {

        NGO ngo = ngoRepository.findById(ngoId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "NGO not found"));

        if (!NGO.STATUS_PENDING.equals(
                ngo.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only pending NGOs can be approved");
        }

        ngo.setVerificationStatus(NGO.STATUS_APPROVED);

        return ngoRepository.save(ngo);
    }

    // Reject an NGO
    public NGO rejectNGO(String ngoId) {

        NGO ngo = ngoRepository.findById(ngoId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "NGO not found"));

        if (!NGO.STATUS_PENDING.equals(
                ngo.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only pending NGOs can be rejected");
        }

        ngo.setVerificationStatus(NGO.STATUS_REJECTED);

        return ngoRepository.save(ngo);
    }

    // Approve a volunteer
    public Volunteer approveVolunteer(String volunteerId) {

        Volunteer volunteer = volunteerRepository.findById(
                volunteerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Volunteer not found"));

        if (!Volunteer.STATUS_PENDING.equals(
                volunteer.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only pending volunteers can be approved");
        }

        volunteer.setVerificationStatus(
                Volunteer.STATUS_APPROVED);

        return volunteerRepository.save(volunteer);
    }

    // Reject a volunteer
    public Volunteer rejectVolunteer(String volunteerId) {

        Volunteer volunteer = volunteerRepository.findById(
                volunteerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Volunteer not found"));

        if (!Volunteer.STATUS_PENDING.equals(
                volunteer.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only pending volunteers can be rejected");
        }

        volunteer.setVerificationStatus(
                Volunteer.STATUS_REJECTED);

        return volunteerRepository.save(volunteer);
    }
}
