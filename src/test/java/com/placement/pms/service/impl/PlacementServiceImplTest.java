package com.placement.pms.service.impl;

import com.placement.pms.dto.placement.PlacementRequestDTO;
import com.placement.pms.entity.Application;
import com.placement.pms.entity.ApplicationStatus;
import com.placement.pms.entity.Company;
import com.placement.pms.entity.Job;
import com.placement.pms.entity.Placement;
import com.placement.pms.entity.Student;
import com.placement.pms.exception.DuplicateResourceException;
import com.placement.pms.exception.InvalidRequestException;
import com.placement.pms.repository.ApplicationRepository;
import com.placement.pms.repository.PlacementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlacementServiceImplTest {

    private PlacementRepository placementRepository;
    private ApplicationRepository applicationRepository;
    private PlacementServiceImpl service;
    private PlacementRequestDTO request;
    private Application application;

    @BeforeEach
    void setUp() {
        placementRepository = mock(PlacementRepository.class);
        applicationRepository = mock(ApplicationRepository.class);
        service = new PlacementServiceImpl(placementRepository, applicationRepository);

        request = new PlacementRequestDTO();
        request.setApplicationId(5L);
        Student student = Student.builder().id(1L).name("Asha").build();
        Company company = Company.builder().id(2L).name("Acme").build();
        Job job = Job.builder().id(3L).title("Engineer").company(company).packageOffered(8.5).build();
        application = Application.builder().id(5L).student(student).job(job).status(ApplicationStatus.SELECTED).build();
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(application));
    }

    @Test
    void createsPlacementFromSelectedApplication() {
        when(placementRepository.findByStudentId(1L)).thenReturn(Optional.empty());
        when(placementRepository.save(any(Placement.class))).thenAnswer(invocation -> {
            Placement saved = invocation.getArgument(0);
            saved.setId(9L);
            return saved;
        });

        assertEquals(8.5, service.createPlacement(request).getPackageOffered());
    }

    @Test
    void rejectsApplicationThatIsNotSelected() {
        application.setStatus(ApplicationStatus.SHORTLISTED);

        assertThrows(InvalidRequestException.class, () -> service.createPlacement(request));
        verify(placementRepository, never()).save(any());
    }

    @Test
    void rejectsSecondPlacementForStudent() {
        when(placementRepository.findByStudentId(1L)).thenReturn(Optional.of(Placement.builder().build()));

        assertThrows(DuplicateResourceException.class, () -> service.createPlacement(request));
        verify(placementRepository, never()).save(any());
    }
}
