<<<<<<< HEAD
# SubTrack – Smart Subscription Management System

SubTrack is a comprehensive Java web application for managing recurring subscriptions, monitoring renewal dates, tracking spending by category, and maintaining payment history. Built with Spring Boot, Spring Security, and MySQL, it provides secure user authentication and per-user subscription management.

## Features

### Core Functionality
- **User Authentication**: Secure registration and login with Spring Security 6
- **Dashboard Analytics**: 
  - Total subscriptions count
  - Active subscription plans
  - Monthly equivalent spending
  - Yearly spending projection
  - Upcoming renewals (next 7 days)
  - Category-wise spending breakdown
- **Subscription Management** (CRUD):
  - Add, edit, view, and delete subscriptions
  - Support for multiple billing cycles (monthly, yearly, weekly)
  - Six categories: Entertainment, Education, Software, Shopping, Utilities, and Other
- **Advanced Features**:
  - Search by subscription name or provider
  - Filter by category and status
  - Payment history tracking for each subscription
  - User-specific data isolation (users can only see their own subscriptions)
- **Security**:
  - BCrypt password hashing
  - CSRF protection on all forms
  - Session-based authentication
  - Password validation (8-72 characters, at least one letter and one number)

### User Interface
- Responsive JSP/JSTL interface
- Clean, modern CSS styling
- Mobile-friendly design
- Real-time URL display in console after startup

## Technology Stack

### Backend
- **Java**: 17+ (compatible with Java 21)
- **Spring Boot**: 3.2.5
- **Spring MVC**: DispatcherServlet-based request handling
- **Spring Security**: 6.x with form-based authentication
- **Spring Data JPA**: Repository pattern with Hibernate ORM
- **Database**: MySQL 8.x (with automatic schema generation)

### Frontend
- **JSP & JSTL**: Server-side view rendering
- **HTML5 & CSS3**: Responsive design
- **JavaScript-ready**: Frontend extensibility

### Build & Testing
- **Maven**: Dependency management and build automation
- **JUnit & Spring Test**: Automated testing framework
- **H2 Database**: In-memory database for testing (no MySQL required for tests)

## Architecture

### Application Layers
```
┌─────────────────────────────────────────┐
│          Presentation Layer             │
│  (JSP Views, Controllers, Forms)        │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          Service Layer                  │
│  (Business Logic, Calculations)         │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          Repository Layer               │
│  (Spring Data JPA Repositories)         │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│          Persistence Layer              │
│  (Hibernate ORM, MySQL Database)        │
└─────────────────────────────────────────┘
```

### Key Components
- **Controllers**: Handle HTTP requests and route to services
  - `AuthController`: Registration and login
  - `SubscriptionController`: Subscription CRUD and payment history
- **Services**: Business logic and data processing
  - `UserService`: User management and authentication
  - `SubscriptionService`: Subscription operations with owner validation
- **Repositories**: Data access layer (Spring Data JPA)
  - `UserRepository`: User persistence
  - `SubscriptionRepository`: Subscription persistence with user filtering
  - `PaymentRecordRepository`: Payment history persistence
- **Entities**: JPA models
  - `User`: User account information
  - `Subscription`: Subscription details with Many-to-One relationship to User
  - `PaymentRecord`: Payment history with Many-to-One relationship to Subscription
- **Security**: Authentication and authorization
  - `SecurityConfig`: Spring Security configuration
  - `AppUserDetailsService`: Custom UserDetailsService implementation
  - `AppUserDetails`: UserDetails wrapper for User entity

## Database Setup

### Prerequisites
- MySQL Server 8.x installed and running
- MySQL listening on port 3306 (default)
- A MySQL user account (default: root)

### Database Configuration

SubTrack uses a dedicated database called `subtrack_final_db` that is created automatically on first run. The application uses environment variables for database credentials to keep sensitive information out of source control.

#### Method 1: Using .env file (Recommended for local development)

1. Copy the example environment file:
   ```bash
   cp .env.example .env
   ```

2. Edit `.env` and set your MySQL credentials:
   ```properties
   DB_USERNAME=root
   DB_PASSWORD=your_mysql_password
   ```

3. **Important**: The `.env` file is excluded from Git via `.gitignore` and will never be committed.

#### Method 2: Configure in IntelliJ IDEA

