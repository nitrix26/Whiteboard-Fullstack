# Whiteboard App — Full Stack

React frontend + Spring Boot backend with H2 SQL database.

## Quick Start

### 1. Start the Backend
```bash
cd backend
mvn spring-boot:run
```
Runs on http://localhost:8080
H2 Console: http://localhost:8080/h2-console

### 2. Start the Frontend
```bash
cd frontend
npm install
npm start
```
Runs on http://localhost:3000

## Features
- Draw with Brush, Line, Rectangle, Circle, Arrow, Text, Eraser
- Undo / Redo (Ctrl+Z / Ctrl+Y)
- **Save** boards to the SQL database (💾 button)
- **Load** previously saved boards (📂 button)
- **Delete** saved boards from the load modal
- Download canvas as PNG

## API Endpoints (backend)
| Method | URL | Description |
|--------|-----|-------------|
| GET | /api/boards | List all boards |
| GET | /api/boards/{id} | Load a board |
| POST | /api/boards | Save new board |
| PUT | /api/boards/{id} | Update board |
| DELETE | /api/boards/{id} | Delete board |

## Requirements
- Java 21+ (you have Java 25 ✅)
- Node.js 16+
- Maven 3.8+
