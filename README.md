# Event Ticket Booking System

A full-stack event ticket booking application built with Java, Spring Boot, MySQL, React and JWT authentication. Users can discover upcoming events, search and filter events, book tickets and manage their bookings. Administrators can manage events and available seats.


## Note on Original AI Conversation History

The assessment requests that complete AI conversation histories be maintained in the `prompts/` directory.

During preparation of this submission, I attempted to obtain my original ChatGPT conversation history through the official **Export Data** feature under Settings → Data Controls.

After requesting the export, the interface indicated that processing and delivery could take several days. As the assessment submission deadline did not permit waiting for the export, I prepared this structured AI Development Interaction Log using the project context and development activities available in the current conversation.

This document is intended to transparently record the areas in which AI assistance was used. It is not presented as a complete, unedited transcript of the original conversation.

I have not fabricated or reconstructed missing prompts or responses. The original export can be provided separately if it becomes available and is requested.

**Reason for providing this document:** To maintain transparency about AI assistance while meeting the submission timeline.

## Features

### User
- User registration and login.
- JWT-based authentication.
- Browse upcoming events.
- Search and filter events.
- Book multiple tickets.
- View booking history.
- Cancel eligible bookings.

### Administrator
- Create, update and delete events.
- Add seats to existing events.
- Manage event information.
- Restrict administrative operations to ADMIN users.

### Booking Rules
- Prevent booking more tickets than available seats.
- Prevent booking events that have already started.
- Store the ticket price at the time of booking.
- Allow only the booking owner to cancel.
- Restore seats after successful cancellation.
- Prevent duplicate cancellation.
- Protect event booking history from deletion.

## Technology Stack

**Backend**
- Java 17
- Spring Boot 4
- Spring Data JPA
- Spring Security
- JWT authentication
- Maven
- MySQL

**Frontend**
- React
- Vite
- React Router
- Axios
- Tailwind CSS
- HTML5 and CSS3

## Project Structure

```text
event-ticket-booking-system/
├── src/
│   └── main/
│       ├── java/
│       └── resources/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── context/
│   │   ├── pages/
│   │   └── services/
│   └── package.json
├── prompts/
├── pom.xml
└── README.md
```

## Prerequisites

- Java 17 or later
- MySQL
- Node.js and npm
- Git

## Database Setup

Create the MySQL database:

```sql
CREATE DATABASE event_booking;
```

Configure the following environment variables before starting the backend:

- `DB_PASSWORD`: MySQL password.
- `JWT_SECRET`: Secret key used for JWT signing.

The application uses the database configured in `src/main/resources/application.properties`.

Do not commit passwords, tokens or other secrets.

## Running the Backend

From the project root:

```powershell
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your_long_random_secret_key"
.\mvnw.cmd spring-boot:run
```

Backend runs at:

`http://localhost:8080`

## Running the Frontend

Open another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Frontend runs at:

`http://localhost:5173`

## Demo Admin Credentials

An admin account is pre-created for assessment and testing.

- **Email:** `aashi@gmail.com`
- **Password:** `Aashi#123`
- **Role:** `ADMIN`

Use these credentials to access the Admin Dashboard, create and manage events, and add seats.

Normal users can register through the application's registration page.

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Login |

### Events

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/events` | Get upcoming events |
| GET | `/api/events/search` | Search and filter events |
| POST | `/api/events` | Create an event (ADMIN) |
| PUT | `/api/events/{id}` | Update an event (ADMIN) |
| DELETE | `/api/events/{id}` | Delete an event (ADMIN) |
| POST | `/api/events/{id}/add-seats` | Add seats (ADMIN) |

### Bookings

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/events/{id}/book` | Book tickets |
| GET | `/api/bookings/me` | View personal bookings |
| POST | `/api/bookings/{id}/cancel` | Cancel a booking |

Authenticated endpoints require a JWT Bearer token.

## Testing

Run backend tests:

```powershell
.\mvnw.cmd clean test
```

Run frontend lint:

```powershell
cd frontend
npm run lint
```

Build the frontend:

```powershell
npm run build
```

All backend tests, frontend lint checks and the production build passed during development.


## Screenshots

### Login and Registration
![Screenshot 1](Screenshots/Screenshot%202026-12-13%20155420.png)

### Events and Booking
![Screenshot 2](Screenshots/Screenshot%202026-12-13%20155443.png)

### Booking Management
![Screenshot 3](Screenshots/Screenshot%202026-12-13%20155507.png)

### Admin Dashboard
![Screenshot 4](Screenshots/Screenshot%202026-12-13%20155518.png)


## My AI Usage

AI assistance was used during development as a supporting tool.

**Tool used:** ChatGPT.

**How AI was used:**
- Discussing application architecture and implementation approaches.
- Understanding Spring Boot, Spring Security and JWT integration.
- Debugging backend and frontend errors.
- Reviewing API behavior and test cases.
- Assisting with React component development and frontend lint issues.
- Reviewing documentation and project organization.

**My contribution:**

I worked on the project implementation, configured the development environment and database, integrated the backend and frontend, tested application workflows, reviewed AI-generated suggestions and resolved development issues.

**Reflection:**

AI helped accelerate development and debugging. However, generated suggestions required review and testing. I used application behavior and automated tests to verify the implementation rather than relying only on generated code.

Full AI conversation histories are maintained in the `prompts/` directory, as required by the assessment.

## Author

Aashi 

GitHub: https://github.com/Sainiaashi
