
package com.aoop.project.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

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

    // Create a delivery after a request is approved
    public Delivery createDelivery(String requestId) {

        DonationRequest request = requestRepository.findById(requestId)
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

        NGO ngo = ngoRepository.findById(request.getNgoId())
                .orElseThrow(() ->
                        new IllegalArgumentException("NGO not found"));

        if (!NGO.STATUS_APPROVED.equals(ngo.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only approved NGOs can receive deliveries");
        }

        Delivery delivery = new Delivery();

        delivery.setId(null);
        delivery.setRequestId(request.getId());
        delivery.setDonationId(donation.getId());
        delivery.setDonorId(donation.getDonorId());
        delivery.setNgoId(ngo.getId());

        delivery.setVolunteerId(null);
        delivery.setPickupAddress(donation.getPickupAddress());
        delivery.setDeliveryAddress(ngo.getAddress());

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
    public Delivery getDeliveryById(String deliveryId) {
        return deliveryRepository.findById(deliveryId)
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

    // Accept a delivery
    public Delivery acceptDelivery(
            String deliveryId, String volunteerId) {

        Volunteer volunteer = volunteerRepository.findById(volunteerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Volunteer not found"));

        if (!Volunteer.STATUS_APPROVED.equals(
                volunteer.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only approved volunteers can accept deliveries");
        }

        Query query = new Query(
                Criteria.where("id").is(deliveryId)
                        .and("status").is(Delivery.STATUS_AVAILABLE)
                        .and("volunteerId").is(null));

        Update update = new Update()
                .set("volunteerId", volunteerId)
                .set("status", Delivery.STATUS_ASSIGNED)
                .set("assignedDate", LocalDateTime.now());

        Delivery delivery = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Delivery.class);

        if (delivery == null) {
            throw new IllegalStateException(
                    "Delivery is unavailable or has already been accepted");
        }

        return delivery;
    }

    // Mark delivery as picked up
    public Delivery markAsPickedUp(
            String deliveryId, String volunteerId) {

        return updateDeliveryStatus(
                deliveryId,
                volunteerId,
                Delivery.STATUS_ASSIGNED,
                Delivery.STATUS_PICKED_UP,
                "pickupDate",
                LocalDateTime.now());
    }

    // Mark delivery as in transit
    public Delivery markAsInTransit(
            String deliveryId, String volunteerId) {

        return updateDeliveryStatus(
                deliveryId,
                volunteerId,
                Delivery.STATUS_PICKED_UP,
                Delivery.STATUS_IN_TRANSIT,
                null,
                null);
    }

    // Complete delivery
    public Delivery completeDelivery(
            String deliveryId, String volunteerId) {

        Delivery delivery = getDeliveryById(deliveryId);

        if (!volunteerId.equals(delivery.getVolunteerId())) {
            throw new IllegalStateException(
                    "This delivery is not assigned to this volunteer");
        }

        if (!Delivery.STATUS_IN_TRANSIT.equals(delivery.getStatus())) {
            throw new IllegalStateException(
                    "Only deliveries in transit can be completed");
        }

        FoodDonation donation = donationRepository
                .findById(delivery.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        if (!FoodDonation.STATUS_CLAIMED.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "Donation is not in a claimed state");
        }

        Query query = new Query(
                Criteria.where("id").is(deliveryId)
                        .and("volunteerId").is(volunteerId)
                        .and("status").is(Delivery.STATUS_IN_TRANSIT));

        Update update = new Update()
                .set("status", Delivery.STATUS_DELIVERED)
                .set("deliveredDate", LocalDateTime.now());

        Delivery completedDelivery = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Delivery.class);

        if (completedDelivery == null) {
            throw new IllegalStateException(
                    "Delivery status changed or delivery could not be completed");
        }

        donation.setStatus(FoodDonation.STATUS_COMPLETED);
        donationRepository.save(donation);

        return completedDelivery;
    }

    // Common method for safe status updates
    private Delivery updateDeliveryStatus(
            String deliveryId,
            String volunteerId,
            String currentStatus,
            String newStatus,
            String dateField,
            LocalDateTime dateValue) {

        Query query = new Query(
                Criteria.where("id").is(deliveryId)
                        .and("volunteerId").is(volunteerId)
                        .and("status").is(currentStatus));

        Update update = new Update()
                .set("status", newStatus);

        if (dateField != null) {
            update.set(dateField, dateValue);
        }

        Delivery delivery = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Delivery.class);

        if (delivery == null) {
            throw new IllegalStateException(
                    "Delivery not found, not assigned to this volunteer, "
                    + "or the status transition is invalid");
        }

        return delivery;
    }
}
