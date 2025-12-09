package com.example.miniproject.controller;

import com.example.miniproject.dto.ApiResponse;
import com.example.miniproject.dto.PolicyDTO;
import com.example.miniproject.entity.Policy;
import com.example.miniproject.service.PolicyService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService policyService;
    private final ModelMapper modelMapper;

    @Autowired
    public PolicyController(PolicyService policyService, ModelMapper modelMapper) {
        this.policyService = policyService;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PolicyDTO>>> getAllPolicies() {
        List<Policy> policies = policyService.getAllPolicies();
        List<PolicyDTO> policyDTOs = policies.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(policyDTOs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PolicyDTO>> getPolicyById(@PathVariable Long id) {
        Policy policy = policyService.getPolicyById(id);
        return ResponseEntity.ok(ApiResponse.success(convertToDto(policy)));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<PolicyDTO>>> getPoliciesByCustomerId(@PathVariable Long customerId) {
        List<Policy> policies = policyService.getPoliciesByCustomerId(customerId);
        List<PolicyDTO> policyDTOs = policies.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(policyDTOs));
    }

    @GetMapping("/number/{policyNumber}")
    public ResponseEntity<ApiResponse<PolicyDTO>> getPolicyByNumber(@PathVariable String policyNumber) {
        Policy policy = policyService.getPolicyByNumber(policyNumber);
        return ResponseEntity.ok(ApiResponse.success(convertToDto(policy)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PolicyDTO>> createPolicy(@Valid @RequestBody PolicyDTO policyDTO) {
        Policy policy = convertToEntity(policyDTO);
        Policy createdPolicy = policyService.createPolicy(policy, policyDTO.getCustomerId());
        return new ResponseEntity<>(
                ApiResponse.success("Policy created successfully", convertToDto(createdPolicy)),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PolicyDTO>> updatePolicy(
            @PathVariable Long id, 
            @Valid @RequestBody PolicyDTO policyDTO) {
        Policy policy = convertToEntity(policyDTO);
        Policy updatedPolicy = policyService.updatePolicy(id, policy);
        return ResponseEntity.ok(
                ApiResponse.success("Policy updated successfully", convertToDto(updatedPolicy))
        );
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<PolicyDTO>> cancelPolicy(@PathVariable Long id) {
        policyService.cancelPolicy(id);
        Policy policy = policyService.getPolicyById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Policy cancelled successfully", convertToDto(policy))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePolicy(@PathVariable Long id) {
        policyService.deletePolicy(id);
        return ResponseEntity.ok(ApiResponse.success("Policy deleted successfully", null));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<PolicyDTO>>> getPoliciesByStatus(@PathVariable String status) {
        List<Policy> policies = policyService.getPoliciesByStatus(status);
        List<PolicyDTO> policyDTOs = policies.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(policyDTOs));
    }

    // Helper methods for DTO conversion
    private PolicyDTO convertToDto(Policy policy) {
        PolicyDTO dto = modelMapper.map(policy, PolicyDTO.class);
        if (policy.getCustomer() != null) {
            dto.setCustomerId(policy.getCustomer().getId());
        }
        return dto;
    }

    private Policy convertToEntity(PolicyDTO policyDTO) {
        return modelMapper.map(policyDTO, Policy.class);
    }
}
