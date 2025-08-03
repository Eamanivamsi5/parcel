# Courier Management System

A comprehensive web application for managing courier and parcel delivery services, built with Angular 19.2.0 frontend and Spring Boot backend.

## Features

### Customer Features
- Self-registration with comprehensive profile information
- Secure login with auto-generated customer ID
- Parcel booking with cost calculation
- Real-time tracking of shipments
- Payment processing with multiple validation layers
- Invoice generation and download
- Booking history with filtering and pagination
- Booking cancellation for eligible parcels
- Feedback system for delivered parcels

### Officer Features
- Secure login with officer credentials
- Book parcels on behalf of customers
- Comprehensive booking management
- Status updates for all delivery stages
- Pickup and delivery time scheduling
- View all customer bookings with advanced filtering
- Feedback monitoring across all deliveries
- Office payment processing

### System Features
- JWT-based authentication and authorization
- Password encryption using BCrypt
- Responsive, modern UI with colorful design
- Real-time cost calculation based on weight, delivery type, and packing
- Comprehensive tracking system
- Export functionality for reports (PDF/Excel)
- Pagination for large datasets
- Input validation and error handling

## Technology Stack

### Backend
- **Java 21** - Programming language
- **Spring Boot 3.5.4** - Main framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database operations
- **H2 Database** - Development database (MySQL for production)
- **JWT** - Token-based authentication
- **BCrypt** - Password encryption
- **Gradle** - Build tool

### Frontend
- **Angular 19.2.0** - Frontend framework
- **TypeScript** - Programming language
- **SCSS** - Styling
- **RxJS** - Reactive programming
- **Inter Font** - Typography
- **Font Awesome** - Icons

## Project Structure

```
courier-app/
├── backend/                          # Spring Boot application
│   ├── src/main/java/com/courier/backend/
│   │   ├── entity/                   # JPA entities
│   │   │   ├── User.java
│   │   │   ├── Booking.java
│   │   │   ├── Payment.java
│   │   │   └── Feedback.java
│   │   ├── repository/               # Data access layer
│   │   │   ├── UserRepository.java
│   │   │   ├── BookingRepository.java
│   │   │   ├── PaymentRepository.java
│   │   │   └── FeedbackRepository.java
│   │   ├── service/                  # Business logic
│   │   │   ├── UserService.java
│   │   │   ├── BookingService.java
│   │   │   ├── PaymentService.java
│   │   │   └── FeedbackService.java
│   │   ├── controller/               # REST endpoints
│   │   │   ├── AuthController.java
│   │   │   ├── BookingController.java
│   │   │   ├── PaymentController.java
│   │   │   └── FeedbackController.java
│   │   ├── dto/                      # Data transfer objects
│   │   │   ├── UserRegistrationDto.java
│   │   │   ├── LoginDto.java
│   │   │   ├── BookingDto.java
│   │   │   ├── PaymentDto.java
│   │   │   └── ApiResponse.java
│   │   ├── security/                 # Security configuration
│   │   │   └── JwtUtil.java
│   │   └── config/                   # Configuration classes
│   │       └── SecurityConfig.java
│   ├── src/main/resources/
│   │   └── application.properties    # Application configuration
│   └── build.gradle                  # Build configuration
└── frontend/                         # Angular application
    ├── src/
    │   ├── app/
    │   │   ├── components/           # Angular components
    │   │   │   ├── auth/             # Authentication components
    │   │   │   ├── customer/         # Customer dashboard & features
    │   │   │   ├── officer/          # Officer dashboard & features
    │   │   │   └── shared/           # Shared components
    │   │   ├── services/             # Angular services
    │   │   │   ├── auth.service.ts
    │   │   │   ├── booking.service.ts
    │   │   │   ├── payment.service.ts
    │   │   │   └── feedback.service.ts
    │   │   ├── models/               # TypeScript interfaces
    │   │   │   ├── user.model.ts
    │   │   │   ├── booking.model.ts
    │   │   │   └── payment.model.ts
    │   │   ├── guards/               # Route guards
    │   │   │   └── auth.guard.ts
    │   │   ├── app.component.ts      # Root component
    │   │   └── app.routes.ts         # Routing configuration
    │   ├── styles.scss               # Global styles
    │   ├── index.html               # Main HTML file
    │   └── main.ts                  # Application bootstrap
    ├── package.json                 # Dependencies
    ├── angular.json                 # Angular configuration
    └── tsconfig.json               # TypeScript configuration
```

## Installation and Setup

