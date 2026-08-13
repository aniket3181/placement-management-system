package com.placement.pms.service.impl;

import com.placement.pms.dto.placement.PlacementRequestDTO;
import com.placement.pms.dto.placement.PlacementResponseDTO;
import com.placement.pms.entity.Application;
import com.placement.pms.entity.ApplicationStatus;
import com.placement.pms.entity.Job;
import com.placement.pms.entity.Placement;
import com.placement.pms.entity.PlacementStatus;
import com.placement.pms.entity.Student;
import com.placement.pms.exception.DuplicateResourceException;
import com.placement.pms.exception.InvalidRequestException;
import com.placement.pms.exception.ResourceNotFoundException;
import com.placement.pms.repository.ApplicationRepository;
import com.placement.pms.repository.PlacementRepository;
import com.placement.pms.service.PlacementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PlacementServiceImpl implements PlacementService {

    private final PlacementRepository placementRepository;
    private final ApplicationRepository applicationRepository;

    @Override
    public PlacementResponseDTO createPlacement(PlacementRequestDTO dto) {
        Application application = applicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + dto.getApplicationId()));

        if (application.getStatus() != ApplicationStatus.SELECTED) {
            throw new InvalidRequestException("A placement record can only be created for a SELECTED application");
        }

        Student student = application.getStudent();
        if (placementRepository.findByStudentId(student.getId()).isPresent()) {
            throw new DuplicateResourceException("A placement record already exists for this student");
        }

        Job job = application.getJob();
        Placement placement = Placement.builder()
                .student(student)
                .company(job.getCompany())
                .job(job)
                .packageOffered(dto.getPackageOffered() != null ? dto.getPackageOffered() : job.getPackageOffered())
                .joiningDate(dto.getJoiningDate())
                .status(PlacementStatus.OFFERED)
                .build();

        return toResponseDTO(placementRepository.save(placement));
    }

    @Override
    @Transactional(readOnly = true)
    public PlacementResponseDTO getPlacementById(Long id) {
        return placementRepository.findById(id)
                .map(this::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Placement not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PlacementResponseDTO> getAllPlacements(Pageable pageable) {
        return placementRepository.findAll(pageable).map(this::toResponseDTO);
    }

    private PlacementResponseDTO toResponseDTO(Placement placement) {
        return PlacementResponseDTO.builder()
                .id(placement.getId())
                .studentId(placement.getStudent().getId())
                .studentName(placement.getStudent().getName())
                .companyId(placement.getCompany().getId())
                .companyName(placement.getCompany().getName())
                .jobId(placement.getJob().getId())
                .jobTitle(placement.getJob().getTitle())
                .packageOffered(placement.getPackageOffered())
                .joiningDate(placement.getJoiningDate())
                .status(placement.getStatus())
                .build();
    }
}
