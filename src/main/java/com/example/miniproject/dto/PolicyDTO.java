package com.example.miniproject.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PolicyDTO {
    private Long id;
    
    @NotBlank(message = "Policy number is required")
    @Size(min = 5, max = 20, message = "Policy number must be between 5 and 20 characters")
    private String policyNumber;
    
    @NotBlank(message = "Policy type is required")
    @Pattern(regexp = "^(AUTO|HOME|LIFE|HEALTH|TRAVEL)$", 
            message = "Invalid policy type. Must be AUTO, HOME, LIFE, HEALTH, or TRAVEL")
    private String policyType;
    
    @NotNull(message = "Coverage amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Coverage amount must be greater than 0")
    private BigDecimal coverageAmount;
    
    @NotNull(message = "Premium amount is required")
    @DecimalMin(value = "0.0", message = "Premium amount cannot be negative")
    private BigDecimal premium;
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    private LocalDate endDate;
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(ACTIVE|EXPIRED|CANCELLED|PENDING)$", 
            message = "Invalid status. Must be ACTIVE, EXPIRED, CANCELLED, or PENDING")
    private String status;
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
}
