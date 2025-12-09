package com.example.miniproject.repository;

import com.example.miniproject.entity.Customer;
import com.example.miniproject.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    List<Policy> findByCustomer(Customer customer);
    List<Policy> findByCustomerId(Long customerId);
    Optional<Policy> findByPolicyNumber(String policyNumber);
    List<Policy> findByStatus(String status);
}
