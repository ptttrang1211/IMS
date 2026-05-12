package com.springboot.IMS.service;


import com.springboot.IMS.entity.Offer;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.util.List;

public interface OfferService {
    void saveOffer(Offer offer);

    List<Offer> findAllOffers();

    List<Offer> findVisibleOffers(Authentication authentication);

    Offer getOfferById(Long offerId);

    Offer approveOffer(Long offerId, String approverEmail);

    Offer rejectOffer(Long offerId, String approverEmail);

    List<Offer> findOffersForExport(LocalDate fromDate, LocalDate toDate, Authentication authentication);
}
