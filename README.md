# AdmitFlow

AdmitFlow is an admission management system being developed for Mercy Hills College of Nursing to streamline student applications, eligibility verification and admission workflows.

## Technology Stack

### Backend
- Java 21
- Spring Boot 3.5.8
- Maven
- Spring Boot Actuator
- JUnit

### Frontend
- React 18
- TypeScript
- Vite 6.4.6
- Rollup WASM
- ESLint

### Database and Infrastructure
- PostgreSQL 16
- Docker
- Docker Compose
- Git and GitHub

## Prerequisites

- Java 21
- Node.js 22 or 24
- npm
- Docker Desktop with Docker Compose
- Git

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/Mefarhan18/admitflow.git
cd admitflow
```

### 2. Configure Environment Variables

Create a `.env` file in the root directory using `.env.example` as a reference.

```env
POSTGRES_PASSWORD=your_local_password
```

Never commit the `.env` file or actual credentials.

### 3. Start PostgreSQL

```bash
docker compose up -d
docker compose ps
```

The PostgreSQL container should display a healthy status.

### 4. Start the Backend

Open a new terminal:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend URL: http://localhost:8080

Health endpoint: http://localhost:8080/actuator/health

Expected health response:

```json
{"status":"UP"}
```

### 5. Start the Frontend

Open another terminal from the project root:

```bash
cd frontend
npm ci
npm run dev
```

Frontend URL: http://localhost:5173

### 6. Run Tests and Build

Backend:

```powershell
cd backend
.\mvnw.cmd clean test
```

Frontend (from the project root):

```bash
cd frontend
npm run build
```

## Project Structure

```text
admitflow/
├── backend/
├── frontend/
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

## Development Status

- [x] GitHub repository initialization
- [x] Spring Boot backend skeleton
- [x] Backend health endpoint
- [x] PostgreSQL Docker configuration
- [x] PostgreSQL container health verification
- [x] React frontend skeleton
- [x] Frontend production build
- [ ] Backend database integration
- [ ] Flyway database migrations
- [ ] Authentication and authorization
- [ ] Admission management modules

## Security Guidelines

- Never commit passwords, API keys or environment secrets.
- Never commit confidential client documents or applicant records.
- Use feature branches for development.
- Review changes before merging into the main branch.

## Project Status

Phase 1 — Initial project setup and infrastructure.