1. Open **Run → Edit Configurations**
2. Select your SubTrack run configuration
3. In the **Environment variables** field, add:
   ```
   DB_USERNAME=root;DB_PASSWORD=your_mysql_password
   ```

#### Method 3: System environment variables

Set environment variables in your operating system:
- **Windows**: System Properties → Environment Variables
- **macOS/Linux**: Add to `~/.bashrc` or `~/.zshrc`:
  ```bash
  export DB_USERNAME=root
  export DB_PASSWORD=your_mysql_password
  ```

### Database Schema

The application uses Hibernate's `ddl-auto=update` mode to automatically create and update tables:
- `users` - User accounts and authentication
- `subscriptions` - Subscription details
- `payment_records` - Payment history

**No manual table creation is required.** Hibernate generates the schema from JPA entity classes.

### Optional: Sample Data

After successfully starting the application once:

1. Register a user account via the web interface
2. Open `sql/sample_data.sql` in MySQL Workbench
3. Update the email in the SQL file to match your registered account
4. Run the script to add demo subscriptions

**Note**: Run sample data only once to avoid duplicates.

## Setup in IntelliJ IDEA

### Step-by-Step Installation

1. **Extract the project**
   - Extract the ZIP file to your preferred location
   - The extracted folder should contain `pom.xml` directly

2. **Open in IntelliJ IDEA**
   - Choose **File → Open**
   - Select the extracted folder (the one containing `pom.xml`)
   - Choose **Open as Project** / **Trust Project**
   - Wait for Maven to import dependencies (requires internet connection)

3. **Configure Project SDK**
   - Go to **File → Project Structure → Project**
   - Set **Project SDK** to Java 17 or newer (Java 21 is compatible)
   - If Maven doesn't sync automatically:
     - Right-click `pom.xml` → **Maven** → **Reload Project**

4. **Start MySQL Server**
   - Ensure MySQL is running on port 3306
   - Note your MySQL root password (or preferred user credentials)

5. **Configure Database Credentials**
   - Choose one of the methods described in the "Database Configuration" section above
   - **Do not edit `application.properties` directly** - use environment variables

6. **Run the Application**
   - Open `src/main/java/com/subtrack/SubTrackApplication.java`
   - Right-click → **Run 'SubTrackApplication'**
   - Wait for the console message:
     ```
     SUBTRACK IS READY
     Application URL: http://localhost:9090
     ```

7. **Access the Application**
   - Open your web browser
   - Navigate to: **http://localhost:9090**
   - You'll be redirected to the login page
   - Click **"Create an account"** to register
   - After registration, sign in to access the dashboard

## Running the Application

### First-Time Setup
1. The application creates the database automatically (`createDatabaseIfNotExist=true`)
2. Hibernate generates all required tables on first startup
3. Register your first user account via the web interface
4. No pre-existing data is required to start using the application

### Default Configuration
- **Port**: 9090 (to avoid conflicts with common port 8080)
- **Context Path**: `/` (root)
- **Login Page**: `http://localhost:9090/login`
- **Dashboard**: `http://localhost:9090/` (after login)

### Environment
- Development mode with SQL logging enabled
- Hibernate DDL auto-update (preserves existing data)
- Session-based authentication
- CSRF protection enabled on all forms

## Testing

### Automated Tests

The project includes automated integration tests that verify authentication and data ownership rules.

**Run all tests:**
```bash
mvn test
```

**Test Configuration:**
- Uses H2 in-memory database (no MySQL required for tests)
- Test configuration: `src/test/resources/application.properties`
- Test suite: `src/test/java/com/subtrack/AuthAndOwnershipTest.java`

