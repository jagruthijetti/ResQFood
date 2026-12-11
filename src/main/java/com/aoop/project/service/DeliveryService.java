
package com.aoop.project.service;

import com.aoop.project.model.Delivery;
import com.aoop.project.model.DonationRequest;
import com.aoop.project.model.FoodDonation;
import com.aoop.project.model.NGO;
import com.aoop.project.model.Volunteer;

import com.aoop.project.repository.DeliveryRepository;
import com.aoop.project.repository.DonationRequestRepository;
import com.aoop.project.repository.FoodDonationRepository;
import com.aoop.project.repository.NGORepository;
import com.aoop.project.repository.VolunteerRepository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DonationRequestRepository requestRepository;
    private final FoodDonationRepository donationRepository;
    private final NGORepository ngoRepository;
    private final VolunteerRepository volunteerRepository;
    private final MongoTemplate mongoTemplate;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            DonationRequestRepository requestRepository,
            FoodDonationRepository donationRepository,
            NGORepository ngoRepository,
            VolunteerRepository volunteerRepository,
            MongoTemplate mongoTemplate) {

        this.deliveryRepository = deliveryRepository;
        this.requestRepository = requestRepository;
        this.donationRepository = donationRepository;
        this.ngoRepository = ngoRepository;
        this.volunteerRepository = volunteerRepository;
        this.mongoTemplate = mongoTemplate;
    }

    // Create delivery after an NGO request is approved
    public Delivery createDelivery(String requestId) {

        DonationRequest request = requestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (!DonationRequest.STATUS_APPROVED.equals(request.getStatus())) {
            throw new IllegalStateException(
                    "Only approved requests can create deliveries");
        }

        if (deliveryRepository.existsByRequestId(requestId)) {
            throw new IllegalStateException(
                    "A delivery already exists for this request");
        }

        FoodDonation donation = donationRepository
                .findById(request.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        if (!FoodDonation.STATUS_CLAIMED.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "Donation must be claimed before delivery creation");
        }

        NGO ngo = ngoRepository
                .findById(request.getNgoId())
                .orElseThrow(() ->
                        new IllegalArgumentException("NGO not found"));

        Delivery delivery = new Delivery();

        delivery.setRequestId(request.getId());
        delivery.setDonationId(donation.getId());
        delivery.setDonorId(donation.getDonorId());
        delivery.setNgoId(ngo.getId());

        delivery.setPickupAddress(donation.getPickupAddress());
        delivery.setDeliveryAddress(ngo.getAddress());

        delivery.setVolunteerId(null);
        delivery.setAssignedDate(null);
        delivery.setPickupDate(null);
        delivery.setDeliveredDate(null);

        delivery.setStatus(Delivery.STATUS_AVAILABLE);

        return deliveryRepository.save(delivery);
    }

    // Get all deliveries
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    // Get available deliveries
    public List<Delivery> getAvailableDeliveries() {
        return deliveryRepository.findByStatus(
                Delivery.STATUS_AVAILABLE);
    }

    // Get delivery by ID
    public Delivery getDeliveryById(String id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Delivery not found"));
    }

    // Get deliveries assigned to a volunteer
    public List<Delivery> getDeliveriesByVolunteer(String volunteerId) {
        return deliveryRepository.findByVolunteerId(volunteerId);
    }

    // Get deliveries for an NGO
    public List<Delivery> getDeliveriesByNGO(String ngoId) {
        return deliveryRepository.findByNgoId(ngoId);
    }

    // Get deliveries for a donor
    public List<Delivery> getDeliveriesByDonor(String donorId) {
        return deliveryRepository.findByDonorId(donorId);
    }

    // Check whether volunteer is approved
    private Volunteer getApprovedVolunteer(String volunteerId) {

        Volunteer volunteer = volunteerRepository
                .findById(volunteerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Volunteer not found"));

        if (!Volunteer.STATUS_APPROVED.equals(
                volunteer.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only approved volunteers can handle deliveries");
        }

        return volunteer;
    }

    // Volunteer accepts an available delivery
    public Delivery acceptDelivery(String deliveryId, String volunteerId) {

        getApprovedVolunteer(volunteerId);

        Delivery existingDelivery = getDeliveryById(deliveryId);

        if (!Delivery.STATUS_AVAILABLE.equals(existingDelivery.getStatus())) {
            throw new IllegalStateException(
                    "This delivery is no longer available");
        }

        // Atomic update: only one volunteer can claim an available delivery
        Query query = new Query(
                Criteria.where("id").is(deliveryId)
                        .and("status").is(Delivery.STATUS_AVAILABLE)
                        .and("volunteerId").is(null)
        );

        Update update = new Update()
                .set("volunteerId", volunteerId)
                .set("status", Delivery.STATUS_ASSIGNED)
                .set("assignedDate", LocalDateTime.now());

        Delivery assignedDelivery = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Delivery.class
        );

        if (assignedDelivery == null) {
            throw new IllegalStateException(
                    "Another volunteer has already accepted this delivery");
        }

        return assignedDelivery;
    }

    // Volunteer confirms food pickup
    public Delivery markAsPickedUp(
            String deliveryId, String volunteerId) {

        Delivery delivery = getDeliveryById(deliveryId);

        verifyAssignedVolunteer(delivery, volunteerId);

        if (!Delivery.STATUS_ASSIGNED.equals(delivery.getStatus())) {
            throw new IllegalStateException(
                    "Delivery must be assigned before pickup");
        }

        delivery.setStatus(Delivery.STATUS_PICKED_UP);
        delivery.setPickupDate(LocalDateTime.now());

        return deliveryRepository.save(delivery);
    }

    // Volunteer confirms food is in transit
    public Delivery markAsInTransit(
            String deliveryId, String volunteerId) {

        Delivery delivery = getDeliveryById(deliveryId);

        verifyAssignedVolunteer(delivery, volunteerId);

        if (!Delivery.STATUS_PICKED_UP.equals(delivery.getStatus())) {
            throw new IllegalStateException(
                    "Food must be picked up before transit");
        }

        delivery.setStatus(Delivery.STATUS_IN_TRANSIT);

        return deliveryRepository.save(delivery);
    }

    // Volunteer confirms successful delivery
    public Delivery completeDelivery(
            String deliveryId, String volunteerId) {

        Delivery delivery = getDeliveryById(deliveryId);

        verifyAssignedVolunteer(delivery, volunteerId);

        if (!Delivery.STATUS_IN_TRANSIT.equals(delivery.getStatus())) {
            throw new IllegalStateException(
                    "Delivery must be in transit before completion");
        }

        FoodDonation donation = donationRepository
                .findById(delivery.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        if (!FoodDonation.STATUS_CLAIMED.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "Donation is not in claimed status");
        }

        delivery.setStatus(Delivery.STATUS_DELIVERED);
        delivery.setDeliveredDate(LocalDateTime.now());

        donation.setStatus(FoodDonation.STATUS_COMPLETED);

        deliveryRepository.save(delivery);
        donationRepository.save(donation);

        return delivery;
    }

    // Check whether the delivery belongs to this volunteer
    private void verifyAssignedVolunteer(
            Delivery delivery, String volunteerId) {

        if (delivery.getVolunteerId() == null ||
                !delivery.getVolunteerId().equals(volunteerId)) {
            throw new IllegalStateException(
                    "This delivery is not assigned to this volunteer");
        }
    }
}
