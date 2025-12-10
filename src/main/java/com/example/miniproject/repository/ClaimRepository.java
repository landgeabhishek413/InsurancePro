package com.example.miniproject.repository;

import com.example.miniproject.entity.Claim;
import com.example.miniproject.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByPolicy(Policy policy);
    List<Claim> findByPolicyId(Long policyId);
    List<Claim> findByPolicyIn(List<Policy> policies);
    List<Claim> findByStatus(String status);
    Optional<Claim> findByClaimNumber(String claimNumber);
}
