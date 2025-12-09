package com.example.miniproject.ui;

import com.example.miniproject.dto.CustomerDTO;
import com.example.miniproject.entity.Customer;
import com.example.miniproject.service.CustomerService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;

@Route("customers")
public class CustomerView extends VerticalLayout {
    private final CustomerService customerService;
    private final Grid<Customer> grid;
    private final TextField firstName = new TextField("First Name");
    private final TextField lastName = new TextField("Last Name");
    private final EmailField email = new EmailField("Email");
    private final TextField phone = new TextField("Phone");
    private final TextField address = new TextField("Address");
    private final TextField city = new TextField("City");
    private final TextField state = new TextField("State");
    private final TextField zipCode = new TextField("Zip Code");
    private final Binder<Customer> binder = new Binder<>(Customer.class);

    public CustomerView(CustomerService customerService) {
        this.customerService = customerService;
        this.grid = new Grid<>(Customer.class);
        
        configureLayout();
        configureBinder();
        updateGrid();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Form layout
        Button addButton = new Button("Add Customer", e -> openAddDialog());
        Button backButton = new Button("Back to Dashboard", e -> getUI().ifPresent(ui -> ui.navigate("dashboard")));
        
        HorizontalLayout buttonLayout = new HorizontalLayout(addButton, backButton);
        buttonLayout.setWidthFull();
        
        // Configure grid
        grid.setSizeFull();
        grid.setColumns("id", "firstName", "lastName", "email", "phone", "city", "state");
        grid.addComponentColumn(customer -> new Button("Edit", e -> openEditDialog(customer)))
            .setHeader("Actions");
        grid.addComponentColumn(customer -> new Button("Delete", e -> deleteCustomer(customer)))
            .setHeader("");
        
        // Add components to view
        add(buttonLayout, grid);
        setFlexGrow(1, grid);
    }

    private void configureBinder() {
        binder.forField(firstName)
            .asRequired("First Name is required")
            .bind(Customer::getFirstName, Customer::setFirstName);
            
        binder.forField(lastName)
            .asRequired("Last Name is required")
            .bind(Customer::getLastName, Customer::setLastName);
            
        binder.forField(email)
            .asRequired("Email is required")
            .withValidator(this::isValidEmail, "Please enter a valid email address")
            .bind(Customer::getEmail, Customer::setEmail);
            
        binder.forField(phone)
            .bind(Customer::getPhone, Customer::setPhone);
            
        binder.forField(address)
            .bind(Customer::getAddress, Customer::setAddress);
            
        binder.forField(city)
            .bind(Customer::getCity, Customer::setCity);
            
        binder.forField(state)
            .bind(Customer::getState, Customer::setState);
            
        binder.forField(zipCode)
            .bind(Customer::getZipCode, Customer::setZipCode);
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$");
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Add New Customer");
        
        VerticalLayout formLayout = new VerticalLayout(firstName, lastName, email, phone, address, city, state, zipCode);
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        
        Button saveButton = new Button("Save", e -> {
            if (binder.validate().isOk()) {
                Customer customer = new Customer();
                if (binder.writeBeanIfValid(customer)) {
                    customerService.save(customer);
                    clearForm();
                    updateGrid();
                    dialog.close();
                    Notification.show("Customer added successfully");
                }
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        dialog.add(formLayout, buttonLayout);
        dialog.open();
    }

    private void openEditDialog(Customer customer) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edit Customer");
        
        binder.readBean(customer);
        
        VerticalLayout formLayout = new VerticalLayout(firstName, lastName, email, phone, address, city, state, zipCode);
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        
        Button saveButton = new Button("Save", e -> {
            if (binder.validate().isOk()) {
                if (binder.writeBeanIfValid(customer)) {
                    customerService.save(customer);
                    clearForm();
                    updateGrid();
                    dialog.close();
                    Notification.show("Customer updated successfully");
                }
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        dialog.add(formLayout, buttonLayout);
        dialog.open();
    }

    private void deleteCustomer(Customer customer) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirm Delete");
        confirmDialog.add("Are you sure you want to delete this customer?");
        
        Button deleteButton = new Button("Delete", e -> {
            customerService.delete(customer.getId());
            updateGrid();
            confirmDialog.close();
            Notification.show("Customer deleted successfully");
        });
        
        Button cancelButton = new Button("Cancel", e -> confirmDialog.close());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(deleteButton, cancelButton);
        confirmDialog.add(buttonLayout);
        confirmDialog.open();
    }

    private void clearForm() {
        firstName.clear();
        lastName.clear();
        email.clear();
        phone.clear();
        address.clear();
        city.clear();
        state.clear();
        zipCode.clear();
    }

    private void updateGrid() {
        grid.setItems(customerService.findAll());
    }
}
