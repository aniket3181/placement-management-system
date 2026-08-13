package com.placement.pms.repository;

import com.placement.pms.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByEmail(String email);
    boolean existsByEmail(String email);
    Page<Student> findByBranchIgnoreCase(String branch, Pageable pageable);
    Page<Student> findByCgpaGreaterThanEqual(Double cgpa, Pageable pageable);
    Page<Student> findByActiveTrue(Pageable pageable);
    Page<Student> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
