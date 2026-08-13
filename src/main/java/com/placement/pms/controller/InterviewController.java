package com.placement.pms.controller;

import com.placement.pms.dto.ApiResponse;
import com.placement.pms.dto.interview.InterviewRequestDTO;
import com.placement.pms.dto.interview.InterviewResponseDTO;
import com.placement.pms.dto.interview.InterviewResultUpdateDTO;
import com.placement.pms.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping
    public ResponseEntity<ApiResponse<InterviewResponseDTO>> scheduleInterview(@Valid @RequestBody InterviewRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Interview scheduled successfully", interviewService.scheduleInterview(dto)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<InterviewResponseDTO>>> getAllInterviews(
            Pageable pageable,
            @RequestParam(required = false) Long applicationId) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getAllInterviews(pageable, applicationId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InterviewResponseDTO>> getInterviewById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(interviewService.getInterviewById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InterviewResponseDTO>> updateResult(
            @PathVariable Long id, @Valid @RequestBody InterviewResultUpdateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Interview result updated successfully",
                interviewService.updateResult(id, dto.getResult(), dto.getFeedback())));
    }
}