### Prerequisites
- Java 21 or higher
- Node.js 18+ and npm
- Git

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd courier-app/backend
   ```

2. **Build and run the application**
   ```bash
   ./gradlew bootRun
   ```

3. **Access H2 Console (Development)**
   - URL: http://localhost:8080/h2-console
   - JDBC URL: jdbc:h2:mem:testdb
   - Username: sa
   - Password: password

### Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd ../frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Start development server**
   ```bash
   npm start
   ```

4. **Access the application**
   - URL: http://localhost:4200

## API Documentation

### Authentication Endpoints
- `POST /api/auth/register` - Customer registration
- `POST /api/auth/login` - User login
- `POST /api/auth/create-officer` - Create officer account

### Booking Endpoints
- `POST /api/bookings/customer/{customerId}` - Create customer booking
- `POST /api/bookings/officer/{customerId}` - Create officer booking
- `GET /api/bookings/{bookingId}` - Get booking details
- `GET /api/bookings/customer/{customerId}` - Get customer bookings
- `GET /api/bookings/all` - Get all bookings (with pagination)
- `PUT /api/bookings/{bookingId}/status` - Update booking status
- `PUT /api/bookings/{bookingId}/pickup-dropoff` - Update pickup/dropoff times
- `DELETE /api/bookings/{bookingId}/customer/{customerId}` - Cancel customer booking
- `DELETE /api/bookings/{bookingId}/officer` - Cancel officer booking

### Payment Endpoints
- `POST /api/payments/process` - Process payment
- `GET /api/payments/invoice/{bookingId}` - Get invoice
- `POST /api/payments/office-payment/{bookingId}` - Mark office payment complete

### Feedback Endpoints
- `POST /api/feedback/add` - Add feedback
- `GET /api/feedback/customer/{customerId}` - Get customer feedbacks
- `GET /api/feedback/all` - Get all feedbacks
- `GET /api/feedback/booking/{bookingId}` - Get booking feedbacks

## Cost Calculation Formula

### Customer Booking
```
Service Cost = (Base Rate + Weight Charge + Delivery Charge + Packing Charge) × (1 + Tax Rate)
```

### Officer Booking
```
Service Cost = (Base Rate + Weight Charge + Delivery Charge + Packing Charge + Admin Fee) × (1 + Tax Rate)
```

### Rate Structure
- **Base Rate**: ₹50
- **Weight Charge**: ₹0.02 per gram
- **Delivery Charges**:
  - Standard: ₹30
  - Express: ₹80
  - Same Day: ₹150
- **Packing Charges**:
  - Basic: ₹10
  - Premium: ₹30
- **Admin Fee**: ₹50 (officer bookings only)
- **Tax Rate**: 5%

## User Roles and Permissions

### Customer
- Register and manage profile
- Create and manage bookings
- Make payments
- Track shipments
- View booking history
- Cancel eligible bookings
- Provide feedback on delivered parcels

### Officer
- Login with officer credentials
- Create bookings for any customer
- Manage all booking statuses
- Update pickup and delivery schedules
- Process office payments
- View all customer bookings
- Monitor feedback across all deliveries
- Cancel any eligible booking

## Security Features

- **Password Encryption**: BCrypt hashing algorithm
- **JWT Authentication**: Secure token-based authentication
- **Role-based Authorization**: Customer and Officer role separation
- **Input Validation**: Comprehensive validation on both frontend and backend
- **CORS Configuration**: Secure cross-origin resource sharing
- **SQL Injection Prevention**: JPA parameterized queries

## Development Features

- **Hot Reload**: Both frontend and backend support hot reload
- **Database Console**: H2 console for development database access
- **Error Handling**: Comprehensive error handling with user-friendly messages
- **Logging**: Detailed logging for debugging and monitoring
- **Responsive Design**: Mobile-first approach with responsive breakpoints

## Production Deployment

### Database Configuration
Update `application.properties` to use MySQL:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/courier_db
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
```

### Frontend Build
```bash
cd frontend
npm run build
```

The built files will be in `dist/courier-frontend/` directory.

## Default Test Accounts

### Officer Account
After starting the application, create an officer account using:
```bash
curl -X POST "http://localhost:8080/api/auth/create-officer" \
  -d "email=officer@courier.com&name=Test Officer&mobile=9876543210&countryCode=+91&address=Test Address"
```
- Customer ID: (auto-generated)
- Password: Officer@123

## Key Features Implemented

1. **User Registration & Authentication** ✅
2. **Role-based Dashboards** ✅
3. **Booking Management** ✅
4. **Payment Processing** ✅
5. **Tracking System** ✅
6. **Status Management** ✅
7. **Feedback System** ✅
8. **Invoice Generation** ✅
9. **Responsive Design** ✅
10. **Security Implementation** ✅

## Support

For support and questions, please refer to the source code documentation or create an issue in the repository.

## License

This project is developed for educational and demonstration purposes.