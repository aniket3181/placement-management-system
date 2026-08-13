package com.placement.pms.controller;

import com.placement.pms.dto.ApiResponse;
import com.placement.pms.dto.placement.PlacementRequestDTO;
import com.placement.pms.dto.placement.PlacementResponseDTO;
import com.placement.pms.service.PlacementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/placements")
@RequiredArgsConstructor
public class PlacementController {

    private final PlacementService placementService;

    @PostMapping
    public ResponseEntity<ApiResponse<PlacementResponseDTO>> createPlacement(@Valid @RequestBody PlacementRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Placement record created successfully", placementService.createPlacement(dto)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<PlacementResponseDTO>>> getAllPlacements(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(placementService.getAllPlacements(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlacementResponseDTO>> getPlacementById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(placementService.getPlacementById(id)));
    }
}
