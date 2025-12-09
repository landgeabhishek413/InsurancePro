# Role-Based Security Implementation - COMPLETE

## Changes Made

### 1. User Entity Enhancement (`User.java`)
- Added `username` field (unique login identifier)
- Added `password` field (encrypted with BCrypt)
- Added `role` field (enum: AGENT or CUSTOMER)
- Updated getters/setters for new fields

### 2. UserRole Enum (`UserRole.java`)
- Two roles defined:
  - `AGENT`: Can manage customers, policies, and claims
  - `CUSTOMER`: Can view own policies and file claims

### 3. Spring Security Configuration (`SecurityConfig.java`)
- BCryptPasswordEncoder bean for password encryption
- AuthenticationManager configured with UserDetailsService
- SecurityFilterChain with role-based endpoint protection:
  - `/login`, `/register` - Public access
  - `/customers/**` - AGENT only
  - `/policies/**` - AGENT and CUSTOMER
  - `/claims/**` - AGENT and CUSTOMER
  - All other endpoints - Authenticated users only
- Form login configured with custom login page
- Logout functionality enabled

### 4. Custom UserDetailsService (`CustomUserDetailsService.java`)
- Loads users by username from database
- Maps UserRole to Spring Security authorities (ROLE_AGENT, ROLE_CUSTOMER)

### 5. LoginView (`LoginView.java`)
- Public login/registration page
- Username, password, and role selection fields
- Login validation with password matching
- New user registration with BCrypt password encoding
- Redirects to dashboard on successful login

### 6. DashboardView (`DashboardView.java`)
- Main landing page after authentication
- Displays username and role
- Role-based navigation:
  - AGENT: Can access Customers, Policies, Claims
  - CUSTOMER: Can access Policies, Claims only
- Logout button

### 7. UserRepository & UserService Enhancement
- Added `findByUsername(String username)` method
- UserService exposes findByUsername for LoginView

### 8. Dependencies Added (pom.xml)
- `spring-boot-starter-security`: Core Spring Security framework
- `spring-security-crypto`: BCrypt password encoding

### 9. Application Configuration (application.properties)
- H2 in-memory database configured
- Security logging enabled for debugging
- JPA/Hibernate auto-schema generation enabled

## Database Schema
The `users` table will have these columns:
- `id` (BIGINT, primary key)
- `name` (VARCHAR)
- `email` (VARCHAR)
- `username` (VARCHAR, unique)
- `password` (VARCHAR, encrypted)
- `role` (VARCHAR, AGENT or CUSTOMER)

## How to Use

### 1. Start the Application
```bash
mvn spring-boot:run
```

### 2. Access the Application
- Navigate to: `http://localhost:8080/login`

### 3. Register a New User
- Click "Register New User"
- Enter username, password, and select role (AGENT or CUSTOMER)
- Click Register

### 4. Login
- Enter username and password
- Select your role
- Click Login
- You'll be redirected to the dashboard

### 5. Role-Based Access
- **AGENT**: Can manage customers, policies, and claims
- **CUSTOMER**: Can view policies and file claims

## Security Features
✅ Password encryption with BCrypt
✅ Role-based access control (RBAC)
✅ Session management
✅ CSRF protection disabled (for API use)
✅ Form-based authentication
✅ Logout functionality

## Test Credentials
After first run, you can register users with any username/password combination and select their role.
