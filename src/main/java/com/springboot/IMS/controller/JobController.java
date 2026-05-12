package com.springboot.IMS.controller;

import com.springboot.IMS.constraint.Benenfits;
import com.springboot.IMS.constraint.JobStatus;
import com.springboot.IMS.constraint.LevelExp;
import com.springboot.IMS.constraint.Skill;
import com.springboot.IMS.entity.Job;
import com.springboot.IMS.service.ExcelService;
import com.springboot.IMS.service.JobService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Controller
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private ExcelService excelService;

    @GetMapping("/job")
    public String showJobList(@RequestParam(value = "jobTitle", required = false) String jobTitle,
                              @RequestParam(value = "jobStatus", required = false) String jobStatus,
                              Model model) {
        List<Job> jobs = jobService.getAllJobs();

        if (jobTitle != null && !jobTitle.isBlank()) {
            String normalizedTitle = jobTitle.trim().toLowerCase(Locale.ROOT);
            jobs = jobs.stream()
                    .filter(job -> job.getJobTitle() != null
                            && job.getJobTitle().toLowerCase(Locale.ROOT).contains(normalizedTitle))
                    .collect(Collectors.toList());
        }

        if (jobStatus != null && !jobStatus.isBlank()) {
            try {
                JobStatus status = JobStatus.valueOf(jobStatus.trim().toUpperCase(Locale.ROOT));
                jobs = jobs.stream()
                        .filter(job -> job.getJobStatus() == status)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException ex) {
                jobs = List.of();
                model.addAttribute("errorMessage", "Invalid job status filter.");
            }
        }

        model.addAttribute("jobs", jobs);
        model.addAttribute("jobStatuses", JobStatus.values());
        model.addAttribute("jobTitle", jobTitle == null ? "" : jobTitle);
        model.addAttribute("selectedJobStatus", jobStatus == null ? "" : jobStatus);
        return "job";
    }

    @GetMapping("/job/create")
    public String showCreateJobForm(Model model) {
        model.addAttribute("job", new Job());
        populateJobFormOptions(model);
        return "create-job";
    }

    @PostMapping("/job/save")
    public String addJob(@Valid @ModelAttribute("job") Job job,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populateJobFormOptions(model);
            return "create-job";
        }

        jobService.save(job);
        redirectAttributes.addFlashAttribute("message", "Job added successfully.");
        return "redirect:/job";
    }

    @GetMapping("/job/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        Job job = jobService.getJobById(id);
        if (job == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Job not found.");
            return "redirect:/job";
        }

        model.addAttribute("job", job);
        populateJobFormOptions(model);
        return "edit-job";
    }

    @PostMapping("/job/update")
    public String updateJob(@Valid @ModelAttribute("job") Job job,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            populateJobFormOptions(model);
            return "edit-job";
        }

        jobService.updateJob(job);
        redirectAttributes.addFlashAttribute("message", "Job updated successfully.");
        return "redirect:/job";
    }

    @GetMapping("/job/delete/{id}")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        jobService.deleteJob(id);
        redirectAttributes.addFlashAttribute("message", "Job deleted successfully.");
        return "redirect:/job";
    }

    @GetMapping("/job/view/{id}")
    public String showViewForm(@PathVariable("id") Long id,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        Job job = jobService.getJobById(id);
        if (job == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Job not found.");
            return "redirect:/job";
        }
        model.addAttribute("job", job);
        return "view-job";
    }

    @PostMapping("/job/filter")
    public String filterJobs(@RequestParam(required = false) String jobTitle,
                             @RequestParam(required = false) String jobStatus,
                             RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("jobTitle", jobTitle);
        redirectAttributes.addAttribute("jobStatus", jobStatus);
        return "redirect:/job";
    }

    @PostMapping("/job/import")
    public String importJobs(@RequestParam("file") MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        try {
            int importedCount = jobService.importJobs(excelService.readJobs(file));
            redirectAttributes.addFlashAttribute("message", "Imported " + importedCount + " jobs successfully.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/job";
    }

    @GetMapping("/job/filter")
    public String filterJobsByStatus(@RequestParam(required = false) String jobTitle,
                                     @RequestParam(required = false) String jobStatus,
                                     RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("jobTitle", jobTitle);
        redirectAttributes.addAttribute("jobStatus", jobStatus);
        return "redirect:/job";
    }

    private void populateJobFormOptions(Model model) {
        model.addAttribute("skills", Skill.values());
        model.addAttribute("levels", LevelExp.values());
        model.addAttribute("benefits", Benenfits.values());
        model.addAttribute("jobStatuses", JobStatus.values());
    }
}
