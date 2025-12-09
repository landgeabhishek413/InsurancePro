package com.example.miniproject.ui.customer;

import com.example.miniproject.service.PolicyService;
import com.example.miniproject.service.ClaimService;
import com.example.miniproject.entity.Policy;
import com.example.miniproject.entity.Claim;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.springframework.security.core.context.SecurityContextHolder;

@Route("customer/dashboard")
public class CustomerDashboardView extends VerticalLayout {
    
    private final PolicyService policyService;
    private final ClaimService claimService;
    
    public CustomerDashboardView(PolicyService policyService, ClaimService claimService) {
        this.policyService = policyService;
        this.claimService = claimService;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        
        add(new H1("Customer Dashboard"));
        
        // My Policies Section
        add(new H1("My Policies"));
        Grid<Policy> policyGrid = new Grid<>(Policy.class, false);
        policyGrid.addColumn(Policy::getPolicyNumber).setHeader("Policy Number");
        policyGrid.addColumn(Policy::getPolicyType).setHeader("Type");
        policyGrid.addColumn(Policy::getStatus).setHeader("Status");
        policyGrid.addColumn(Policy::getStartDate).setHeader("Start Date");
        policyGrid.addColumn(Policy::getEndDate).setHeader("End Date");
        
        // Load current user's policies
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        policyGrid.setItems(policyService.findByCustomerUsername(username));
        
        add(policyGrid);
        
        // File Claim Button
        Button fileClaimBtn = new Button("File New Claim", e -> {
            getUI().ifPresent(ui -> ui.navigate("customer/file-claim"));
        });
        add(fileClaimBtn);
        
        // My Claims Section
        add(new H1("My Claims"));
        Grid<Claim> claimsGrid = new Grid<>(Claim.class, false);
        claimsGrid.addColumn(Claim::getClaimNumber).setHeader("Claim #");
        claimsGrid.addColumn(Claim::getClaimDate).setHeader("Date");
        claimsGrid.addColumn(Claim::getStatus).setHeader("Status");
        claimsGrid.addColumn(Claim::getClaimAmount).setHeader("Amount");
        claimsGrid.addColumn(claim -> claim.getPolicy().getPolicyNumber()).setHeader("Policy #");
        
        // Load current user's claims
        claimsGrid.setItems(claimService.findByCustomerUsername(username));
        
        add(claimsGrid);
        
        // Logout Button
        Button logoutBtn = new Button("Logout", e -> {
            SecurityContextHolder.clearContext();
            getUI().ifPresent(ui -> ui.navigate(""));
        });
        add(logoutBtn);
    }
}
