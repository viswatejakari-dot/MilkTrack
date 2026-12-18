
package com.milktrack.milktrack.service;

import com.milktrack.milktrack.entity.Buyer;
import com.milktrack.milktrack.repository.BuyerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuyerService {

    private final BuyerRepository buyerRepository;

    public BuyerService(BuyerRepository buyerRepository) {
        this.buyerRepository = buyerRepository;
    }

    // Register a new monthly buyer
    @Transactional
    public Buyer addBuyer(Buyer buyer) {

        validateBuyer(buyer);

        buyer.setActive(true);

        return buyerRepository.save(buyer);
    }

    // Get all active monthly buyers
    public List<Buyer> getActiveBuyers() {
        return buyerRepository.findByActiveTrue();
    }

    // Get all inactive monthly buyers
    public List<Buyer> getInactiveBuyers() {
        return buyerRepository.findByActiveFalse();
    }

    // Get buyer by ID
    public Buyer getBuyerById(Integer buyerId) {

        return buyerRepository.findById(buyerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Buyer not found.")
                );
    }

    // Update buyer details
    @Transactional
    public Buyer updateBuyer(Integer buyerId, Buyer updatedBuyer) {

        Buyer buyer = getBuyerById(buyerId);

        validateBuyer(updatedBuyer);

        buyer.setBuyerName(updatedBuyer.getBuyerName().trim());
        buyer.setPhoneNumber(updatedBuyer.getPhoneNumber().trim());
        buyer.setDeliverySlot(updatedBuyer.getDeliverySlot());

        return buyerRepository.save(buyer);
    }

    // Deactivate buyer
    @Transactional
    public void deactivateBuyer(Integer buyerId) {

        Buyer buyer = getBuyerById(buyerId);

        buyer.setActive(false);

        buyerRepository.save(buyer);
    }

    // Activate buyer
    @Transactional
    public void activateBuyer(Integer buyerId) {

        Buyer buyer = getBuyerById(buyerId);

        buyer.setActive(true);

        buyerRepository.save(buyer);
    }

    // Validate buyer details
    private void validateBuyer(Buyer buyer) {

        if (buyer.getBuyerName() == null ||
                buyer.getBuyerName().isBlank()) {

            throw new IllegalArgumentException(
                    "Buyer name is required."
            );
        }

        if (buyer.getPhoneNumber() == null ||
                !buyer.getPhoneNumber().trim().matches("\\d{10}")) {

            throw new IllegalArgumentException(
                    "Enter a valid 10-digit phone number."
            );
        }

        if (buyer.getDeliverySlot() == null ||
                !(buyer.getDeliverySlot().equals("Morning") ||
                  buyer.getDeliverySlot().equals("Evening"))) {

            throw new IllegalArgumentException(
                    "Select Morning or Evening delivery slot."
            );
        }
    }
}
