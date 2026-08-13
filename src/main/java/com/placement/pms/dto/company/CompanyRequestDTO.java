package com.placement.pms.dto.company;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CompanyRequestDTO {

    @NotBlank(message = "Company name is required")
    private String name;

    private String description;

    private String contactPerson;

    @Email(message = "Contact email should be valid")
    private String contactEmail;

    private String contactPhone;
}
