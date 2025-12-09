package com.example.miniproject.ui.agent;

import com.example.miniproject.entity.Customer;
import com.example.miniproject.entity.Policy;
import com.example.miniproject.entity.Claim;
import com.example.miniproject.service.CustomerService;
import com.example.miniproject.service.PolicyService;
import com.example.miniproject.service.ClaimService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.Route;
import org.springframework.security.core.context.SecurityContextHolder;

@Route("agent/dashboard")
public class AgentDashboardView extends VerticalLayout {
    
    private final CustomerService customerService;
    private final PolicyService policyService;
    private final ClaimService claimService;
    
    public AgentDashboardView(CustomerService customerService, 
                            PolicyService policyService, 
                            ClaimService claimService) {
        this.customerService = customerService;
        this.policyService = policyService;
        this.claimService = claimService;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        
        add(new H1("Agent Dashboard"));
        
        // Tabs for different management sections
        Tab customersTab = new Tab("Customers");
        Tab policiesTab = new Tab("Policies");
        Tab claimsTab = new Tab("Claims");
        Tabs tabs = new Tabs(customersTab, policiesTab, claimsTab);
        tabs.setWidthFull();
        
        // Customers Grid
        Grid<Customer> customersGrid = new Grid<>(Customer.class, false);
        customersGrid.addColumn(Customer::getFirstName).setHeader("First Name");
        customersGrid.addColumn(Customer::getLastName).setHeader("Last Name");
        customersGrid.addColumn(Customer::getEmail).setHeader("Email");
        customersGrid.addColumn(Customer::getPhone).setHeader("Phone");
        customersGrid.setItems(customerService.findAll());
        
        // Policies Grid
        Grid<Policy> policiesGrid = new Grid<>(Policy.class, false);
        policiesGrid.addColumn(Policy::getPolicyNumber).setHeader("Policy #");
        policiesGrid.addColumn(p -> {
            Customer cust = p.getCustomer();
            return cust != null ? cust.getFirstName() + " " + cust.getLastName() : "N/A";
        }).setHeader("Customer");
        policiesGrid.addColumn(Policy::getPolicyType).setHeader("Type");
        policiesGrid.addColumn(Policy::getStatus).setHeader("Status");
        policiesGrid.addColumn(Policy::getStartDate).setHeader("Start Date");
        policiesGrid.addColumn(Policy::getEndDate).setHeader("End Date");
        policiesGrid.setItems(policyService.findAll());
        
        // Claims Grid
        Grid<Claim> claimsGrid = new Grid<>(Claim.class, false);
        claimsGrid.addColumn(Claim::getClaimNumber).setHeader("Claim #");
        claimsGrid.addColumn(claim -> claim.getPolicy().getPolicyNumber()).setHeader("Policy #");
        claimsGrid.addColumn(claim -> {
            Customer cust = claim.getPolicy().getCustomer();
            return cust != null ? cust.getFirstName() + " " + cust.getLastName() : "N/A";
        }).setHeader("Customer");
        claimsGrid.addColumn(Claim::getClaimDate).setHeader("Date");
        claimsGrid.addColumn(Claim::getStatus).setHeader("Status");
        claimsGrid.addColumn(Claim::getClaimAmount).setHeader("Amount");
        claimsGrid.setItems(claimService.findAll());
        
        // Action Buttons
        Button addCustomerBtn = new Button("Add Customer", e -> getUI().ifPresent(ui -> ui.navigate("agent/customers/add")));
        Button addPolicyBtn = new Button("Add Policy", e -> getUI().ifPresent(ui -> ui.navigate("agent/policies/add")));
        Button processClaimBtn = new Button("Process Claim", e -> getUI().ifPresent(ui -> ui.navigate("agent/claims/process")));
        
        // Add components to tabs
        VerticalLayout customersContent = new VerticalLayout(addCustomerBtn, customersGrid);
        VerticalLayout policiesContent = new VerticalLayout(addPolicyBtn, policiesGrid);
        VerticalLayout claimsContent = new VerticalLayout(processClaimBtn, claimsGrid);
        
        // Show only the selected tab content
        customersContent.setVisible(true);
        policiesContent.setVisible(false);
        claimsContent.setVisible(false);
        
        tabs.addSelectedChangeListener(event -> {
            customersContent.setVisible(event.getSelectedTab() == customersTab);
            policiesContent.setVisible(event.getSelectedTab() == policiesTab);
            claimsContent.setVisible(event.getSelectedTab() == claimsTab);
        });
        
        // Logout Button
        Button logoutBtn = new Button("Logout", e -> {
            SecurityContextHolder.clearContext();
            getUI().ifPresent(ui -> ui.navigate(""));
        });
        
        add(tabs, customersContent, policiesContent, claimsContent, logoutBtn);
    }
}
