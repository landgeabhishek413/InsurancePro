package com.example.miniproject.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ClaimDTO {
    private Long id;
    
    @NotBlank(message = "Claim number is required")
    @Size(min = 5, max = 20, message = "Claim number must be between 5 and 20 characters")
    private String claimNumber;
    
    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    private String description;
    
    @NotNull(message = "Claim date is required")
    private LocalDate claimDate;
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(PENDING|APPROVED|REJECTED|PAID)$", 
            message = "Invalid status. Must be PENDING, APPROVED, REJECTED, or PAID")
    private String status;
    
    @NotNull(message = "Claim amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Claim amount must be greater than 0")
    private BigDecimal claimAmount;
    
    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;
    
    @NotNull(message = "Policy ID is required")
    private Long policyId;
}
