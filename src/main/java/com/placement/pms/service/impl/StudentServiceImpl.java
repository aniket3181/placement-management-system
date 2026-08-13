package com.placement.pms.service.impl;

import com.placement.pms.dto.student.StudentRequestDTO;
import com.placement.pms.dto.student.StudentResponseDTO;
import com.placement.pms.entity.Skill;
import com.placement.pms.entity.Student;
import com.placement.pms.exception.DuplicateResourceException;
import com.placement.pms.exception.ResourceNotFoundException;
import com.placement.pms.repository.SkillRepository;
import com.placement.pms.repository.StudentRepository;
import com.placement.pms.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;

    @Override
    public StudentResponseDTO createStudent(StudentRequestDTO dto) {
        if (studentRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("A student with email '" + dto.getEmail() + "' already exists");
        }
        Student student = Student.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .branch(dto.getBranch())
                .cgpa(dto.getCgpa())
                .resumeSummary(dto.getResumeSummary())
                .active(true)
                .skills(resolveSkills(dto.getSkills()))
                .build();
        return toResponseDTO(studentRepository.save(student));
    }

    @Override
    public StudentResponseDTO updateStudent(Long id, StudentRequestDTO dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        if (!student.getEmail().equalsIgnoreCase(dto.getEmail()) && studentRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("A student with email '" + dto.getEmail() + "' already exists");
        }

        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setBranch(dto.getBranch());
        student.setCgpa(dto.getCgpa());
        student.setResumeSummary(dto.getResumeSummary());
        student.setSkills(resolveSkills(dto.getSkills()));

        return toResponseDTO(studentRepository.save(student));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentById(Long id) {
        return studentRepository.findById(id)
                .map(this::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponseDTO> getAllStudents(Pageable pageable, String branch, Double minCgpa, Boolean active) {
        Specification<Student> filters = Specification.where(null);
        if (branch != null && !branch.isBlank()) {
            filters = filters.and((root, query, builder) ->
                    builder.equal(builder.lower(root.get("branch")), branch.trim().toLowerCase()));
        }
        if (minCgpa != null) {
            filters = filters.and((root, query, builder) ->
                    builder.greaterThanOrEqualTo(root.get("cgpa"), minCgpa));
        }
        if (active != null) {
            filters = filters.and((root, query, builder) ->
                    builder.equal(root.get("active"), active));
        }
        Page<Student> page = studentRepository.findAll(filters, pageable);
        return page.map(this::toResponseDTO);
    }

    @Override
    public void deactivateStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        student.setActive(false);
        studentRepository.save(student);
    }

    @Override
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    private Set<Skill> resolveSkills(Set<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new HashSet<>();
        }
        return skillNames.stream()
                .map(name -> skillRepository.findByNameIgnoreCase(name.trim())
                        .orElseGet(() -> skillRepository.save(Skill.builder().name(name.trim()).build())))
                .collect(Collectors.toSet());
    }

    private StudentResponseDTO toResponseDTO(Student student) {
        return StudentResponseDTO.builder()
                .id(student.getId())
                .name(student.getName())
                .email(student.getEmail())
                .phone(student.getPhone())
                .branch(student.getBranch())
                .cgpa(student.getCgpa())
                .resumeSummary(student.getResumeSummary())
                .active(student.getActive())
                .createdAt(student.getCreatedAt())
                .skills(student.getSkills().stream().map(Skill::getName).collect(Collectors.toSet()))
                .build();
    }
}
