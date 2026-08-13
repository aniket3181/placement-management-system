package com.placement.pms.controller;

import com.placement.pms.dto.ApiResponse;
import com.placement.pms.dto.job.JobRequestDTO;
import com.placement.pms.dto.job.JobResponseDTO;
import com.placement.pms.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<ApiResponse<JobResponseDTO>> createJob(@Valid @RequestBody JobRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Job created successfully", jobService.createJob(dto)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<JobResponseDTO>>> getAllJobs(
            Pageable pageable,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(jobService.getAllJobs(pageable, activeOnly, companyId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponseDTO>> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(jobService.getJobById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponseDTO>> updateJob(
            @PathVariable Long id, @Valid @RequestBody JobRequestDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("Job updated successfully", jobService.updateJob(id, dto)));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivateJob(@PathVariable Long id) {
        jobService.deactivateJob(id);
        return ResponseEntity.ok(ApiResponse.success("Job deactivated successfully", null));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activateJob(@PathVariable Long id) {
        jobService.activateJob(id);
        return ResponseEntity.ok(ApiResponse.success("Job activated successfully", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }
}
