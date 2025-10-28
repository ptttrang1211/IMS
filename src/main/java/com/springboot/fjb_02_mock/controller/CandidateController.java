package com.springboot.fjb_02_mock.controller;

import com.springboot.fjb_02_mock.entity.Candidate;
import com.springboot.fjb_02_mock.service.CandidateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/candidates")
public class CandidateController {

	@Autowired
	private CandidateService candidateService;


	@GetMapping("/new")
	public String showCreateForm(Model model) {
		model.addAttribute("candidate", new Candidate());
		return "create-candidate"; // Name of the Thymeleaf template
	}

	@PostMapping("/new")
	public String saveCandidate(@ModelAttribute Candidate candidate, @RequestParam("cvFile") MultipartFile cvFile,
								RedirectAttributes redirectAttributes) {
		try {
			// Check if the CV file is not empty
			if (!cvFile.isEmpty()) {
				// Convert the MultipartFile to a byte array and set it in the candidate entity
				candidate.setCv(cvFile.getBytes());
			} else {
				// Explicitly set CV to null if the file is empty
				candidate.setCv(null);
			}

			// Save the candidate using the service
			    candidateService.saveCandidate(candidate);

			// Add a success message to be displayed after redirect
			redirectAttributes.addFlashAttribute("successMessage", "Candidate saved successfully.");

			// Redirect to the list view after saving
			return "redirect:/candidates/list";
		} catch (IOException e) {
			// Handle file processing errors
			redirectAttributes.addFlashAttribute("errorMessage", "Error processing the CV file.");
			e.printStackTrace();
			// Redirect back to the form in case of an error
			return "redirect:/candidates/new";
		}
	}

	@GetMapping("/list")
	public String listCandidates(@RequestParam(value = "search", required = false) String search, Model model) {
		if (search != null && !search.isEmpty()) {
			model.addAttribute("candidates", candidateService.searchCandidates(search));
			model.addAttribute("search", search);
		} else {
			model.addAttribute("candidates", candidateService.findAllCandidates());
		}
		return "candidate-list";
	}

	@GetMapping("/view/{id}")
	public String viewCandidateDetails(@PathVariable Long id, Model model) {
	      Candidate candidate = candidateService.getCandidateById(id);
	    model.addAttribute("candidate", candidate);
	    return "candidate-details";
	}

	@GetMapping("/{id}/edit")
	public String showEditCandidateForm(@PathVariable Long id, Model model) {
	    Candidate candidate = candidateService.getCandidateById(id);
	    candidate.getDob();
	    model.addAttribute("candidate", candidate);
	    return "edit-candidate";
	}

	@PostMapping("/{id}/update")
	public String updateCandidate(@PathVariable Long id, @ModelAttribute Candidate candidate) {
	    candidate.setCandidateId(id);
	    candidateService.updateCandidate(candidate);
	    return "redirect:/candidates/view/" + id;
	}

	@PostMapping("/{id}/delete")
	public String deleteCandidate(@PathVariable Long id) {
	    // Logic to change the candidate's status to BANNED
	    candidateService.changeStatusToBanned(id);
	    // Redirect back to the candidate list
	    return "redirect:/candidates/list";
	}



}
