package com.springboot.fjb_02_mock.service.impl;

import com.springboot.fjb_02_mock.entity.Offer;
import com.springboot.fjb_02_mock.repository.OfferRepository;
import com.springboot.fjb_02_mock.service.OfferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OfferServiceImpl implements OfferService {
	
	@Autowired
	private OfferRepository offerRepository;
	
	@Override
	public void saveOffer(Offer offer) {
		
		offerRepository.save(offer);
		
	}
	
}
