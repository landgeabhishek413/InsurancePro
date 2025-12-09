package com.example.miniproject.controller;

import com.example.miniproject.dto.ApiResponse;
import com.example.miniproject.dto.ClaimDTO;
import com.example.miniproject.entity.Claim;
import com.example.miniproject.service.ClaimService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;
    private final ModelMapper modelMapper;

    @Autowired
    public ClaimController(ClaimService claimService, ModelMapper modelMapper) {
        this.claimService = claimService;
        this.modelMapper = modelMapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ClaimDTO>>> getAllClaims() {
        List<Claim> claims = claimService.getAllClaims();
        List<ClaimDTO> claimDTOs = claims.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(claimDTOs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClaimDTO>> getClaimById(@PathVariable Long id) {
        Claim claim = claimService.getClaimById(id);
        return ResponseEntity.ok(ApiResponse.success(convertToDto(claim)));
    }

    @GetMapping("/policy/{policyId}")
    public ResponseEntity<ApiResponse<List<ClaimDTO>>> getClaimsByPolicyId(@PathVariable Long policyId) {
        List<Claim> claims = claimService.getClaimsByPolicyId(policyId);
        List<ClaimDTO> claimDTOs = claims.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(claimDTOs));
    }

    @GetMapping("/number/{claimNumber}")
    public ResponseEntity<ApiResponse<ClaimDTO>> getClaimByNumber(@PathVariable String claimNumber) {
        Claim claim = claimService.getClaimByNumber(claimNumber);
        return ResponseEntity.ok(ApiResponse.success(convertToDto(claim)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ClaimDTO>> createClaim(@Valid @RequestBody ClaimDTO claimDTO) {
        Claim claim = convertToEntity(claimDTO);
        Claim createdClaim = claimService.createClaim(claim, claimDTO.getPolicyId());
        return new ResponseEntity<>(
                ApiResponse.success("Claim created successfully", convertToDto(createdClaim)),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ClaimDTO>> updateClaim(
            @PathVariable Long id,
            @Valid @RequestBody ClaimDTO claimDTO) {
        Claim claim = convertToEntity(claimDTO);
        Claim updatedClaim = claimService.updateClaim(id, claim);
        return ResponseEntity.ok(
                ApiResponse.success("Claim updated successfully", convertToDto(updatedClaim))
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ClaimDTO>> updateClaimStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String notes) {
        Claim updatedClaim = claimService.updateClaimStatus(id, status, notes);
        return ResponseEntity.ok(
                ApiResponse.success("Claim status updated successfully", convertToDto(updatedClaim))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteClaim(@PathVariable Long id) {
        claimService.deleteClaim(id);
        return ResponseEntity.ok(ApiResponse.success("Claim deleted successfully", null));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<ClaimDTO>>> getClaimsByStatus(@PathVariable String status) {
        List<Claim> claims = claimService.getClaimsByStatus(status);
        List<ClaimDTO> claimDTOs = claims.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(claimDTOs));
    }

    // Helper methods for DTO conversion
    private ClaimDTO convertToDto(Claim claim) {
        ClaimDTO dto = modelMapper.map(claim, ClaimDTO.class);
        if (claim.getPolicy() != null) {
            dto.setPolicyId(claim.getPolicy().getId());
        }
        return dto;
    }

    private Claim convertToEntity(ClaimDTO claimDTO) {
        return modelMapper.map(claimDTO, Claim.class);
    }
}