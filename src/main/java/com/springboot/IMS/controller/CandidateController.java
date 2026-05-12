package com.springboot.IMS.controller;

import com.springboot.IMS.constraint.Gender;
import com.springboot.IMS.constraint.Level;
import com.springboot.IMS.constraint.Position;
import com.springboot.IMS.constraint.Skill;
import com.springboot.IMS.constraint.Status;
import com.springboot.IMS.entity.Candidate;
import com.springboot.IMS.entity.Job;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.service.CandidateService;
import com.springboot.IMS.service.JobService;
import com.springboot.IMS.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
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

	@Autowired
	private UserService userService;

	@Autowired
	private JobService jobService;

	@GetMapping("/new")
	public String showCreateForm(Model model) {
		Candidate candidate = new Candidate();
		candidate.setRecruiter(new User());
		candidate.setJob(new Job());
		model.addAttribute("candidate", candidate);
		populateCandidateForm(model);
		return "create-candidate"; // Name of the Thymeleaf template
	}

	@PostMapping("/new")
	public String saveCandidate(@Valid @ModelAttribute Candidate candidate,
								BindingResult bindingResult,
								@RequestParam("cvFile") MultipartFile cvFile,
								Model model,
								RedirectAttributes redirectAttributes) {
		try {
			if (bindingResult.hasErrors()) {
				populateCandidateForm(model);
				ensureCandidateNestedObjects(candidate);
				return "create-candidate";
			}

			if (!cvFile.isEmpty()) {
				candidate.setCv(cvFile.getBytes());
			}

			candidateService.saveCandidate(candidate);
			redirectAttributes.addFlashAttribute("successMessage", "Candidate saved successfully.");
			return "redirect:/candidates/list";
		} catch (IOException e) {
			redirectAttributes.addFlashAttribute("errorMessage", "Error processing the CV file.");
			return "redirect:/candidates/new";
		} catch (RuntimeException ex) {
			populateCandidateForm(model);
			ensureCandidateNestedObjects(candidate);
			model.addAttribute("candidate", candidate);
			model.addAttribute("errorMessage", ex.getMessage());
			return "create-candidate";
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
		if (candidate.getRecruiter() == null) {
			candidate.setRecruiter(new User());
		}
		if (candidate.getJob() == null) {
			candidate.setJob(new Job());
		}
	    model.addAttribute("candidate", candidate);
		populateCandidateForm(model);
	    return "edit-candidate";
	}

	@PostMapping("/{id}/update")
	public String updateCandidate(@PathVariable Long id,
								  @Valid @ModelAttribute Candidate candidate,
								  BindingResult bindingResult,
								  @RequestParam(value = "cvFile", required = false) MultipartFile cvFile,
								  Model model,
								  RedirectAttributes redirectAttributes) {
		try {
			if (bindingResult.hasErrors()) {
				populateCandidateForm(model);
				ensureCandidateNestedObjects(candidate);
				model.addAttribute("candidate", candidate);
				return "edit-candidate";
			}

			candidate.setCandidateId(id);

			if (cvFile != null && !cvFile.isEmpty()) {
				candidate.setCv(cvFile.getBytes());
			}

			candidateService.updateCandidate(candidate);
			redirectAttributes.addFlashAttribute("successMessage", "Candidate updated successfully.");
			return "redirect:/candidates/view/" + id;
		} catch (IOException e) {
			populateCandidateForm(model);
			ensureCandidateNestedObjects(candidate);
			model.addAttribute("candidate", candidate);
			model.addAttribute("errorMessage", "Error processing the CV file.");
			return "edit-candidate";
		} catch (RuntimeException ex) {
			populateCandidateForm(model);
			ensureCandidateNestedObjects(candidate);
			model.addAttribute("candidate", candidate);
			model.addAttribute("errorMessage", ex.getMessage());
			return "edit-candidate";
		}
	}

	@PostMapping("/{id}/delete")
	public String deleteCandidate(@PathVariable Long id,
								  RedirectAttributes redirectAttributes) {
		try {
			String message = candidateService.deleteCandidate(id);
			redirectAttributes.addFlashAttribute("successMessage", message);
		} catch (RuntimeException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/candidates/list";
	}

	private void populateCandidateForm(Model model) {
		model.addAttribute("genders", Gender.values());
		model.addAttribute("statuses", Status.values());
		model.addAttribute("positions", Position.values());
		model.addAttribute("skills", Skill.values());
		model.addAttribute("levels", Level.values());
		model.addAttribute("recruiters", userService.findRecruitmentOwners());
		model.addAttribute("jobs", jobService.getAllJobs());
	}

	private void ensureCandidateNestedObjects(Candidate candidate) {
		if (candidate.getRecruiter() == null) {
			candidate.setRecruiter(new User());
		}
		if (candidate.getJob() == null) {
			candidate.setJob(new Job());
		}
	}

}
