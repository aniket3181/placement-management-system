package com.placement.pms.service;

import com.placement.pms.dto.placement.PlacementRequestDTO;
import com.placement.pms.dto.placement.PlacementResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PlacementService {
    PlacementResponseDTO createPlacement(PlacementRequestDTO dto);
    PlacementResponseDTO getPlacementById(Long id);
    Page<PlacementResponseDTO> getAllPlacements(Pageable pageable);
}
