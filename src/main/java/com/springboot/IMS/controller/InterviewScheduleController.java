package com.springboot.IMS.controller;

import com.springboot.IMS.entity.Candidate;
import com.springboot.IMS.entity.InterviewSchedule;
import com.springboot.IMS.entity.InterviewScheduleDetails;
import com.springboot.IMS.entity.User;
import com.springboot.IMS.service.CandidateService;
import com.springboot.IMS.service.InterviewScheduleDetailService;
import com.springboot.IMS.service.InterviewScheduleService;
import com.springboot.IMS.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class InterviewScheduleController {
    @Autowired
    private InterviewScheduleService interviewScheduleService;

    @Autowired
    private CandidateService candidateService;

    @Autowired
    private InterviewScheduleDetailService interviewScheduleDetailService;

    @Autowired
    private UserService userService;

    @GetMapping("/view-interviewSchedule")
    public String getAllInterviewSchedules(Model model) {
        populateInterviewScheduleList(model, interviewScheduleService.findAll(), "", null, "");
        return "view-interviewSchedule";
    }

    @GetMapping("/interviewSchedule/calendar")
    public String calendarInterviewSchedules(Model model) {
        model.addAttribute("interviewSchedules", interviewScheduleService.findAll());
        return "calendar-interviewSchedule";
    }

    @GetMapping("/search")
    public String searchInterviewSchedules(
            @RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "creator.id", required = false) Long creatorId,
            @RequestParam(value = "status", required = false) String status,
            Model model) {
        try {
            List<InterviewSchedule> interviewSchedules = interviewScheduleService.searchInterviewSchedules(query, creatorId, status);
            populateInterviewScheduleList(model, interviewSchedules, query, creatorId, status);
        } catch (RuntimeException ex) {
            populateInterviewScheduleList(model, interviewScheduleService.findAll(), query, creatorId, status);
            model.addAttribute("errorMessage", ex.getMessage());
        }
        return "view-interviewSchedule";
    }

    @GetMapping("/create-interviewSchedule")
    public String showCreateInterviewScheduleForm(Model model) {
        populateInterviewScheduleForm(model, new InterviewSchedule(), Collections.emptyList());
        return "create-interviewSchedule";
    }

    @PostMapping("/create-interviewSchedule")
    public String createInterviewSchedule(
            @ModelAttribute("interviewSchedule") InterviewSchedule interviewSchedule,
            @RequestParam(value = "assignees", required = false) List<Long> assigneeIds,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            validateAssignees(assigneeIds);
            InterviewSchedule savedInterviewSchedule = interviewScheduleService.addInterview(interviewSchedule);
            interviewScheduleDetailService.syncAssignees(savedInterviewSchedule, assigneeIds);
            redirectAttributes.addFlashAttribute("message", "Tạo lịch phỏng vấn thành công.");
            return "redirect:/view-interviewSchedule";
        } catch (RuntimeException ex) {
            populateInterviewScheduleForm(model, interviewSchedule, assigneeIds);
            model.addAttribute("errorMessage", ex.getMessage());
            return "create-interviewSchedule";
        }
    }

    @GetMapping("/interviewSchedule/view/{id}")
    public String viewInterviewSchedule(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            InterviewSchedule interviewSchedule = interviewScheduleService.getInterviewScheduleById(id);
            List<InterviewScheduleDetails> assignees = interviewScheduleDetailService.findByInterviewScheduleId(id);
            model.addAttribute("interviewSchedule", interviewSchedule);
            model.addAttribute("assignees", assignees);
            return "viewview-interviewSchedule";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/view-interviewSchedule";
        }
    }

    @GetMapping("/edit-interviewSchedule/{id}")
    public String editFormInterviewSchedule(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            InterviewSchedule interviewSchedule = interviewScheduleService.getInterviewScheduleById(id);
            List<Long> selectedAssigneeIds = interviewScheduleDetailService.findByInterviewScheduleId(id)
                    .stream()
                    .map(detail -> detail.getUser().getId())
                    .collect(Collectors.toList());

            populateInterviewScheduleForm(model, interviewSchedule, selectedAssigneeIds);
            return "edit-interviewSchedule";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/view-interviewSchedule";
        }
    }

    @PostMapping("/edit-interviewSchedule/{id}")
    public String editInterviewSchedule(@PathVariable Long id,
                                        @ModelAttribute("interviewSchedule") InterviewSchedule updateInterviewSchedule,
                                        @RequestParam(value = "assignees", required = false) List<Long> assigneeIds,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        try {
            validateAssignees(assigneeIds);
            InterviewSchedule savedInterviewSchedule = interviewScheduleService.editInterviewSchedule(id, updateInterviewSchedule);
            interviewScheduleDetailService.syncAssignees(savedInterviewSchedule, assigneeIds);
            redirectAttributes.addFlashAttribute("message", "Cập nhật lịch phỏng vấn thành công.");
            return "redirect:/view-interviewSchedule";
        } catch (RuntimeException ex) {
            updateInterviewSchedule.setId(id);
            populateInterviewScheduleForm(model, updateInterviewSchedule, assigneeIds);
            model.addAttribute("errorMessage", ex.getMessage());
            return "edit-interviewSchedule";
        }
    }

    @PostMapping("/interviewSchedule/{id}/submit-result")
    public String submitResult(@PathVariable Long id,
                               @RequestParam String result,
                               @RequestParam(required = false) String note,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            interviewScheduleService.submitResult(id, result, note, authentication.getName());
            redirectAttributes.addFlashAttribute("message", "Submit interview result thành công.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/interviewSchedule/view/" + id;
    }

    private void populateInterviewScheduleList(Model model,
                                               List<InterviewSchedule> interviewSchedules,
                                               String query,
                                               Long creatorId,
                                               String status) {
        model.addAttribute("interviewSchedules", interviewSchedules);
        model.addAttribute("users", userService.findRecruitmentOwners());
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("selectedCreatorId", creatorId);
        model.addAttribute("selectedStatus", status == null ? "" : status);
    }

    private void populateInterviewScheduleForm(Model model,
                                               InterviewSchedule interviewSchedule,
                                               List<Long> selectedAssigneeIds) {
        List<Candidate> candidates = candidateService.findAllCandidates();
        List<User> recruitmentOwners = userService.findRecruitmentOwners();
        List<User> interviewers = userService.findInterviewers();

        if (interviewSchedule.getCandidate() == null) {
            interviewSchedule.setCandidate(new Candidate());
        }
        if (interviewSchedule.getCreator() == null) {
            interviewSchedule.setCreator(new User());
        }

        model.addAttribute("interviewSchedule", interviewSchedule);
        model.addAttribute("candidates", candidates);
        model.addAttribute("recruitmentOwners", recruitmentOwners);
        model.addAttribute("interviewers", interviewers);
        model.addAttribute("selectedAssigneeIds", selectedAssigneeIds == null ? Collections.emptyList() : selectedAssigneeIds);
    }

    private void validateAssignees(List<Long> assigneeIds) {
        if (assigneeIds == null || assigneeIds.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất 1 assignee.");
        }

        if (assigneeIds.size() > 4) {
            throw new IllegalArgumentException("Chỉ được chọn tối đa 4 assignee.");
        }
    }
}
