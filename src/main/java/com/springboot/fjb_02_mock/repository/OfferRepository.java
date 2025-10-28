package com.springboot.fjb_02_mock.repository;

import com.springboot.fjb_02_mock.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
	
}
