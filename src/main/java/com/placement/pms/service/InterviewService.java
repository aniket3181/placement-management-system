package com.placement.pms.service;

import com.placement.pms.dto.interview.InterviewRequestDTO;
import com.placement.pms.dto.interview.InterviewResponseDTO;
import com.placement.pms.entity.InterviewResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InterviewService {
    InterviewResponseDTO scheduleInterview(InterviewRequestDTO dto);
    InterviewResponseDTO updateResult(Long id, InterviewResult result, String feedback);
    InterviewResponseDTO getInterviewById(Long id);
    Page<InterviewResponseDTO> getAllInterviews(Pageable pageable, Long applicationId);
}
