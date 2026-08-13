package com.placement.pms.service.impl;

import com.placement.pms.dto.interview.InterviewRequestDTO;
import com.placement.pms.dto.interview.InterviewResponseDTO;
import com.placement.pms.entity.Application;
import com.placement.pms.entity.Interview;
import com.placement.pms.entity.InterviewResult;
import com.placement.pms.exception.ResourceNotFoundException;
import com.placement.pms.repository.ApplicationRepository;
import com.placement.pms.repository.InterviewRepository;
import com.placement.pms.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;

    @Override
    public InterviewResponseDTO scheduleInterview(InterviewRequestDTO dto) {
        Application application = applicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + dto.getApplicationId()));

        Interview interview = Interview.builder()
                .application(application)
                .roundNumber(dto.getRoundNumber())
                .scheduledDate(dto.getScheduledDate())
                .result(InterviewResult.PENDING)
                .build();

        return toResponseDTO(interviewRepository.save(interview));
    }

    @Override
    public InterviewResponseDTO updateResult(Long id, InterviewResult result, String feedback) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + id));
        interview.setResult(result);
        if (feedback != null) {
            interview.setFeedback(feedback);
        }
        return toResponseDTO(interviewRepository.save(interview));
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewResponseDTO getInterviewById(Long id) {
        return interviewRepository.findById(id)
                .map(this::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InterviewResponseDTO> getAllInterviews(Pageable pageable, Long applicationId) {
        Page<Interview> page = (applicationId != null)
                ? interviewRepository.findByApplicationId(applicationId, pageable)
                : interviewRepository.findAll(pageable);
        return page.map(this::toResponseDTO);
    }

    private InterviewResponseDTO toResponseDTO(Interview interview) {
        return InterviewResponseDTO.builder()
                .id(interview.getId())
                .applicationId(interview.getApplication().getId())
                .studentName(interview.getApplication().getStudent().getName())
                .jobTitle(interview.getApplication().getJob().getTitle())
                .roundNumber(interview.getRoundNumber())
                .scheduledDate(interview.getScheduledDate())
                .result(interview.getResult())
                .feedback(interview.getFeedback())
                .build();
    }
}
