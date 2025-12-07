# Gym Buddies - Admin & User Portal

## Overview

Gym Buddies is a full-stack gym management application built with Java Spring Boot and PostgreSQL, designed to manage gym members, machines, bookings, activities, and membership plans. It features both user dashboards and an admin panel with analytics and activity tracking.

## Features

### User Features

* User registration and login.
* View available machines in real-time with status (FREE/BOOKED).
* Book 1-hour gym slots.
* Log workouts including sets, reps, weight, and notes.
* View personal activity history with timestamps.

### Admin Features

* Admin login and management panel.
* View all users and their memberships.
* Create new memberships for users with different plan durations.
* Membership analytics showing total members and plan distribution.
* Activity history insights for each user.

### Data and Seed

* 1 Admin user (`Shreya Admin`).
* 1 explicit active member (`Mayoos`) for demonstration.
* 50 synthetic users (`FitUser001` to `FitUser050`).
* Pre-populated activities: each user has 3–6 activities + 200 additional random activities to simulate a busy gym.
* 5 machines: Treadmill, Bench Press, Leg Press, Lat Pulldown, Stationary Bike.

### Membership Plans

* 1 Month
* 3 Months
* 6 Months
* 12 Months

### Admin Panel Analytics

* Total members count.
* Membership distribution by plan duration.
* List of active members with their membership details.

## Project Structure

```
gym-buddies/
├── Dockerfile
├── README.md
├── docker-compose.yml
├── pom.xml
├── scripts
│   ├── create-schema.sql
│   ├── init-db.sql
│   └── populate-synthetic-data.sql
├── src
│   └── main
│       ├── java
│       │   └── com
│       │       └── gymbuddies
│       │           ├── Application.java
│       │           ├── config
│       │           │   ├── AdminSeeder.java
│       │           │   ├── JwtFilter.java
│       │           │   ├── JwtUtil.java
│       │           │   └── SecurityConfig.java
│       │           ├── controller
│       │           │   ├── ActivityController.java
│       │           │   ├── AdminController.java
│       │           │   ├── AuthController.java
│       │           │   ├── BookingController.java
│       │           │   ├── MachineController.java
│       │           │   └── UserController.java
│       │           ├── dto
│       │           │   ├── ActivityDto.java
│       │           │   ├── BookingRequest.java
│       │           │   ├── LoginRequest.java
│       │           │   ├── LoginResponse.java
│       │           │   ├── MembershipSummary.java
│       │           │   └── RegisterRequest.java
│       │           ├── entity
│       │           │   ├── Activity.java
│       │           │   ├── Booking.java
│       │           │   ├── Machine.java
│       │           │   ├── Membership.java
│       │           │   └── User.java
│       │           ├── repository
│       │           │   ├── ActivityRepository.java
│       │           │   ├── BookingRepository.java
│       │           │   ├── MachineRepository.java
│       │           │   ├── MembershipRepository.java
│       │           │   └── UserRepository.java
│       │           └── service
│       │               ├── ActivityService.java
│       │               ├── BookingService.java
│       │               ├── MachineService.java
│       │               ├── MembershipService.java
│       │               └── UserService.java
│       └── resources
│           ├── application.yml
│           ├── static
│           │   ├── admin.html
│           │   ├── admin.js
│           │   ├── auth.js
│           │   ├── dashboard.html
│           │   ├── dashboard.js
│           │   ├── index.html
│           │   ├── login.html
│           │   ├── register.html
│           │   └── style.css
│           └── templates
```

## Setup Instructions

### Prerequisites

* Java 17+
* Maven 3.6+
* PostgreSQL 12+
* Docker (optional, for containerized setup)

### Database Setup

1. Create a PostgreSQL database `gymbuddies`.
2. Run schema creation script:

```bash
psql -U <username> -d gymbuddies -f scripts/create-schema.sql
```

3. Populate seed data:

```bash
psql -U <username> -d gymbuddies -f scripts/populate-synthetic-data.sql
```

### Running the Application

* Using Maven:

```bash
mvn clean spring-boot:run
```

* Access:

  * User portal: `http://localhost:8080/index.html`
  * Admin portal: `http://localhost:8080/admin.html`

### Docker Setup (Optional)

1. Build and run:

```bash
docker-compose up --build
```

2. Access application on `http://localhost:8080`

## UI Screenshots (Representative)

### Login Page

* Email and password fields
* Login button
* Link to register

### User Dashboard

* List of machines and current status
* Book gym slots
* Log activities
* View activity history

### Admin Panel

* View active members
* Membership creation form
* Membership analytics
* Top users by activity

## Technologies

* Java 17 + Spring Boot
* PostgreSQL
* HTML/CSS/JS for frontend
* Docker (optional)
* Maven build system

## Notes

* Passwords are stored using bcrypt hashing.
* Activities are randomized but follow realistic gym patterns.
* Admin panel can manage memberships, users, and view analytics.
* Designed for demonstration with synthetic data but can be extended for production.
