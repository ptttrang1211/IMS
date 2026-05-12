package com.springboot.IMS.controller;

import com.springboot.IMS.constraint.ContractType;
import com.springboot.IMS.constraint.Department;
import com.springboot.IMS.constraint.LevelExp;
import com.springboot.IMS.constraint.Position;
import com.springboot.IMS.constraint.Role;
import com.springboot.IMS.dto.OfferCandidateDetailsResponse;
import com.springboot.IMS.entity.Candidate;
import com.springboot.IMS.entity.Offer;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.service.CandidateService;
//import com.springboot.IMS.service.ExcelService;
import com.springboot.IMS.service.ExcelService;
import com.springboot.IMS.service.OfferService;
import com.springboot.IMS.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/offers")
public class OfferController {

    @Autowired
    private OfferService offerService;

    @Autowired
    private CandidateService candidateService;

    @Autowired
    private UserService userService;

    @Autowired
    private ExcelService excelService;

    @GetMapping
    public String showOfferList(Model model, Authentication authentication) {
        model.addAttribute("offers", offerService.findVisibleOffers(authentication));
        model.addAttribute("canCreateOffer", canCreateOffer(authentication));
        return "offer-list";
    }

    @GetMapping("/create")
    public String showCreateOfferForm(Model model,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        if (!canCreateOffer(authentication)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Chỉ Recruiter được tạo offer.");
            return "redirect:/offers";
        }
        populateOfferForm(model, createEmptyOffer());
        return "create-offer";
    }

    @PostMapping
    public String createOffer(@ModelAttribute("offer") Offer offer,
                              Model model,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            if (!canCreateOffer(authentication)) {
                throw new IllegalArgumentException("Chỉ Recruiter được tạo offer.");
            }
            offerService.saveOffer(offer);
            redirectAttributes.addFlashAttribute("message", "Tạo offer thành công.");
            return "redirect:/offers";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateOfferForm(model, offer);
            return "create-offer";
        }
    }

    @GetMapping("/view/{id}")
    public String viewOffer(@PathVariable Long id,
                            Model model,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            Offer offer = offerService.getOfferById(id);
            if (!canViewOffer(offer, authentication)) {
                redirectAttributes.addFlashAttribute("errorMessage", "Bạn không có quyền xem offer này.");
                return "redirect:/offers";
            }
            model.addAttribute("offer", offer);
            model.addAttribute("canApproveOffer", canApproveOffer(offer, authentication));
            return "view-offer";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/offers";
        }
    }

    @PostMapping("/{id}/approve")
    public String approveOffer(@PathVariable Long id,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            offerService.approveOffer(id, authentication.getName());
            redirectAttributes.addFlashAttribute("message", "Offer approved successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/offers/view/" + id;
    }

    @PostMapping("/{id}/reject")
    public String rejectOffer(@PathVariable Long id,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            offerService.rejectOffer(id, authentication.getName());
            redirectAttributes.addFlashAttribute("message", "Offer rejected successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/offers/view/" + id;
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportOffers(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate,
            Authentication authentication) {
        List<Offer> offers = offerService.findOffersForExport(fromDate, toDate, authentication);
        byte[] fileContent = excelService.writeOffers(offers);
        String fileName = "Offerlist-TX-" + LocalDate.now().getYear() + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(fileContent);
    }

    @GetMapping("/candidate-details/{candidateId}")
    @ResponseBody
    public ResponseEntity<OfferCandidateDetailsResponse> getCandidateDetails(@PathVariable Long candidateId) {
        Candidate candidate = candidateService.getCandidateById(candidateId);

        OfferCandidateDetailsResponse response = new OfferCandidateDetailsResponse();
        if (candidate.getInterviewSchedule() == null) {
            response.setInterviewStatus("NO_SCHEDULE");
            response.setInterviewNotes("");
            response.setInterviewers(List.of());
            return ResponseEntity.ok(response);
        }

        response.setInterviewStatus(candidate.getInterviewSchedule().getStatus().name());
        response.setInterviewNotes(candidate.getInterviewSchedule().getNote() != null
                ? candidate.getInterviewSchedule().getNote()
                : "");
        response.setInterviewers(candidate.getInterviewSchedule().getInterviewScheduleDetails() == null
                ? List.of()
                : candidate.getInterviewSchedule().getInterviewScheduleDetails().stream()
                        .map(detail -> detail.getUser() != null ? detail.getUser().getName() : detail.getNameInterviewer())
                        .filter(name -> name != null && !name.isBlank())
                        .collect(Collectors.toList()));

        return ResponseEntity.ok(response);
    }

    private void populateOfferForm(Model model, Offer offer) {
        if (offer.getCandidate() == null) {
            offer.setCandidate(new Candidate());
        }
        if (offer.getApprover() == null) {
            offer.setApprover(new User());
        }

        model.addAttribute("offer", offer);
        model.addAttribute("candidates", candidateService.getCandidatesWithPassedInterview());
        model.addAttribute("positions", Position.values());
        model.addAttribute("contractTypes", ContractType.values());
        model.addAttribute("levels", LevelExp.values());
        model.addAttribute("departments", Department.values());
        model.addAttribute("approvers", userService.findOfferApprovers());
    }

    private Offer createEmptyOffer() {
        Offer offer = new Offer();
        offer.setCandidate(new Candidate());
        offer.setApprover(new User());
        return offer;
    }

    private boolean canCreateOffer(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        return currentUser != null && currentUser.getRole() == Role.RECRUITER;
    }

    private boolean canViewOffer(Offer offer, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        if (currentUser == null) {
            return false;
        }
        return currentUser.getRole() != Role.MANAGER
                || (offer.getApprover() != null && currentUser.getId().equals(offer.getApprover().getId()));
    }

    private boolean canApproveOffer(Offer offer, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        if (currentUser == null || offer.getStatus() != com.springboot.IMS.constraint.Status.WAITING_APPROVAL) {
            return false;
        }
        return currentUser.getRole() == Role.ADMIN
                || (currentUser.getRole() == Role.MANAGER
                && offer.getApprover() != null
                && currentUser.getId().equals(offer.getApprover().getId()));
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        return userService.findByEmail(authentication.getName());
    }
}
