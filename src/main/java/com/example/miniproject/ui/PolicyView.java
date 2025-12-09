package com.example.miniproject.ui;

import com.example.miniproject.entity.Customer;
import com.example.miniproject.entity.Policy;
import com.example.miniproject.service.CustomerService;
import com.example.miniproject.service.PolicyService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;

@Route("policies")
public class PolicyView extends VerticalLayout {
    private final PolicyService policyService;
    private final CustomerService customerService;
    private final Grid<Policy> grid;
    private final TextField policyNumber = new TextField("Policy Number");
    private final ComboBox<String> policyType = new ComboBox<>("Policy Type");
    private final NumberField coverageAmount = new NumberField("Coverage Amount");
    private final NumberField premium = new NumberField("Premium");
    private final DatePicker startDate = new DatePicker("Start Date");
    private final DatePicker endDate = new DatePicker("End Date");
    private final ComboBox<Customer> customer = new ComboBox<>("Customer");
    private final ComboBox<String> status = new ComboBox<>("Status");
    private final Binder<Policy> binder = new Binder<>(Policy.class);

    public PolicyView(PolicyService policyService, CustomerService customerService) {
        this.policyService = policyService;
        this.customerService = customerService;
        this.grid = new Grid<>(Policy.class);
        
        configureLayout();
        configureBinder();
        updateGrid();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Form layout
        Button addButton = new Button("Add Policy", e -> openAddDialog());
        Button backButton = new Button("Back to Dashboard", e -> getUI().ifPresent(ui -> ui.navigate("dashboard")));
        
        HorizontalLayout buttonLayout = new HorizontalLayout(addButton, backButton);
        buttonLayout.setWidthFull();
        
        // Configure grid
        grid.setSizeFull();
        grid.setColumns("id", "policyNumber", "policyType", "premium", "status");
        grid.addComponentColumn(policy -> new Button("Edit", e -> openEditDialog(policy)))
            .setHeader("Actions");
        grid.addComponentColumn(policy -> new Button("Delete", e -> deletePolicy(policy)))
            .setHeader("");
        
        // Add components to view
        add(buttonLayout, grid);
        setFlexGrow(1, grid);
    }

    private void configureBinder() {
        binder.forField(policyNumber)
            .asRequired("Policy Number is required")
            .bind(Policy::getPolicyNumber, Policy::setPolicyNumber);
            
        binder.forField(policyType)
            .asRequired("Policy Type is required")
            .bind(Policy::getPolicyType, Policy::setPolicyType);
            
        binder.forField(coverageAmount)
            .bind(policy -> policy.getCoverageAmount() != null ? policy.getCoverageAmount().doubleValue() : null,
                  (policy, value) -> policy.setCoverageAmount(value != null ? BigDecimal.valueOf(value) : null));
            
        binder.forField(premium)
            .bind(policy -> policy.getPremium() != null ? policy.getPremium().doubleValue() : null,
                  (policy, value) -> policy.setPremium(value != null ? BigDecimal.valueOf(value) : null));
            
        binder.forField(startDate)
            .bind(Policy::getStartDate, Policy::setStartDate);
            
        binder.forField(endDate)
            .bind(Policy::getEndDate, Policy::setEndDate);
            
        binder.forField(customer)
            .asRequired("Customer is required")
            .bind(Policy::getCustomer, Policy::setCustomer);
            
        binder.forField(status)
            .bind(Policy::getStatus, Policy::setStatus);
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Add New Policy");
        
        // Setup dropdowns
        policyType.setItems("AUTO", "HOME", "LIFE", "HEALTH");
        status.setItems("ACTIVE", "EXPIRED", "CANCELLED", "PENDING");
        customer.setItems(customerService.findAll());
        customer.setItemLabelGenerator(c -> c.getFirstName() + " " + c.getLastName());
        
        VerticalLayout formLayout = new VerticalLayout(policyNumber, policyType, customer, coverageAmount, premium, startDate, endDate, status);
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        
        Button saveButton = new Button("Save", e -> {
            if (binder.validate().isOk()) {
                Policy policy = new Policy();
                if (binder.writeBeanIfValid(policy)) {
                    policyService.save(policy);
                    clearForm();
                    updateGrid();
                    dialog.close();
                    Notification.show("Policy added successfully");
                }
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        dialog.add(formLayout, buttonLayout);
        dialog.open();
    }

    private void openEditDialog(Policy policy) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edit Policy");
        
        // Setup dropdowns
        policyType.setItems("AUTO", "HOME", "LIFE", "HEALTH");
        status.setItems("ACTIVE", "EXPIRED", "CANCELLED", "PENDING");
        customer.setItems(customerService.findAll());
        customer.setItemLabelGenerator(c -> c.getFirstName() + " " + c.getLastName());
        
        // Store the original policy ID
        Long policyId = policy.getId();
        
        binder.readBean(policy);
        
        VerticalLayout formLayout = new VerticalLayout(
            policyNumber, policyType, customer, 
            coverageAmount, premium, 
            startDate, endDate, status
        );
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        
        Button saveButton = new Button("Save", e -> {
            if (binder.validate().isOk()) {
                try {
                    Policy updatedPolicy = new Policy();
                    if (binder.writeBeanIfValid(updatedPolicy)) {
                        // Set the ID from the original policy
                        updatedPolicy.setId(policyId);
                        // Use updatePolicy instead of save
                        policyService.updatePolicy(policyId, updatedPolicy);
                        updateGrid();
                        dialog.close();
                        Notification.show("Policy updated successfully");
                    }
                } catch (Exception ex) {
                    Notification.show("Error updating policy: " + ex.getMessage(), 
                                    5000, Notification.Position.MIDDLE);
                }
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        dialog.add(formLayout, buttonLayout);
        dialog.open();
    }

    private void deletePolicy(Policy policy) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirm Delete");
        confirmDialog.add("Are you sure you want to delete policy: " + policy.getPolicyNumber() + "?");
        
        Button deleteButton = new Button("Delete", e -> {
            try {
                policyService.deletePolicy(policy.getId());
                updateGrid();
                confirmDialog.close();
                Notification.show("Policy deleted successfully");
            } catch (Exception ex) {
                Notification.show("Error deleting policy: " + ex.getMessage(), 
                                5000, Notification.Position.MIDDLE);
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> confirmDialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(deleteButton, cancelButton);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        buttonLayout.setSpacing(true);
        
        confirmDialog.add(buttonLayout);
        confirmDialog.open();
    }

    private void clearForm() {
        policyNumber.clear();
        policyType.clear();
        coverageAmount.clear();
        premium.clear();
        startDate.clear();
        endDate.clear();
        customer.clear();
        status.clear();
    }

    private void updateGrid() {
        grid.setItems(policyService.findAll());
    }
}
