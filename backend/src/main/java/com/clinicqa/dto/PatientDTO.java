package com.clinicqa.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientDTO {
    private Long id;
    private String syntheaId;
    private String firstName;
    private String lastName;
    private String fullName;
    private LocalDate birthDate;
    private String gender;
    private String race;
    private String ethnicity;
    private String address;
    private String city;
    private String state;
    private String zip;
    private String maritalStatus;
    private BigDecimal income;
    private BigDecimal healthcareExpenses;
    private BigDecimal healthcareCoverage;
}
