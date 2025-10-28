package com.springboot.fjb_02_mock.service.impl;

import com.springboot.fjb_02_mock.entity.InterviewSchedule;
import com.springboot.fjb_02_mock.repository.InterviewScheduleRepository;
import com.springboot.fjb_02_mock.service.InterviewScheduleService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InterviewScheduleServiceImpl implements InterviewScheduleService {
    @Autowired
    InterviewScheduleRepository interviewScheduleRepository;

    @Override
    public List<InterviewSchedule> findAll() {
        return interviewScheduleRepository.findAll(); // Hoặc phương thức thích hợp để lấy dữ liệu
    }

    @Override
    public String addInterview(InterviewSchedule interviewSchedule) {
        interviewScheduleRepository.save(interviewSchedule);
        return "đăng kí thành công";
    }

    @Override
    public InterviewSchedule getInterviewScheduleById(Long id) {
        return interviewScheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy lịch phỏng vấn với ID: " + id));
    }

    @Override
    public String editInterviewSchedule(Long id, InterviewSchedule interviewScheduleUpdate) {
        Optional<InterviewSchedule> existingOp = interviewScheduleRepository.findById(id);
        if (existingOp.isPresent()) {
            InterviewSchedule exInterviewSchedule = existingOp.get();
            // Cập nhật các thuộc tính từ interviewScheduleUpdate
            exInterviewSchedule.setTitle(interviewScheduleUpdate.getTitle());
            exInterviewSchedule.setCandidate(interviewScheduleUpdate.getCandidate());
            exInterviewSchedule.setInterviewDay(interviewScheduleUpdate.getInterviewDay());
            exInterviewSchedule.setStartTime(interviewScheduleUpdate.getStartTime());
            exInterviewSchedule.setEndTime(interviewScheduleUpdate.getEndTime());
            exInterviewSchedule.setNote(interviewScheduleUpdate.getNote());
            exInterviewSchedule.setStatus(interviewScheduleUpdate.getStatus()); // Đảm bảo cập nhật status từ form
            exInterviewSchedule.setMeetingId(interviewScheduleUpdate.getMeetingId()); // Đảm bảo cập nhật meetingId từ form
            exInterviewSchedule.setCreator(interviewScheduleUpdate.getCreator()); // Đảm bảo cập nhật creator từ form
            exInterviewSchedule.setLocation(interviewScheduleUpdate.getLocation()); // Đảm bảo cập nhật location từ form
            interviewScheduleRepository.save(exInterviewSchedule); // Lưu thay đổi
            return "성공"; // Hoặc thông điệp khác
        } else {
            return "Không tìm thấy lịch phỏng vấn với ID: " + id; // Thông báo khi không tìm thấy
        }
    }


    @Override
    public List<InterviewSchedule> searchInterviewSchedules(String searchQuery, Long interviewerId, String status) {
        return interviewScheduleRepository.searchInterviewSchedules(searchQuery, interviewerId, status);
    }



}
