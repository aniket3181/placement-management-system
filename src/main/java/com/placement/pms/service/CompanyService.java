package com.placement.pms.service;

import com.placement.pms.dto.company.CompanyRequestDTO;
import com.placement.pms.dto.company.CompanyResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CompanyService {
    CompanyResponseDTO createCompany(CompanyRequestDTO dto);
    CompanyResponseDTO updateCompany(Long id, CompanyRequestDTO dto);
    CompanyResponseDTO getCompanyById(Long id);
    Page<CompanyResponseDTO> getAllCompanies(Pageable pageable, String name);
    void deactivateCompany(Long id);
    void deleteCompany(Long id);
}
