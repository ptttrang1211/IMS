package com.springboot.fjb_02_mock.controller;

import com.springboot.fjb_02_mock.entity.Candidate;
import com.springboot.fjb_02_mock.entity.InterviewSchedule;
import com.springboot.fjb_02_mock.entity.InterviewScheduleDetails;
import com.springboot.fjb_02_mock.entity.User;
import com.springboot.fjb_02_mock.repository.InterviewScheduleRepository;
import com.springboot.fjb_02_mock.service.CandidateService;
import com.springboot.fjb_02_mock.service.InterviewScheduleDetailService;
import com.springboot.fjb_02_mock.service.InterviewScheduleService;
import com.springboot.fjb_02_mock.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
        List<InterviewSchedule> interviewSchedules = interviewScheduleService.findAll();
        List<User> users = userService.findAll();
        model.addAttribute("interviewSchedules", interviewSchedules);
        model.addAttribute("users", users);
        return "view-interviewSchedule";
    }


    @GetMapping("/search")
    public String searchInterviewSchedules(
            @RequestParam("query") String query,
            @RequestParam(value = "creator.id", required = false) Long creatorId,
            @RequestParam(value = "status", required = false) String status,
            Model model) {
        List<InterviewSchedule> interviewSchedules = interviewScheduleService.searchInterviewSchedules(query, creatorId, status);
        List<User> users = userService.findAll();
        model.addAttribute("interviewSchedules", interviewSchedules);
        model.addAttribute("users", users);
        return "view-interviewSchedule";
    }


    @GetMapping("/create-interviewSchedule")
    public String showCreateInterviewScheduleForm(Model model) {
        List<Candidate> candidates = candidateService.findAllCandidates();
        List<InterviewScheduleDetails> interviewScheduleDetails = interviewScheduleDetailService.findAllInterviewDetails();
        List<User> users = userService.findAll();
        model.addAttribute("candidates", candidates);
        model.addAttribute("interviewScheduleDetails", interviewScheduleDetails);
        model.addAttribute("users", users);
        return "create-interviewSchedule";
    }


    @PostMapping("/create-interviewSchedule")
    public String createInterviewSchedule(
            @ModelAttribute InterviewSchedule interviewSchedule,
            Model model) {
        try {
            interviewScheduleService.addInterview(interviewSchedule);
            return "redirect:/view-interviewSchedule";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "An error occurred: " + e.getMessage());
            return "create-interviewSchedule";
        }
    }

    @GetMapping("/interviewSchedule/view/{id}")
    public String viewInterviewSchedule(@PathVariable Long id, Model model) {
        // Lấy thông tin lịch phỏng vấn từ cơ sở dữ liệu
        InterviewSchedule interviewSchedule = interviewScheduleService.getInterviewScheduleById(id);
        if (interviewSchedule != null) {
            // Thêm thông tin lịch phỏng vấn vào model
            model.addAttribute("interviewSchedule", interviewSchedule);
            return "viewview-interviewSchedule"; // Trả về tên view
        } else {
            model.addAttribute("errorMessage", "Interview schedule not found.");
            return "error"; // Nếu không tìm thấy lịch phỏng vấn, chuyển đến trang lỗi
        }
    }

    @GetMapping("/edit-interviewSchedule/{id}")  // Lấy form chỉnh sửa
    public String editFormInterviewSchedule(@PathVariable Long id, Model model) {
        InterviewSchedule interviewSchedule = interviewScheduleService.getInterviewScheduleById(id);
        List<Candidate> candidates = candidateService.findAllCandidates();
        List<User> users = userService.findAll();

        model.addAttribute("interviewSchedule", interviewSchedule);
        model.addAttribute("candidates", candidates);
        model.addAttribute("users", users);

        return "edit-interviewSchedule";
    }

    @PostMapping("/edit-interviewSchedule/{id}")  // Thực hiện chỉnh sửa
    public String editInterviewSchedule(@PathVariable Long id, @ModelAttribute InterviewSchedule updateInterviewSchedule, Model model) {
        String result = interviewScheduleService.editInterviewSchedule(id, updateInterviewSchedule);
        if (result.equals("성공")) {
            return "redirect:/view-interviewSchedule";
        } else {
            model.addAttribute("errorMessage", result); // Thêm thông báo lỗi vào mô hình
            return "error";
        }
    }
}