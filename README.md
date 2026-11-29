VisitSecure

Smart Visitor Management System

VisitSecure is an Android-based Smart Visitor Management System designed to simplify and improve visitor registration, visit approval, entry management, and employee attendance tracking.

The system provides separate modules for Visitors, Employees, Administrators, and Security Staff.

Project Overview

The application allows visitors to register, submit visit requests, receive approval, and obtain QR-based visitor passes. Employees can manage visit requests and record attendance. Security staff can scan QR codes to verify visitors and record entry and exit. Administrators can manage organizations, employees, security staff, visitors, visits, and reports.

User Modules

1. Visitor

- Visitor registration and login
- Submit new visit requests
- Select organization and host employee
- View visit request status
- Access approved QR visitor passes
- View visit history and notifications
- Manage visitor profile

2. Employee

- Employee login
- View employee dashboard
- Check in and check out for attendance
- View attendance history
- Approve or reject visitor requests (where permission is granted)
- Manage employee profile

3. Administrator

- Manage organizations
- Add and manage employees
- Manage security staff
- View visitors and visit requests
- Monitor attendance
- View project reports and dashboard information

4. Security Staff

- Security staff login
- Scan visitor QR codes
- Verify approved visitor passes
- Record visitor check-in and check-out
- View visitor entry history
- Monitor visitors currently inside

Technologies Used

- Android Studio
- Java
- XML
- PHP
- MySQL
- JSON
- XAMPP
- Google ML Kit Barcode Scanning
- CameraX

Project Structure

- "app/" – Android application source code and resources
- "backend/" – PHP backend APIs
- "gradle/" – Gradle wrapper configuration
- "README.md" – Project documentation

Backend Setup

1. Install XAMPP.
2. Start Apache and MySQL.
3. Create a MySQL database named "visitsecure_db".
4. Import the project's database structure and required tables.
5. Configure the database connection using "backend/db_connect.example.php" as a reference.
6. Create your local "backend/db_connect.php" file with your own XAMPP credentials.
7. Configure the Android application's API base URL to point to your backend server.
8. Run the Android application using Android Studio.

Project Purpose

The main objective of VisitSecure is to provide a structured digital solution for visitor management, QR-based entry verification, visit approval, and employee attendance management.

Project Status

Developed as an individual academic project for the M.Sc. (CA & IT) programme.

---

Project Name: VisitSecure
Project Type: Android Application
Backend: PHP and MySQL