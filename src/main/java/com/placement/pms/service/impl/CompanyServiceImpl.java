package com.placement.pms.service.impl;

import com.placement.pms.dto.company.CompanyRequestDTO;
import com.placement.pms.dto.company.CompanyResponseDTO;
import com.placement.pms.entity.Company;
import com.placement.pms.entity.CompanyStatus;
import com.placement.pms.exception.ResourceNotFoundException;
import com.placement.pms.repository.CompanyRepository;
import com.placement.pms.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    @Override
    public CompanyResponseDTO createCompany(CompanyRequestDTO dto) {
        Company company = Company.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .contactPerson(dto.getContactPerson())
                .contactEmail(dto.getContactEmail())
                .contactPhone(dto.getContactPhone())
                .status(CompanyStatus.ACTIVE)
                .build();
        return toResponseDTO(companyRepository.save(company));
    }

    @Override
    public CompanyResponseDTO updateCompany(Long id, CompanyRequestDTO dto) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        company.setName(dto.getName());
        company.setDescription(dto.getDescription());
        company.setContactPerson(dto.getContactPerson());
        company.setContactEmail(dto.getContactEmail());
        company.setContactPhone(dto.getContactPhone());
        return toResponseDTO(companyRepository.save(company));
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyResponseDTO getCompanyById(Long id) {
        return companyRepository.findById(id)
                .map(this::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CompanyResponseDTO> getAllCompanies(Pageable pageable, String name) {
        Page<Company> page = (name != null && !name.isBlank())
                ? companyRepository.findByNameContainingIgnoreCase(name, pageable)
                : companyRepository.findAll(pageable);
        return page.map(this::toResponseDTO);
    }

    @Override
    public void deactivateCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        company.setStatus(CompanyStatus.INACTIVE);
        companyRepository.save(company);
    }

    @Override
    public void deleteCompany(Long id) {
        if (!companyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Company not found with id: " + id);
        }
        companyRepository.deleteById(id);
    }

    private CompanyResponseDTO toResponseDTO(Company company) {
        return CompanyResponseDTO.builder()
                .id(company.getId())
                .name(company.getName())
                .description(company.getDescription())
                .contactPerson(company.getContactPerson())
                .contactEmail(company.getContactEmail())
                .contactPhone(company.getContactPhone())
                .status(company.getStatus())
                .totalJobs(company.getJobs() != null ? company.getJobs().size() : 0)
                .build();
    }
}