**What is tested:**
- User registration and login
- Password validation rules
- Subscription ownership enforcement
- Access control (users cannot view/edit others' subscriptions)
- Payment record isolation

### Manual Testing Checklist

Before deploying or presenting the project, verify these features:

1. **Authentication**
   - [ ] User registration with valid/invalid passwords
   - [ ] User login with correct/incorrect credentials
   - [ ] Logout functionality
   - [ ] Session persistence

2. **Dashboard**
   - [ ] Subscription count displays correctly
   - [ ] Active subscriptions count
   - [ ] Monthly spending calculation
   - [ ] Yearly projection
   - [ ] Upcoming renewals (next 7 days)
   - [ ] Category breakdown chart

3. **Subscription Management**
   - [ ] Add new subscription (all fields)
   - [ ] Edit existing subscription
   - [ ] Delete subscription (with confirmation)
   - [ ] View subscription details

4. **Search and Filter**
   - [ ] Search by name or provider
   - [ ] Filter by category
   - [ ] Filter by status (Active/Inactive)
   - [ ] Combined filters

5. **Payment History**
   - [ ] Add payment record
   - [ ] View payment history for subscription
   - [ ] Payment list displays correctly

6. **Data Isolation**
   - [ ] Users only see their own subscriptions
   - [ ] Cannot access other users' subscription URLs directly

## GitHub Upload Instructions

### Prerequisites
- Ensure all changes are tested locally
- Verify no sensitive information in code
- Database credentials must be in environment variables (not in `application.properties`)

### Step 1: Create GitHub Repository

1. Log in to GitHub
2. Click **"New repository"**
3. Repository name: `SubTrack` (or your preferred name)
4. Choose **Public** or **Private**
5. **Do NOT initialize with README** (the project already has one)
6. Click **"Create repository"**

### Step 2: Initialize and Push

Open a terminal in the project root directory (the folder containing `pom.xml`) and run:

```bash
# Initialize Git repository
git init

# Add all files to staging
git add .

# Create initial commit
git commit -m "Initial commit: SubTrack subscription management system"

# Rename branch to main (if not already)
git branch -M main

# Add GitHub remote (replace YOUR-USERNAME and REPO-NAME)
git remote add origin https://github.com/YOUR-USERNAME/REPO-NAME.git

# Push to GitHub
git push -u origin main
```

**Important Notes:**
- Replace `YOUR-USERNAME` with your GitHub username
- Replace `REPO-NAME` with your repository name
- The `.gitignore` file ensures `.env` and other sensitive files are not committed
- The `application.properties` file uses environment variables only (no hardcoded passwords)

### Step 3: Verify Upload

1. Go to your GitHub repository in the browser
2. Check that the following are present:
   - [x] Source code files
   - [x] `README.md`
   - [x] `pom.xml`
   - [x] `.gitignore`
   - [x] `.env.example`
3. Check that the following are **NOT** present:
   - [ ] `.env` file
   - [ ] `target/` directory
   - [ ] `.idea/` directory
   - [ ] Any files with actual passwords

### Step 4: Repository Settings (Optional)

**Add Topics** (for discoverability):
- `spring-boot`
- `java`
- `mysql`
- `spring-security`
- `subscription-management`
- `spring-mvc`
- `jsp`

**Update Description**:
> Smart subscription management system built with Spring Boot, Spring Security, and MySQL

## Troubleshooting

### Common Issues and Solutions

#### 1. Access Denied for User 'root'
**Error**: `Access denied for user 'root'@'localhost'`

**Solution**: 
- Verify your MySQL password is correct
- Check environment variables are set properly
- In IntelliJ: **Run → Edit Configurations → Environment variables**
- Ensure `DB_PASSWORD` matches your MySQL root password

#### 2. Communications Link Failure
**Error**: `Communications link failure`

**Solution**:
- MySQL Server is not running
- Start MySQL Server and ensure it's listening on port 3306
- **Windows**: Services → MySQL → Start
- **macOS**: System Preferences → MySQL
- **Linux**: `sudo systemctl start mysql`

#### 3. Port 9090 Already in Use
**Error**: `Port 9090 was already in use`

**Solution**:
- Another application is using port 9090
- Change the port in `application.properties`:
  ```properties
  server.port=8080
  ```
- Or set environment variable: `SERVER_PORT=8080`

#### 4. Whitelabel Error Page / 404 on Root
**Error**: 404 error when accessing `http://localhost:9090/`

**Solution**:
- Ensure you opened the folder containing `pom.xml` as a project
- Maven dependencies must be fully loaded
- Right-click `pom.xml` → **Maven** → **Reload Project**
- Check that `src/main/webapp` directory exists and contains JSP files

#### 5. Environment Variables Not Recognized
**Error**: Application starts but cannot connect to database

**Solution for IntelliJ**:
1. **Run → Edit Configurations**
2. Select SubTrack configuration
3. Add environment variables:
   ```
   DB_USERNAME=root;DB_PASSWORD=your_password
   ```
4. Click **Apply** and restart the application

**Solution for .env file** (requires additional setup):
- IntelliJ doesn't load `.env` files by default
- Use the EnvFile plugin or configure environment variables in Run Configuration
- For production, use system environment variables

#### 6. JSP Not Rendering / Downloading Instead
**Error**: Browser downloads `.jsp` file instead of rendering it

**Solution**:
- Verify `tomcat-embed-jasper` dependency is in `pom.xml`
- Check `application.properties` has correct JSP configuration:
  ```properties
  spring.mvc.view.prefix=/WEB-INF/jsp/
  spring.mvc.view.suffix=.jsp
  ```
- Ensure JSP files are in `src/main/webapp/WEB-INF/jsp/`

#### 7. Maven Dependencies Not Downloading
**Error**: Cannot resolve dependencies

**Solution**:
- Check internet connection
- Maven repositories must be accessible
- In IntelliJ: **File → Settings → Build, Execution, Deployment → Build Tools → Maven**
- Try: **Maven → Reload Project**
- Or run in terminal: `mvn clean install`

#### 8. Spring Security Errors
**Error**: `AppUserDetails does not override abstract method isEnabled()`

**Status**: Fixed in current version
- `AppUserDetails` now implements all required methods:
  - `isAccountNonExpired()`
  - `isAccountNonLocked()`
  - `isCredentialsNonExpired()`
  - `isEnabled()`

#### 9. CSRF Token Errors
**Error**: 403 Forbidden on form submission

**Solution**:
- All POST forms must include CSRF token
- Check JSP forms have:
  ```jsp
  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
  ```
- Current version includes CSRF tokens in all forms

#### 10. Database Already Exists from Previous Version
**Note**: This project uses `subtrack_final_db`
- It does not interfere with older `subtrack_db` database
- Both databases can coexist
- To migrate old data: Run `sql/claim_existing_subscriptions.sql` (edit email first)

### Getting Help

If you encounter issues not listed here:
1. Check the IntelliJ console for detailed error messages
2. Verify MySQL Server logs
3. Ensure all dependencies are downloaded (`mvn dependency:tree`)
4. Check Java version: Must be Java 17 or newer
5. Review Spring Boot startup logs for configuration errors

## Project Structure

```
SubTrack/
├── src/
│   ├── main/
│   │   ├── java/com/subtrack/
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java          # Spring Security configuration
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java          # Login/Register endpoints
│   │   │   │   ├── SubscriptionController.java  # Subscription CRUD
│   │   │   │   └── GlobalModelAdvice.java       # Global model attributes
│   │   │   ├── model/
│   │   │   │   ├── User.java                    # User entity
│   │   │   │   ├── Subscription.java            # Subscription entity
│   │   │   │   └── PaymentRecord.java           # Payment history entity
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── SubscriptionRepository.java
│   │   │   │   └── PaymentRecordRepository.java
│   │   │   ├── security/
│   │   │   │   ├── AppUserDetails.java          # UserDetails implementation
│   │   │   │   └── AppUserDetailsService.java   # UserDetailsService
│   │   │   ├── service/
│   │   │   │   ├── UserService.java             # User business logic
│   │   │   │   └── SubscriptionService.java     # Subscription business logic
│   │   │   └── SubTrackApplication.java         # Main Spring Boot application
│   │   ├── resources/
│   │   │   ├── application.properties           # App configuration (no passwords!)
│   │   │   └── static/css/
│   │   │       └── style.css                    # Application styles
│   │   └── webapp/WEB-INF/jsp/
│   │       ├── dashboard.jsp                    # Main dashboard
│   │       ├── login.jsp                        # Login page
│   │       ├── register.jsp                     # Registration page
│   │       ├── subscription-form.jsp            # Add/Edit subscription
│   │       ├── payment-history.jsp              # Payment records
│   │       └── fragments/
│   │           └── user-box.jspf                # User info fragment
│   └── test/
│       ├── java/com/subtrack/
│       │   └── AuthAndOwnershipTest.java        # Integration tests
│       └── resources/
│           └── application.properties           # Test configuration (H2)
├── sql/
│   ├── create_database.sql                      # Database creation (optional)
│   ├── sample_data.sql                          # Demo data
│   └── claim_existing_subscriptions.sql         # Migration script
├── .env.example                                 # Environment variable template
├── .gitignore                                   # Git exclusions
├── pom.xml                                      # Maven configuration
├── README.md                                    # This file
└── START_HERE.txt                               # Quick start guide
```

## Viva Voce Preparation

### Technical Questions & Answers

#### 1. What is SubTrack?
SubTrack is a subscription management system built with Spring Boot. It allows users to track recurring services, categorize them, monitor renewal dates, and maintain payment history. Each user has secure, isolated access to only their own subscription data.

#### 2. Explain the application flow
When a user interacts with the application:
1. Browser sends HTTP request to the application
2. Spring MVC's **DispatcherServlet** (front controller) receives the request
3. DispatcherServlet routes to appropriate **Controller** method
4. Controller calls **Service layer** for business logic
5. Service uses **Repository** (Spring Data JPA) for data access
6. **Hibernate** (JPA implementation) executes SQL against MySQL
7. Data flows back through the layers
8. Controller adds data to Model and returns JSP view name
9. ViewResolver locates the JSP template
10. JSP renders HTML with JSTL, which is sent to the browser

#### 3. What is Spring MVC?
Spring MVC is a Model-View-Controller web framework within Spring. The **Model** carries data, the **View** (JSP) displays it, and the **Controller** handles HTTP requests and coordinates between them. It follows the front controller pattern with DispatcherServlet.

#### 4. Where are Servlets used in this project?
Spring MVC uses **DispatcherServlet** as its front controller. It's a servlet that:
- Receives all HTTP requests at the application entry point
- Delegates to appropriate controller handlers
- Manages the request-response lifecycle
- Integrates with Spring's dependency injection

#### 5. What is JSP?
JSP (JavaServer Pages) is a server-side view technology that generates dynamic HTML. JSP files contain:
- HTML markup for structure
- **JSTL (JSP Standard Tag Library)** for logic (`<c:forEach>`, `<c:if>`)
- EL (Expression Language) to access model data (`${subscription.name}`)

In SubTrack, JSPs display dashboard metrics, subscription lists, forms, and payment records.

#### 6. What is JPA?
JPA (Java Persistence API) is the Java specification for object-relational mapping (ORM). It defines:
- How Java objects map to database tables
- Repository patterns for data access
- Entity lifecycle management
- Query languages (JPQL)

SubTrack entities (`User`, `Subscription`, `PaymentRecord`) are JPA entities with annotations like `@Entity`, `@Id`, `@ManyToOne`.

#### 7. What is Hibernate?
Hibernate is the **JPA implementation** used by Spring Boot. It:
- Translates Java objects to SQL automatically
- Manages database connections via connection pooling
- Generates CREATE TABLE statements from entity classes
- Handles relationships (`@ManyToOne`, `@OneToMany`)
- Optimizes queries with caching and lazy loading

#### 8. Why is there a Service layer?
The Service layer separates business logic from web concerns:
- **Controllers** handle HTTP requests, validation, and response formatting
- **Services** contain business rules: calculating monthly spending, enforcing ownership, coordinating multiple repository calls
- This separation enables:
  - Code reuse (same service method from different controllers)
  - Easier testing (mock services without HTTP)
  - Transaction management (`@Transactional`)
  - Single Responsibility Principle

#### 9. Explain the relationship between Subscription and PaymentRecord
- **Relationship**: One-to-Many (Subscription → PaymentRecord)
- Each `Subscription` can have multiple `PaymentRecord` entries
- Each `PaymentRecord` belongs to exactly one `Subscription`
- Implemented with:
  - `@ManyToOne` in `PaymentRecord.java` pointing to `subscription_id` foreign key
  - `@OneToMany(mappedBy="subscription", cascade=CascadeType.ALL)` in `Subscription.java`
- Cascade delete: When a subscription is deleted, all its payment records are automatically deleted

#### 10. How is monthly spending calculated?
The calculation in `SubscriptionService` converts all billing cycles to monthly equivalents:
```java
monthly:  amount × 1
yearly:   amount / 12
weekly:   amount × 4.33 (approximate weeks per month)
```
Only **active** subscriptions are included in the total. The dashboard displays this sum and projects yearly spending by multiplying by 12.

#### 11. How are upcoming renewals found?
The service filters subscriptions where:
- Status is **"Active"**
- `nextBillingDate` is between **today** and **today + 7 days**

Using Java's `LocalDate` API for date comparison.

#### 12. Does the payment history process real payments?
No. SubTrack is a **tracking and record-keeping** application:
- Users manually enter payment information after they've paid
- No integration with payment gateways (Stripe, PayPal, etc.)
- No credit card processing or financial transactions
- It's a personal finance management tool, not a billing system

#### 13. How does authentication work?
SubTrack uses **Spring Security 6**:
- Passwords hashed with **BCrypt** (never stored in plain text)
- Form-based login at `/login`
- Session-based authentication (cookies)
- Registration at `/register` with password validation
- CSRF protection on all state-changing operations

#### 14. How is data isolation enforced?
Every subscription and payment record is tied to a user:
- `Subscription` has `@ManyToOne User` relationship
- All repository methods filter by `user_id`:
  ```java
  findByIdAndUser_Id(Long id, Long userId)
  ```
- Controllers obtain `userId` from the authenticated session
- Users cannot access others' data even with direct URL manipulation
- Automated tests verify this in `AuthAndOwnershipTest.java`

#### 15. What are the main security features?
1. **Authentication**: Email/password login with Spring Security
2. **Authorization**: Per-user data isolation, authenticated-only pages
3. **Password Security**: BCrypt hashing, validation rules
4. **CSRF Protection**: Tokens in all POST forms
5. **SQL Injection Prevention**: JPA parameterized queries
6. **XSS Prevention**: JSTL auto-escapes output
7. **Session Management**: Secure session cookies, logout invalidation

### Demonstration Checklist

Before your viva, test these features:
- [ ] User registration with valid/invalid passwords
- [ ] Login and logout
- [ ] Dashboard displays correct metrics
- [ ] Add/edit/delete subscription
- [ ] Search and filter functionality
- [ ] Add payment record
- [ ] View payment history
- [ ] Upcoming renewals section
- [ ] Data isolation (create two users, verify separation)

### Important Files to Understand

| File | Purpose |
|------|---------|
| `SecurityConfig.java` | Configures Spring Security, login rules |
| `SubscriptionController.java` | Handles all subscription HTTP requests |
| `SubscriptionService.java` | Business logic, calculations, ownership checks |
| `Subscription.java` | JPA entity, database mapping |
| `SubscriptionRepository.java` | Data access interface |
| `dashboard.jsp` | Main view with metrics and charts |
| `application.properties` | Database and Spring Boot configuration |

## Security & Privacy

### Data Protection
- **Passwords**: BCrypt hashed with salt (never plain text)
- **Database Credentials**: Environment variables only (not in source code)
- **Session Security**: HTTP-only session cookies
- **User Isolation**: Database-level ownership enforcement

### Environment Variables
This project uses environment variables for sensitive configuration:
- `DB_USERNAME`: MySQL username
- `DB_PASSWORD`: MySQL password

**Never commit these values to version control.**

### Deployment Considerations
For production deployment:
1. Use strong MySQL passwords
2. Enable HTTPS/SSL
3. Configure proper session timeout
4. Use connection pooling with appropriate limits
5. Enable SQL query logging only in development
6. Set `spring.jpa.show-sql=false` in production
7. Use environment-specific profiles (`application-prod.properties`)

## Contributing

This is a final-year academic project. For educational purposes:
- Follow existing code patterns and style
- Maintain separation of concerns (Controller → Service → Repository)
- Write tests for new features
- Update documentation for significant changes

## License

This project is created for educational purposes as a final-year portfolio project.

## Author

**Your Name** - Final Year Project
**Institution**: [Your College/University]
**Year**: 2024

## Acknowledgments

- Spring Boot and Spring Security documentation
- MySQL and Hibernate ORM communities
- JSP and JSTL references
- Stack Overflow community for troubleshooting guidance

---

## Contact & Support

For questions or issues related to this project:
- **GitHub Issues**: Use the Issues tab on GitHub
- **Email**: [Your email - optional]

---

**Last Updated**: January 2024  
**Version**: 1.0.0  
**Status**: Production Ready ✅
=======
# SubTrack
Subscription Management System using Spring Boot, Spring MVC, JSP, JPA and MySQL.
>>>>>>> 0065023d4961223120db1fbbc638278e9eb2eaf5
