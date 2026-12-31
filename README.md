ResQFood – Food Donation and Redistribution System
ResQFood is a web-based application developed as part of the Advanced Object-Oriented Programming (AOOP) project. It aims to reduce food wastage and address food insecurity by connecting food donors, non-governmental organizations (NGOs), and volunteers through a centralized platform.

Individuals, restaurants, and other food providers can offer surplus food, NGOs can request available donations, and volunteers can assist with food collection and delivery. An administrator oversees the platform and its users. The system is designed to make food redistribution more organized, transparent, and efficient.
Features
The project is designed around the following features:
User role	Features
Donor	Register and log in, post surplus food details, view donation requests, and track donation status.
NGO	Register and log in, browse available food donations, submit requests, and track request status.
Volunteer	Register and log in, assist with food pickup and delivery, and track assigned delivery activities.
Admin	Access a separate admin login, manage users, oversee NGO verification, and monitor donation activities.
Key system capabilities
- User registration, authentication, and role-based access.
- Food donation management, including quantity, pickup location, and availability details.
- Donation request management between donors and NGOs.
- NGO verification and administrative monitoring.
- Volunteer-assisted food collection and redistribution.
- Donation and request status tracking.
- Centralized storage of user, donation, NGO, and request information.
Implementation
ResQFood follows a layered architecture that separates the user interface, business logic, and database operations. This makes the application easier to maintain, test, and extend.
Technology stack
Technology	Purpose
Java	Core application development and object-oriented programming.
Spring Boot	Backend development and REST API creation.
Spring Security	Authentication, password protection, and access control.
Spring Data MongoDB	Communication between the Java application and MongoDB.
MongoDB Atlas	Cloud-based NoSQL database for application data.
Apache Maven	Dependency management, compilation, and application builds.
REST APIs / JSON	Communication between the frontend and backend.
Visual Studio Code	Development environment.
System architecture
```mermaid
flowchart TD
    A[Donor / NGO / Volunteer / Admin] --> B[Web User Interface]
    B -->|HTTP / REST API| C[Spring Boot Controllers]
    C --> D[Service Layer]
    D --> E[Repository Layer]
    E --> F[(MongoDB Atlas)]
    G[Authentication and Authorization] -.-> C
```
Backend implementation
The backend is organized into the following logical components:
- Model: Defines application entities such as users, food donations, NGOs, and donation requests.
- Controller: Handles incoming HTTP requests and exposes REST API endpoints.
- Service: Implements business rules, validations, donation workflows, and request processing.
- Repository: Performs database operations using Spring Data MongoDB.
- DTO (Data Transfer Object): Transfers required information between the client and backend, such as registration and login data.
- Security and configuration: Handles password protection, authentication, access control, and application settings.
Frontend implementation
The user interface is intended to provide registration and login pages for donors, NGOs, and volunteers, a separate administrator login, and role-specific dashboards. The frontend communicates with the Spring Boot backend through REST APIs to submit and retrieve application data.
Database implementation
MongoDB Atlas is used to store application data in document-based collections. The main data entities include users, food donations, NGO information, and donation requests. Volunteer assignments and delivery information can also be maintained as part of the delivery workflow.
AOOP concepts applied
Concept	Application in ResQFood
Classes and objects	Represent users, donations, NGOs, and requests as Java objects.
Encapsulation	Organizes entity data and related operations within classes.
Abstraction	Separates business logic and database operations through services and repository interfaces.
Polymorphism	Uses interface-based components and Spring-managed implementations.
Exception handling	Handles invalid requests and application errors.
Collections	Manages groups of users, donations, and requests using Java collections such as List.
Dependency injection	Connects controllers, services, and repositories through the Spring framework.
Food donation workflow
1. A donor registers or logs in and submits details about surplus food.
2. An NGO browses available donations and submits a request.
3. The donor reviews the request and approves it when appropriate.
4. A volunteer assists with collecting and delivering the food to the NGO.
5. The donation status is updated as the workflow progresses.
6. The administrator monitors the platform and manages verification and user activities.
Project Status
The architecture and features above describe the intended ResQFood system. The availability of individual workflows depends on the implementation in the current repository.
