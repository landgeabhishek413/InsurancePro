package com.example.miniproject.service;

import com.example.miniproject.entity.Claim;
import com.example.miniproject.entity.Policy;
import com.example.miniproject.entity.Customer;
import com.example.miniproject.exception.ResourceNotFoundException;
import com.example.miniproject.repository.ClaimRepository;
import com.example.miniproject.repository.PolicyRepository;
import com.example.miniproject.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;

    @Autowired
    public ClaimService(ClaimRepository claimRepository, PolicyRepository policyRepository, CustomerRepository customerRepository) {
        this.claimRepository = claimRepository;
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
    }

    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    public Claim getClaimById(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id: " + id));
    }

    public Claim getClaimByNumber(String claimNumber) {
        return claimRepository.findByClaimNumber(claimNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with number: " + claimNumber));
    }

    public List<Claim> getClaimsByPolicyId(Long policyId) {
        if (!policyRepository.existsById(policyId)) {
            throw new ResourceNotFoundException("Policy not found with id: " + policyId);
        }
        return claimRepository.findByPolicyId(policyId);
    }

    public List<Claim> getClaimsByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
        
        // Get all policies for this customer
        List<Policy> customerPolicies = policyRepository.findByCustomerId(customer.getId());
        
        // Get all claims for these policies
        return claimRepository.findByPolicyIn(customerPolicies);
    }

    public Claim createClaim(Claim claim, Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with id: " + policyId));
        
        if (!"ACTIVE".equals(policy.getStatus())) {
            throw new IllegalStateException("Cannot file claim on an inactive or cancelled policy");
        }
        
        claim.setPolicy(policy);
        claim.setStatus("PENDING");
        claim.setClaimDate(LocalDate.now());
        
        // Set default claim amount if not provided
        if (claim.getClaimAmount() == null) {
            claim.setClaimAmount(BigDecimal.ZERO);
        }
        
        return claimRepository.save(claim);
    }

    public Claim updateClaim(Long id, Claim claimDetails) {
        Claim claim = getClaimById(id);
        
        // Update fields if they are not null
        if (claimDetails.getDescription() != null) {
            claim.setDescription(claimDetails.getDescription());
        }
        if (claimDetails.getClaimAmount() != null) {
            claim.setClaimAmount(claimDetails.getClaimAmount());
        }
        if (claimDetails.getNotes() != null) {
            claim.setNotes(claimDetails.getNotes());
        }
        
        return claimRepository.save(claim);
    }

    public Claim updateClaimStatus(Long id, String status, String notes) {
        Claim claim = getClaimById(id);
        
        if (status != null) {
            if (!List.of("PENDING", "APPROVED", "REJECTED", "PAID").contains(status)) {
                throw new IllegalArgumentException("Invalid claim status: " + status);
            }
            claim.setStatus(status);
        }
        
        if (notes != null && !notes.trim().isEmpty()) {
            claim.setNotes(notes);
        }
        
        return claimRepository.save(claim);
    }

    public void deleteClaim(Long id) {
        Claim claim = getClaimById(id);
        claimRepository.delete(claim);
    }

    public List<Claim> getClaimsByStatus(String status) {
        return claimRepository.findByStatus(status);
    }

    public List<Claim> findAll() {
        return claimRepository.findAll();
    }

    public void save(Claim claim) {
        claimRepository.save(claim);
    }

    public void delete(Long id) {
        claimRepository.deleteById(id);
    }
}
