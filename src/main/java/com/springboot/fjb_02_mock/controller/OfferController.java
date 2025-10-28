package com.springboot.fjb_02_mock.controller;
//package com.main.controller;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import com.main.service.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.ModelAttribute;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.ResponseBody;
//
//import com.main.constraint.ContractType;
//import com.main.constraint.Department;
//import com.main.constraint.LevelExp;
//import com.main.constraint.Position;
//import com.main.dto.CandidateDetailsRespons;
//import com.main.entity.Candidate;
//import com.main.entity.InterviewScheduleDetails;
//import com.main.entity.Offer;
//import com.main.service.CandidateService;
//import com.main.service.OfferService;
//
//@Controller
//@RequestMapping("/offer")
//public class OfferController {
//
//	@Autowired
//	private OfferService offerService;
//
//	@Autowired
//	private CandidateService candidateService;
//
//	@Autowired
//	private UserService userService;
//
//	@GetMapping("/create")
//	public String showCreateOfferForm(Model model) {
//		// Populate form data
//		model.addAttribute("offer", new Offer());
//		model.addAttribute("candidates", candidateService.getCandidatesWithPassedInterview());
//		model.addAttribute("positions", Position.values());
//		model.addAttribute("contractTypes", ContractType.values());
//		model.addAttribute("levels", LevelExp.values());
//		model.addAttribute("departments", Department.values());
//		model.addAttribute("recruiters", userService.getAllRecruiter());
//		model.addAttribute("interviewers", userService.getAllInterviewer());
//
//		return "create-offer";
//	}
//
//	@PostMapping
//	public String createOffer(@ModelAttribute("offer") Offer offer) {
//		// Save the offer
//		offerService.saveOffer(offer);
//		return "redirect:/offers";
//	}
//
//	@GetMapping("/candidate-details/{candidateId}")
//	@ResponseBody
//	public ResponseEntity<CandidateDetailsRespons> getCandidateDetails(@PathVariable Long candidateId) {
//		Candidate candidate = candidateService.getCandidateById(candidateId);
//
//		if (candidate == null) {
//			return ResponseEntity.notFound().build();
//		}
//
//		// Populate the response with candidate details
//		CandidateDetailsRespons response = new CandidateDetailsRespons();
//		response.setStatus(candidate.getStatus());
//		response.setInterviewNotes(candidate.getNote());
//
//		List<String> interviewer = new ArrayList<String>();
//		List<InterviewScheduleDetails> interviewScheduleDetails = candidate.getInterviewSchedule().getInterviewScheduleDetails();
//
//		for (InterviewScheduleDetails interviewScheduleDetail : interviewScheduleDetails) {
//			interviewer.add(interviewScheduleDetail.getUser().getName());
//		}
//
//		response.setInterviewers(
//				candidate.getInterviewSchedule() != null ? interviewer
//						: List.of());
//
//		return ResponseEntity.ok(response);
//	}
//
//}
