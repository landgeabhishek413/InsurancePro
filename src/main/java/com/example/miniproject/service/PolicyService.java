package com.example.miniproject.service;

import com.example.miniproject.entity.Customer;
import com.example.miniproject.entity.Policy;
import com.example.miniproject.exception.ResourceNotFoundException;
import com.example.miniproject.repository.CustomerRepository;
import com.example.miniproject.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;

    @Autowired
    public PolicyService(PolicyRepository policyRepository, CustomerRepository customerRepository) {
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
    }

    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    public Policy getPolicyById(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with id: " + id));
    }

    public Policy getPolicyByNumber(String policyNumber) {
        return policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with number: " + policyNumber));
    }

    public List<Policy> getPoliciesByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }
        return policyRepository.findByCustomerId(customerId);
    }

    public List<Policy> getPoliciesByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
        return policyRepository.findByCustomerId(customer.getId());
    }

    public Policy createPolicy(Policy policy, Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        
        policy.setCustomer(customer);
        policy.setStatus("ACTIVE");
        
        // Set default values if not provided
        if (policy.getStartDate() == null) {
            policy.setStartDate(LocalDate.now());
        }
        if (policy.getEndDate() == null && policy.getStartDate() != null) {
            policy.setEndDate(policy.getStartDate().plusYears(1));
        }
        if (policy.getPremium() == null) {
            policy.setPremium(BigDecimal.ZERO);
        }
        if (policy.getCoverageAmount() == null) {
            policy.setCoverageAmount(BigDecimal.ZERO);
        }
        
        return policyRepository.save(policy);
    }

    @Transactional
    public Policy updatePolicy(Long id, Policy policyDetails) {
        Policy policy = getPolicyById(id);
        
        // Only update non-null and non-empty fields
        if (policyDetails.getPolicyNumber() != null && !policyDetails.getPolicyNumber().isEmpty()) {
            policy.setPolicyNumber(policyDetails.getPolicyNumber());
        }
        if (policyDetails.getPolicyType() != null && !policyDetails.getPolicyType().isEmpty()) {
            policy.setPolicyType(policyDetails.getPolicyType());
        }
        if (policyDetails.getCoverageAmount() != null) {
            policy.setCoverageAmount(policyDetails.getCoverageAmount());
        }
        if (policyDetails.getPremium() != null) {
            policy.setPremium(policyDetails.getPremium());
        }
        if (policyDetails.getStartDate() != null) {
            policy.setStartDate(policyDetails.getStartDate());
        }
        if (policyDetails.getEndDate() != null) {
            policy.setEndDate(policyDetails.getEndDate());
        }
        if (policyDetails.getStatus() != null && !policyDetails.getStatus().isEmpty()) {
            policy.setStatus(policyDetails.getStatus());
        }
        if (policyDetails.getCustomer() != null) {
            policy.setCustomer(policyDetails.getCustomer());
        }
        
        return policyRepository.save(policy);
    }

    public void cancelPolicy(Long id) {
        Policy policy = getPolicyById(id);
        policy.setStatus("CANCELLED");
        policyRepository.save(policy);
    }

    public void deletePolicy(Long id) {
        Policy policy = getPolicyById(id);
        policyRepository.delete(policy);
    }

    public List<Policy> getPoliciesByStatus(String status) {
        return policyRepository.findByStatus(status);
    }

    public List<Policy> findAll() {
        return policyRepository.findAll();
    }

    public void save(Policy policy) {
        policyRepository.save(policy);
    }

    public void delete(Long id) {
        policyRepository.deleteById(id);
    }
}
