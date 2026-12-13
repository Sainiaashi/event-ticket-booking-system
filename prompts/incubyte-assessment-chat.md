# AI Development Interaction Log
## Incubyte Software Craftsperson Assessment — Event Ticket Booking System

**Developer:** Aashi Saini  
**Project:** Event Ticket Booking System  
**Repository:** https://github.com/Sainiaashi/event-ticket-booking-system  
**Backend:** Java 17, Spring Boot 4, MySQL  
**Frontend:** React, Vite, JavaScript  
**AI Assistant:** ChatGPT (OpenAI)

---
## Note on Original AI Conversation History

The assessment requests that complete AI conversation histories be maintained in the `prompts/` directory.

During preparation of this submission, I attempted to obtain my original ChatGPT conversation history through the official **Export Data** feature under Settings → Data Controls.

After requesting the export, the interface indicated that processing and delivery could take several days. As the assessment submission deadline did not permit waiting for the export, I prepared this structured AI Development Interaction Log using the project context and development activities available in the current conversation.

This document is intended to transparently record the areas in which AI assistance was used. It is not presented as a complete, unedited transcript of the original conversation.

I have not fabricated or reconstructed missing prompts or responses. The original export can be provided separately if it becomes available and is requested.

**Reason for providing this document:** To maintain transparency about AI assistance while meeting the submission timeline.

## 1. Purpose of This Document

This document describes how AI assistance was used during the development of the Event Ticket Booking System for the Incubyte Software Craftsperson Assessment.

AI was used as a development assistant for technical discussions, understanding requirements, exploring implementation approaches, debugging, test planning, frontend development guidance, and documentation.

The developer remained responsible for implementation decisions, reviewing generated suggestions, running the application, testing functionality, and validating the final result.

**Transparency note:** This document is a structured development interaction log prepared from the available project conversation context. It is not a verbatim export of the original ChatGPT conversation. The interaction descriptions below summarize the work and should not be interpreted as exact original prompts or responses.

---

## 2. Project Development Timeline

### Phase 1 — Understanding the Assessment

**Objective:** Understand the TDD Kata requirements and plan the Event Ticket Booking System.

Topics discussed:
- Understanding the functional and technical requirements.
- Identifying user and administrator roles.
- Understanding authentication and authorization requirements.
- Planning event management and ticket booking functionality.
- Identifying booking validation and cancellation rules.
- Understanding the requirement for persistent database storage.
- Planning the frontend and backend responsibilities.

**AI assistance:**
- Explained requirements and helped break the assessment into manageable development tasks.
- Discussed implementation options and potential edge cases.
- Helped identify important business rules before implementation.

**Developer involvement:**
- Reviewed the requirements.
- Selected Java and Spring Boot for the backend.
- Selected MySQL for persistent storage.
- Decided to use React for the frontend.

### Phase 2 — Backend Project Setup and Architecture

**Objective:** Establish the backend application using Java 17 and Spring Boot.

Topics discussed:
- Spring Boot project structure.
- Maven configuration and dependencies.
- Entity, repository, service, controller and DTO responsibilities.
- MySQL database configuration.
- Application properties and environment variables.
- REST API design.

**AI assistance:**
- Provided guidance on organizing the application into layers.
- Explained the responsibilities of different Spring components.
- Helped troubleshoot configuration and dependency issues.

**Developer involvement:**
- Created and configured the Spring Boot project.
- Set up the MySQL database.
- Implemented the backend structure.

### Phase 3 — Authentication and Authorization

**Objective:** Implement secure user registration, login and role-based access.

Topics discussed:
- User registration and login APIs.
- Password hashing.
- JWT token generation and validation.
- Spring Security configuration.
- Authentication filters.
- USER and ADMIN roles.
- Securing protected endpoints.

**AI assistance:**
- Explained JWT authentication flow.
- Helped investigate security configuration issues.
- Assisted with identifying authentication and authorization test cases.

**Developer involvement:**
- Integrated authentication into the backend.
- Configured protected routes and role-based access.
- Tested registration, login and authenticated API requests.

### Phase 4 — Event Management

**Objective:** Implement event creation, retrieval, searching and administration.

Topics discussed:
- Event entity and database structure.
- Unique event codes.
- Event creation and validation.
- Upcoming event retrieval.
- Search and filtering.
- Event updates and deletion.
- Adding seats to existing events.
- Preventing deletion when booking history exists.

**AI assistance:**
- Discussed REST API design and validation.
- Helped reason about event-related business rules.
- Suggested test scenarios for invalid requests and authorization failures.

**Developer involvement:**
- Implemented event entities, repositories, services and controllers.
- Connected the APIs to MySQL.
- Tested the event management functionality.

### Phase 5 — Ticket Booking and Cancellation

**Objective:** Implement reliable booking operations and maintain seat availability.

