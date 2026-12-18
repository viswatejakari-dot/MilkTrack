
package com.milktrack.milktrack.service;

import com.milktrack.milktrack.entity.Vendor;
import com.milktrack.milktrack.repository.VendorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;

    public VendorService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    // Validate vendor details
    private void validateVendor(Vendor vendor) {

        if (vendor.getName() == null ||
            vendor.getName().isBlank()) {

            throw new IllegalArgumentException(
                "Vendor name cannot be empty."
            );
        }
    }

    // Register a new vendor
    public Vendor addVendor(Vendor vendor) {

        if (vendor.getVendorId() == null ||
            vendor.getVendorId() < 1 ||
            vendor.getVendorId() > 500) {

            throw new IllegalArgumentException(
                "Vendor ID must be between 1 and 500."
            );
        }

        validateVendor(vendor);

        if (vendorRepository.existsById(vendor.getVendorId())) {

            throw new IllegalArgumentException(
                "This Vendor ID is already registered."
            );
        }

        vendor.setName(vendor.getName().trim());

        // New vendors are active by default
        vendor.setActive(true);

        return vendorRepository.save(vendor);
    }

    // Get all vendors
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    // Get only active vendors
    public List<Vendor> getActiveVendors() {

        return vendorRepository.findByActiveTrue();
    }

    // Find vendor using ID
    public Vendor getVendorById(Integer vendorId) {

        return vendorRepository.findById(vendorId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Vendor not found.")
                );
    }

    // Update existing vendor
    public Vendor updateVendor(
            Integer vendorId,
            Vendor updatedVendor) {

        Vendor existingVendor = getVendorById(vendorId);

        validateVendor(updatedVendor);

        existingVendor.setName(updatedVendor.getName().trim());
        existingVendor.setPhone(updatedVendor.getPhone());
        existingVendor.setVillage(updatedVendor.getVillage());

        return vendorRepository.save(existingVendor);
    }

    // Deactivate vendor
    @Transactional
    public Vendor deactivateVendor(Integer vendorId) {

        Vendor vendor = getVendorById(vendorId);

        vendor.setActive(false);

        return vendorRepository.save(vendor);
    }

    // Activate vendor
    @Transactional
    public Vendor activateVendor(Integer vendorId) {

        Vendor vendor = getVendorById(vendorId);

        vendor.setActive(true);

        return vendorRepository.save(vendor);
    }
}
