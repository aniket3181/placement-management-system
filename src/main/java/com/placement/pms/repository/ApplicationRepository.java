package com.placement.pms.repository;

import com.placement.pms.entity.Application;
import com.placement.pms.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Page<Application> findByStudentId(Long studentId, Pageable pageable);
    Page<Application> findByJobId(Long jobId, Pageable pageable);
    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);
    Optional<Application> findByStudentIdAndJobId(Long studentId, Long jobId);
    long countByStatus(ApplicationStatus status);
}