Topics discussed:
- Booking tickets for an event.
- Validating ticket quantities.
- Checking event dates and available seats.
- Preventing invalid booking operations.
- Maintaining the total price at booking time.
- Booking history.
- Booking ownership verification.
- Cancellation eligibility.
- Restoring seats after cancellation.
- Preventing duplicate cancellations.
- Handling event deletion when booking records exist.

**AI assistance:**
- Helped analyze booking business rules and edge cases.
- Discussed database consistency and transaction-related concerns.
- Assisted with planning tests for booking and cancellation scenarios.

**Developer involvement:**
- Implemented booking and cancellation services.
- Integrated booking history endpoints.
- Tested seat updates, booking ownership and cancellation behavior.

### Phase 6 — Backend Testing and Debugging

**Objective:** Validate backend functionality and identify implementation defects.

Topics discussed:
- Unit and integration testing.
- Authentication test cases.
- Event management test cases.
- Booking and cancellation test cases.
- Validation and error handling.
- Debugging failed tests and application configuration.

**AI assistance:**
- Helped interpret errors and test failures.
- Suggested additional edge cases.
- Explained testing approaches and debugging steps.

**Developer involvement:**
- Executed Maven tests.
- Reviewed failures and applied corrections.
- Re-ran the test suite to verify the changes.

**Reported result:** The backend test suite passed during development.

### Phase 7 — React Frontend Development

**Objective:** Build a frontend that communicates with the Spring Boot REST APIs.

Topics discussed:
- React and Vite project setup.
- Authentication context.
- Login and registration pages.
- Protected routes.
- API integration using Axios.
- JWT token handling.
- Event listing and searching.
- Ticket booking interface.
- My Bookings page.
- Booking cancellation.
- Administrator dashboard.
- Responsive styling and frontend build configuration.

**AI assistance:**
- Provided implementation guidance for React components and API integration.
- Helped troubleshoot frontend configuration and integration issues.
- Assisted with debugging frontend lint and build problems.

**Developer involvement:**
- Built and integrated the frontend.
- Connected React pages to backend endpoints.
- Tested user and administrator workflows.

**Reported result:** The frontend production build succeeded and ESLint checks passed.

### Phase 8 — Integration and Functional Verification

**Objective:** Verify the complete application across the frontend, backend and database.

Areas checked:
- User registration and login.
- Authenticated event access.
- Event searching and filtering.
- Ticket booking.
- Booking history.
- Booking cancellation.
- Seat restoration.
- Administrator event management.
- Adding seats.
- Updating and deleting events.

The developer reported that the primary user and administrator workflows were working.

### Phase 9 — Documentation and Submission Preparation

**Objective:** Prepare the project for assessment submission.

Topics discussed:
- README structure and setup instructions.
- Database configuration instructions.
- API documentation.
- Test execution instructions.
- AI usage disclosure.
- Git commit history and AI co-author attribution.
- Screenshots and submission evidence.
- GitHub repository verification.
- Git bundle creation and verification.

**AI assistance:**
- Helped organize documentation requirements.
- Explained how to preserve AI interaction records.
- Provided guidance for final Git and submission checks.

**Developer involvement:**
- Created the README.
- Created the prompts directory.
- Published the repository to GitHub.
- Prepared the remaining assessment evidence.

---

## 3. AI Tools and Their Usage

| Tool | Purpose |
|---|---|
| ChatGPT | Requirement analysis, architecture discussions, debugging, implementation guidance, test planning and documentation |

AI assistance was used as a supporting development resource. Suggestions were reviewed and tested rather than treated as automatically correct.

---

## 4. Developer Responsibility

The developer was responsible for:

- Understanding and interpreting the assessment requirements.
- Selecting the technology stack.
- Creating and configuring the project.
- Implementing and integrating application functionality.
- Reviewing AI-generated suggestions.
- Running backend tests and frontend checks.
- Testing application workflows.
- Managing the Git repository and preparing the submission.

---

## 5. Reflection on AI-Assisted Development

Using AI during this project helped accelerate technical research, troubleshoot implementation problems and explore testing scenarios.

However, AI suggestions still required review and validation. In particular, authentication, authorization, booking rules, seat availability and cancellation behavior needed careful testing because mistakes in these areas could affect application correctness.

The development process reinforced the importance of understanding the code, validating assumptions, writing tests and taking responsibility for implementation decisions.

---

## 6. Repository Information

**GitHub Repository:**  
https://github.com/Sainiaashi/event-ticket-booking-system

**Project Technology Stack:**
- Java 17
- Spring Boot 4
- Spring Security
- JWT
- Spring Data JPA
- MySQL
- React
- Vite
- Axios
- Tailwind CSS
- Maven

---

## 7. Record Authenticity and Scope

This document is a structured summary of the AI-assisted development activities reflected in the available conversation context.

It is not the original, complete ChatGPT message history. Exact original prompts and responses have not been reconstructed or fabricated.

If a complete unedited AI conversation is required by the assessment, this document should be accompanied by the original conversation export or another accepted record of the complete interaction.
