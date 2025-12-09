package com.example.miniproject.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Route("dashboard")
public class DashboardView extends VerticalLayout {

    public DashboardView() {
        configureLayout();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Get username and role from session
        String username = "User";
        String role = "CUSTOMER";
        
        try {
            if (getUI().isPresent()) {
                Object usernameAttr = getUI().get().getSession().getAttribute("username");
                Object roleAttr = getUI().get().getSession().getAttribute("userRole");
                
                if (usernameAttr != null) {
                    username = (String) usernameAttr;
                }
                if (roleAttr != null) {
                    role = (String) roleAttr;
                }
            }
        } catch (Exception e) {
            // Fallback to authentication
        }
        
        // Fallback to authentication if session is empty
        if (username == null || username.isEmpty() || "User".equals(username)) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null) {
                username = auth.getName();
            }
        }
        
        if (role == null || role.isEmpty() || "CUSTOMER".equals(role)) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null) {
                role = auth.getAuthorities().stream()
                    .map(a -> a.getAuthority().replace("ROLE_", ""))
                    .findFirst()
                    .orElse("CUSTOMER");
            }
        }

        H1 title = new H1("Welcome, " + username + "!");
        Paragraph roleInfo = new Paragraph("Role: " + role);

        // Navigation buttons
        Button customersBtn = new Button("Manage Customers", e -> getUI().ifPresent(ui -> ui.navigate("customers")));
        customersBtn.setWidth("200px");
        
        Button policiesBtn = new Button("Manage Policies", e -> getUI().ifPresent(ui -> ui.navigate("policies")));
        policiesBtn.setWidth("200px");
        
        Button claimsBtn = new Button("Manage Claims", e -> getUI().ifPresent(ui -> ui.navigate("claims")));
        claimsBtn.setWidth("200px");
        
        Button logoutBtn = new Button("Logout", e -> {
            getUI().ifPresent(ui -> {
                ui.getSession().setAttribute("username", null);
                ui.getSession().setAttribute("userRole", null);
                SecurityContextHolder.clearContext();
                ui.navigate("");
            });
        });
        logoutBtn.setWidth("200px");

        // Only show customer management to agents
        if ("AGENT".equals(role)) {
            add(title, roleInfo, customersBtn, policiesBtn, claimsBtn, logoutBtn);
        } else {
            add(title, roleInfo, policiesBtn, claimsBtn, logoutBtn);
        }
    }
}
