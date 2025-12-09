package com.example.miniproject.config;

import com.example.miniproject.entity.Customer;
import com.example.miniproject.entity.Policy;
import com.example.miniproject.entity.Claim;
import com.example.miniproject.repository.CustomerRepository;
import com.example.miniproject.repository.PolicyRepository;
import com.example.miniproject.repository.ClaimRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(CustomerRepository customerRepository, 
                                           PolicyRepository policyRepository,
                                           ClaimRepository claimRepository) {
        return args -> {
            // Check if data already exists
            if (customerRepository.count() == 0) {
                // Create dummy customers
                Customer customer1 = new Customer();
                customer1.setFirstName("John");
                customer1.setLastName("Doe");
                customer1.setEmail("john.doe@example.com");
                customer1.setPhone("555-1234");
                customer1.setDateOfBirth(LocalDate.of(1990, 5, 15));
                customer1.setAddress("123 Main St");
                customer1.setCity("New York");
                customer1.setState("NY");
                customer1.setZipCode("10001");
                customerRepository.save(customer1);

                Customer customer2 = new Customer();
                customer2.setFirstName("Jane");
                customer2.setLastName("Smith");
                customer2.setEmail("jane.smith@example.com");
                customer2.setPhone("555-5678");
                customer2.setDateOfBirth(LocalDate.of(1985, 8, 22));
                customer2.setAddress("456 Oak Ave");
                customer2.setCity("Los Angeles");
                customer2.setState("CA");
                customer2.setZipCode("90001");
                customerRepository.save(customer2);

                Customer customer3 = new Customer();
                customer3.setFirstName("Robert");
                customer3.setLastName("Johnson");
                customer3.setEmail("robert.johnson@example.com");
                customer3.setPhone("555-9012");
                customer3.setDateOfBirth(LocalDate.of(1992, 3, 10));
                customer3.setAddress("789 Pine Rd");
                customer3.setCity("Chicago");
                customer3.setState("IL");
                customer3.setZipCode("60601");
                customerRepository.save(customer3);

                Customer customer4 = new Customer();
                customer4.setFirstName("Sarah");
                customer4.setLastName("Williams");
                customer4.setEmail("sarah.williams@example.com");
                customer4.setPhone("555-3456");
                customer4.setDateOfBirth(LocalDate.of(1988, 12, 5));
                customer4.setAddress("321 Elm St");
                customer4.setCity("Houston");
                customer4.setState("TX");
                customer4.setZipCode("77001");
                customerRepository.save(customer4);

                // Create dummy policies
                Policy policy1 = new Policy();
                policy1.setPolicyNumber("POL-2024-001");
                policy1.setPolicyType("AUTO");
                policy1.setCoverageAmount(new BigDecimal("50000"));
                policy1.setPremium(new BigDecimal("1200"));
                policy1.setStartDate(LocalDate.of(2024, 1, 1));
                policy1.setEndDate(LocalDate.of(2025, 1, 1));
                policy1.setStatus("ACTIVE");
                policy1.setCustomer(customer1);
                policyRepository.save(policy1);

                Policy policy2 = new Policy();
                policy2.setPolicyNumber("POL-2024-002");
                policy2.setPolicyType("HOME");
                policy2.setCoverageAmount(new BigDecimal("300000"));
                policy2.setPremium(new BigDecimal("1500"));
                policy2.setStartDate(LocalDate.of(2024, 2, 15));
                policy2.setEndDate(LocalDate.of(2025, 2, 15));
                policy2.setStatus("ACTIVE");
                policy2.setCustomer(customer2);
                policyRepository.save(policy2);

                Policy policy3 = new Policy();
                policy3.setPolicyNumber("POL-2024-003");
                policy3.setPolicyType("LIFE");
                policy3.setCoverageAmount(new BigDecimal("500000"));
                policy3.setPremium(new BigDecimal("800"));
                policy3.setStartDate(LocalDate.of(2023, 6, 1));
                policy3.setEndDate(LocalDate.of(2026, 6, 1));
                policy3.setStatus("ACTIVE");
                policy3.setCustomer(customer3);
                policyRepository.save(policy3);

                Policy policy4 = new Policy();
                policy4.setPolicyNumber("POL-2024-004");
                policy4.setPolicyType("HEALTH");
                policy4.setCoverageAmount(new BigDecimal("100000"));
                policy4.setPremium(new BigDecimal("600"));
                policy4.setStartDate(LocalDate.of(2024, 3, 1));
                policy4.setEndDate(LocalDate.of(2025, 3, 1));
                policy4.setStatus("ACTIVE");
                policy4.setCustomer(customer4);
                policyRepository.save(policy4);

                Policy policy5 = new Policy();
                policy5.setPolicyNumber("POL-2024-005");
                policy5.setPolicyType("AUTO");
                policy5.setCoverageAmount(new BigDecimal("75000"));
                policy5.setPremium(new BigDecimal("1400"));
                policy5.setStartDate(LocalDate.of(2024, 4, 1));
                policy5.setEndDate(LocalDate.of(2025, 4, 1));
                policy5.setStatus("ACTIVE");
                policy5.setCustomer(customer1);
                policyRepository.save(policy5);

                // Create dummy claims
                Claim claim1 = new Claim();
                claim1.setClaimNumber("CLM-2024-001");
                claim1.setDescription("Car accident damage");
                claim1.setClaimDate(LocalDate.of(2024, 5, 10));
                claim1.setStatus("PENDING");
                claim1.setClaimAmount(new BigDecimal("5000"));
                claim1.setNotes("Waiting for assessment");
                claim1.setPolicy(policy1);
                claimRepository.save(claim1);

                Claim claim2 = new Claim();
                claim2.setClaimNumber("CLM-2024-002");
                claim2.setDescription("Water damage in basement");
                claim2.setClaimDate(LocalDate.of(2024, 5, 15));
                claim2.setStatus("APPROVED");
                claim2.setClaimAmount(new BigDecimal("15000"));
                claim2.setNotes("Approved for full coverage");
                claim2.setPolicy(policy2);
                claimRepository.save(claim2);

                Claim claim3 = new Claim();
                claim3.setClaimNumber("CLM-2024-003");
                claim3.setDescription("Medical expenses");
                claim3.setClaimDate(LocalDate.of(2024, 5, 20));
                claim3.setStatus("PENDING");
                claim3.setClaimAmount(new BigDecimal("3000"));
                claim3.setNotes("Under review");
                claim3.setPolicy(policy4);
                claimRepository.save(claim3);

                System.out.println("✅ Dummy data initialized successfully!");
                System.out.println("   - 4 Customers created");
                System.out.println("   - 5 Policies created");
                System.out.println("   - 3 Claims created");
            }
        };
    }
}
