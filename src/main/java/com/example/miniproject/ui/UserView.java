package com.example.miniproject.ui;

import com.example.miniproject.entity.User;
import com.example.miniproject.service.UserService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.Route;

@Route("users")
public class UserView extends VerticalLayout {
    private final UserService service;
    private final Grid<User> grid;
    private final TextField name = new TextField("Name");
    private final EmailField email = new EmailField("Email");
    private final Binder<User> binder = new Binder<>(User.class);

    public UserView(UserService service) {
        this.service = service;
        this.grid = new Grid<>(User.class);
        
        configureLayout();
        configureBinder();
        updateGrid();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Form layout
        Button saveButton = new Button("Save");
        saveButton.addClickListener(e -> saveUser());
        
        HorizontalLayout formLayout = new HorizontalLayout(name, email, saveButton);
        formLayout.setDefaultVerticalComponentAlignment(Alignment.END);
        formLayout.setWidthFull();
        
        // Configure grid
        grid.setSizeFull();
        grid.setColumns("id", "name", "email");
        
        // Add components to view
        add(formLayout, grid);
        setFlexGrow(1, grid);
    }

    private void configureBinder() {
        binder.forField(name)
            .asRequired("Name is required")
            .bind(User::getName, User::setName);
            
        binder.forField(email)
            .asRequired("Email is required")
            .withValidator(this::isValidEmail, "Please enter a valid email address")
            .bind(User::getEmail, User::setEmail);
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$");
    }

    private void saveUser() {
        try {
            if (binder.validate().isOk()) {
                User user = new User();
                if (binder.writeBeanIfValid(user)) {
                    service.save(user);
                    name.clear();
                    email.clear();
                    updateGrid();
                    Notification.show("User saved successfully");
                }
            } else {
                Notification.show("Please fill in all required fields with valid data", 3000, 
                    Notification.Position.MIDDLE);
            }
        } catch (Exception ex) {
            Notification.show("Error saving user: " + ex.getMessage(), 5000, 
                Notification.Position.MIDDLE);
            ex.printStackTrace();
        }
    }

    private void updateGrid() {
        grid.setItems(service.findAll());
    }
}
