
package com.milktrack.milktrack.repository;

import com.milktrack.milktrack.entity.Buyer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BuyerRepository extends JpaRepository<Buyer, Integer> {

    List<Buyer> findByActiveTrue();

    List<Buyer> findByActiveFalse();

}
