
package com.milktrack.milktrack.repository;

import com.milktrack.milktrack.entity.Vendor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Integer> {

    // Find only active vendors
    List<Vendor> findByActiveTrue();

}
