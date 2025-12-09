package com.example.miniproject.ui;

import com.example.miniproject.entity.User;
import com.example.miniproject.entity.UserRole;
import com.example.miniproject.entity.Customer;
import com.example.miniproject.service.UserService;
import com.example.miniproject.service.CustomerService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import org.springframework.security.crypto.password.PasswordEncoder;

@Route("")
@AnonymousAllowed
public class LoginView extends VerticalLayout {
    private final UserService userService;
    private final CustomerService customerService;
    private final PasswordEncoder passwordEncoder;
    private TextField username;
    private PasswordField password;
    private ComboBox<UserRole> roleCombo;

    public LoginView(UserService userService, CustomerService customerService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.customerService = customerService;
        this.passwordEncoder = passwordEncoder;

        configureLayout();
    }

    private void configureLayout() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // Title
        H1 title = new H1("Insurance Policy Management System");
        Paragraph subtitle = new Paragraph("Login to your account");

        // Form fields
        username = new TextField("Username");
        username.setWidth("300px");

        password = new PasswordField("Password");
        password.setWidth("300px");

        roleCombo = new ComboBox<>("Role");
        roleCombo.setItems(UserRole.values());
        roleCombo.setItemLabelGenerator(UserRole::getDisplayName);
        roleCombo.setWidth("300px");

        // Buttons
        Button loginButton = new Button("Login", e -> handleLogin());
        loginButton.setWidth("300px");

        Button registerButton = new Button("Register New User", e -> handleRegister());
        registerButton.setWidth("300px");

        // Add components
        add(title, subtitle, username, password, roleCombo, loginButton, registerButton);
    }

    private void handleLogin() {
        String user = username.getValue();
        String pass = password.getValue();
        UserRole role = roleCombo.getValue();

        if (user.isEmpty() || pass.isEmpty() || role == null) {
            Notification.show("Please fill in all fields", 3000, Notification.Position.MIDDLE);
            return;
        }

        try {
            User foundUser = userService.findByUsername(user);
            if (foundUser != null && passwordEncoder.matches(pass, foundUser.getPassword()) && foundUser.getRole() == role) {
                Notification.show("Login successful!", 2000, Notification.Position.MIDDLE);
                // Store user info in session and redirect
                getUI().ifPresent(ui -> {
                    ui.getSession().setAttribute("username", foundUser.getUsername());
                    ui.getSession().setAttribute("userRole", foundUser.getRole().name());
                    ui.navigate("dashboard");
                });
            } else {
                Notification.show("Invalid credentials or role mismatch", 3000, Notification.Position.MIDDLE);
            }
        } catch (Exception ex) {
            Notification.show("Login failed: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
        }
    }

    private void handleRegister() {
        String user = username.getValue();
        String pass = password.getValue();
        UserRole role = roleCombo.getValue();

        if (user.isEmpty() || pass.isEmpty() || role == null) {
            Notification.show("Please fill in all fields", 3000, Notification.Position.MIDDLE);
            return;
        }

        try {
            User existingUser = userService.findByUsername(user);
            if (existingUser != null) {
                Notification.show("Username already exists", 3000, Notification.Position.MIDDLE);
                return;
            }

            User newUser = new User();
            newUser.setUsername(user);
            newUser.setPassword(passwordEncoder.encode(pass));
            newUser.setRole(role);
            newUser.setName(user);
            newUser.setEmail(user + "@example.com");

            userService.save(newUser);
            
            // If registering as CUSTOMER, automatically create a Customer record
            if (role == UserRole.CUSTOMER) {
                Customer customer = new Customer();
                customer.setFirstName(user);
                customer.setLastName("Customer");
                customer.setEmail(user + "@example.com");
                customer.setPhone("N/A");
                customer.setAddress("N/A");
                customer.setCity("N/A");
                customer.setState("N/A");
                customer.setZipCode("N/A");
                customerService.save(customer);
                
                Notification.show("Registration successful! Customer profile created. Please login.", 3000, Notification.Position.MIDDLE);
            } else {
                Notification.show("Registration successful! Please login.", 3000, Notification.Position.MIDDLE);
            }
            
            // Clear form
            username.clear();
            password.clear();
            roleCombo.clear();
        } catch (Exception ex) {
            Notification.show("Registration failed: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
        }
    }
}
