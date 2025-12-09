package com.example.miniproject.ui;

import com.example.miniproject.entity.Claim;
import com.example.miniproject.entity.Policy;
import com.example.miniproject.service.ClaimService;
import com.example.miniproject.service.PolicyService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;

@Route("claims")
public class ClaimView extends VerticalLayout {
    private final ClaimService claimService;
    private final PolicyService policyService;
    private final Grid<Claim> grid;
    private final TextField claimNumber = new TextField("Claim Number");
    private final TextArea description = new TextArea("Description");
    private final DatePicker claimDate = new DatePicker("Claim Date");
    private final ComboBox<String> status = new ComboBox<>("Status");
    private final NumberField claimAmount = new NumberField("Claim Amount");
    private final TextArea notes = new TextArea("Notes");
    private final ComboBox<Policy> policy = new ComboBox<>("Policy");
    private final Binder<Claim> binder = new Binder<>(Claim.class);

    public ClaimView(ClaimService claimService, PolicyService policyService) {
        this.claimService = claimService;
        this.policyService = policyService;
        this.grid = new Grid<>(Claim.class);
        
        configureLayout();
        configureBinder();
        updateGrid();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Form layout
        Button addButton = new Button("File Claim", e -> openAddDialog());
        Button backButton = new Button("Back to Dashboard", e -> getUI().ifPresent(ui -> ui.navigate("dashboard")));
        
        HorizontalLayout buttonLayout = new HorizontalLayout(addButton, backButton);
        buttonLayout.setWidthFull();
        
        // Configure grid
        grid.setSizeFull();
        grid.setColumns("id", "claimNumber", "description", "claimDate", "status", "claimAmount");
        grid.addComponentColumn(claim -> new Button("Edit", e -> openEditDialog(claim)))
            .setHeader("Actions");
        grid.addComponentColumn(claim -> new Button("Delete", e -> deleteClaim(claim)))
            .setHeader("");
        
        // Add components to view
        add(buttonLayout, grid);
        setFlexGrow(1, grid);
    }

    private void configureBinder() {
        binder.forField(claimNumber)
            .asRequired("Claim Number is required")
            .bind(Claim::getClaimNumber, Claim::setClaimNumber);
            
        binder.forField(description)
            .asRequired("Description is required")
            .bind(Claim::getDescription, Claim::setDescription);
            
        binder.forField(claimDate)
            .bind(Claim::getClaimDate, Claim::setClaimDate);
            
        binder.forField(status)
            .bind(Claim::getStatus, Claim::setStatus);
            
        binder.forField(claimAmount)
            .bind(claim -> claim.getClaimAmount() != null ? claim.getClaimAmount().doubleValue() : null,
                  (claim, value) -> claim.setClaimAmount(value != null ? BigDecimal.valueOf(value) : null));
            
        binder.forField(notes)
            .bind(Claim::getNotes, Claim::setNotes);
            
        binder.forField(policy)
            .asRequired("Policy is required")
            .bind(Claim::getPolicy, Claim::setPolicy);
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("File New Claim");
        
        // Setup dropdowns
        status.setItems("PENDING", "APPROVED", "REJECTED", "PAID");
        policy.setItems(policyService.findAll());
        policy.setItemLabelGenerator(p -> p.getPolicyNumber() + " - " + p.getPolicyType());
        
        description.setHeight("100px");
        notes.setHeight("100px");
        
        VerticalLayout formLayout = new VerticalLayout(claimNumber, policy, description, claimDate, claimAmount, status, notes);
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        
        Button saveButton = new Button("Save", e -> {
            if (binder.validate().isOk()) {
                Claim claim = new Claim();
                if (binder.writeBeanIfValid(claim)) {
                    claimService.save(claim);
                    clearForm();
                    updateGrid();
                    dialog.close();
                    Notification.show("Claim filed successfully");
                }
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        dialog.add(formLayout, buttonLayout);
        dialog.open();
    }

    private void openEditDialog(Claim claim) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edit Claim");
        
        status.setItems("PENDING", "APPROVED", "REJECTED", "PAID");
        policy.setItems(policyService.findAll());
        policy.setItemLabelGenerator(p -> p.getPolicyNumber() + " - " + p.getPolicyType());
        
        description.setHeight("100px");
        notes.setHeight("100px");
        
        binder.readBean(claim);
        
        VerticalLayout formLayout = new VerticalLayout(claimNumber, policy, description, claimDate, claimAmount, status, notes);
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        
        Button saveButton = new Button("Save", e -> {
            if (binder.validate().isOk()) {
                if (binder.writeBeanIfValid(claim)) {
                    claimService.save(claim);
                    clearForm();
                    updateGrid();
                    dialog.close();
                    Notification.show("Claim updated successfully");
                }
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        dialog.add(formLayout, buttonLayout);
        dialog.open();
    }

    private void deleteClaim(Claim claim) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirm Delete");
        confirmDialog.add("Are you sure you want to delete this claim?");
        
        Button deleteButton = new Button("Delete", e -> {
            claimService.delete(claim.getId());
            updateGrid();
            confirmDialog.close();
            Notification.show("Claim deleted successfully");
        });
        
        Button cancelButton = new Button("Cancel", e -> confirmDialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(deleteButton, cancelButton);
        confirmDialog.add(buttonLayout);
        confirmDialog.open();
    }

    private void clearForm() {
        claimNumber.clear();
        description.clear();
        claimDate.clear();
        status.clear();
        claimAmount.clear();
        notes.clear();
        policy.clear();
    }

    private void updateGrid() {
        grid.setItems(claimService.findAll());
    }
}
