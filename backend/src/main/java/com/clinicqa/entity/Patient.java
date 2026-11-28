package com.clinicqa.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "synthea_id", unique = true, nullable = false, length = 100)
    private String syntheaId;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "gender", length = 20)
    private String gender;

    @Column(name = "race", length = 100)
    private String race;

    @Column(name = "ethnicity", length = 100)
    private String ethnicity;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 50)
    private String state;

    @Column(name = "zip", length = 20)
    private String zip;

    @Column(name = "county", length = 100)
    private String county;

    @Column(name = "birth_place", length = 500)
    private String birthPlace;

    @Column(name = "marital_status", length = 20)
    private String maritalStatus;

    @Column(name = "drivers_license", length = 50)
    private String driversLicense;

    @Column(name = "passport_number", length = 50)
    private String passportNumber;

    @Column(name = "ssn", length = 20)
    private String ssn;

    @Column(name = "income", precision = 12, scale = 2)
    private BigDecimal income;

    @Column(name = "healthcare_expenses", precision = 12, scale = 2)
    private BigDecimal healthcareExpenses;

    @Column(name = "healthcare_coverage", precision = 12, scale = 2)
    private BigDecimal healthcareCoverage;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public String getFullName() {
        return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
    }
}
