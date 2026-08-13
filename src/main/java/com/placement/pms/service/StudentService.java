package com.placement.pms.service;

import com.placement.pms.dto.student.StudentRequestDTO;
import com.placement.pms.dto.student.StudentResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {
    StudentResponseDTO createStudent(StudentRequestDTO dto);
    StudentResponseDTO updateStudent(Long id, StudentRequestDTO dto);
    StudentResponseDTO getStudentById(Long id);
    Page<StudentResponseDTO> getAllStudents(Pageable pageable, String branch, Double minCgpa, Boolean active);
    void deactivateStudent(Long id);
    void deleteStudent(Long id);
}
