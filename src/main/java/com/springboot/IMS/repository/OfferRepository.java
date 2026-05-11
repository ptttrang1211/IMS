package com.springboot.IMS.repository;

import com.springboot.IMS.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
    boolean existsByCandidateCandidateId(Long candidateId);

    Offer findByCandidateCandidateId(Long candidateId);

    List<Offer> findAllByOrderByOfferIdDesc();

    List<Offer> findByApproverEmailOrderByOfferIdDesc(String email);

    List<Offer> findByDueDateBetweenOrderByOfferIdDesc(LocalDate fromDate, LocalDate toDate);
}
