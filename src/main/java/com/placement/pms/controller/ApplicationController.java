package com.placement.pms.controller;

import com.placement.pms.dto.ApiResponse;
import com.placement.pms.dto.application.ApplicationRequestDTO;
import com.placement.pms.dto.application.ApplicationResponseDTO;
import com.placement.pms.dto.application.ApplicationStatusUpdateDTO;
import com.placement.pms.entity.ApplicationStatus;
import com.placement.pms.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApiResponse<ApplicationResponseDTO>> applyForJob(@Valid @RequestBody ApplicationRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Application submitted successfully", applicationService.applyForJob(dto)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ApplicationResponseDTO>>> getAllApplications(
            Pageable pageable,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) ApplicationStatus status) {
        return ResponseEntity.ok(ApiResponse.success(
                applicationService.getAllApplications(pageable, studentId, jobId, status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponseDTO>> getApplicationById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(applicationService.getApplicationById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponseDTO>> updateStatus(
            @PathVariable Long id, @Valid @RequestBody ApplicationStatusUpdateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Application status updated successfully", applicationService.updateStatus(id, dto.getStatus())));
    }
}
