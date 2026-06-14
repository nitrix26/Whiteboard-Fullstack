# Whiteboard Backend — Spring Boot

Java backend for the **whiteboard-tutorial** React app.  
Provides a REST API to **save, load, list, and delete whiteboard sessions**.

---

## Tech Stack

| Layer      | Technology                  |
|------------|-----------------------------|
| Framework  | Spring Boot 3.2 (Java 17)   |
| ORM        | Spring Data JPA / Hibernate |
| Database   | H2 in-memory (dev) — swap for PostgreSQL/MySQL easily |
| Build      | Maven                        |

---

## Project Structure

```
src/main/java/com/whiteboard/
├── WhiteboardApplication.java       ← Entry point
├── config/
│   ├── CorsConfig.java              ← Allows React localhost:3000
│   └── GlobalExceptionHandler.java  ← Clean JSON error responses
├── controller/
│   └── BoardController.java         ← REST endpoints
├── dto/
│   ├── BoardDto.java                ← Full board (with elements)
│   ├── BoardSummaryDto.java         ← Lightweight board (no elements)
│   └── ElementDto.java              ← Single drawing element
├── model/
│   ├── Board.java                   ← JPA entity
│   └── DrawingElement.java          ← JPA entity
├── repository/
│   ├── BoardRepository.java
│   └── DrawingElementRepository.java
└── service/
    └── BoardService.java            ← All business logic
```

---

## Running the Backend

**Prerequisites:** Java 17+, Maven 3.8+

```bash
cd whiteboard-backend
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.  
H2 console (dev only): **http://localhost:8080/h2-console** (JDBC URL: `jdbc:h2:mem:whiteboarddb`)

---

## API Reference

| Method | Path              | Description                          |
|--------|-------------------|--------------------------------------|
| GET    | `/api/boards`     | List all boards (no elements)        |
| GET    | `/api/boards/{id}`| Load a board with all its elements   |
| POST   | `/api/boards`     | Create / save a new board            |
| PUT    | `/api/boards/{id}`| Update an existing board             |
| DELETE | `/api/boards/{id}`| Delete a board                       |

### Save a new board — `POST /api/boards`

```json
{
  "name": "My Design Session",
  "elements": [
    {
      "elementIndex": 0,
      "type": "BRUSH",
      "stroke": "#000000",
      "pointsJson": "[{\"x\":100,\"y\":200},{\"x\":102,\"y\":205}]"
    },
    {
      "elementIndex": 1,
      "type": "RECTANGLE",
      "x1": 50, "y1": 50, "x2": 200, "y2": 150,
      "stroke": "#ff0000",
      "fill": "#ffff00",
      "size": 2
    },
    {
      "elementIndex": 2,
      "type": "TEXT",
      "x1": 300, "y1": 100,
      "stroke": "#0000ff",
      "size": 24,
      "text": "Hello!"
    }
  ]
}
```

Response: `201 Created` with the saved board including its assigned `id`.

---

## Connecting the React Frontend

1. Copy **`whiteboardApi.js`** into your React project at `src/api/whiteboardApi.js`.

2. Add a "Save" button to your `Toolbar` component:

```jsx
import { createBoard, updateBoard } from '../../api/whiteboardApi';

// In your Toolbar component:
const [savedBoardId, setSavedBoardId] = useState(null);

const handleSave = async () => {
  const name = prompt("Session name:") || "Untitled";
  if (savedBoardId) {
    await updateBoard(savedBoardId, name, elements);
  } else {
    const board = await createBoard(name, elements);
    setSavedBoardId(board.id);
  }
};
```

3. Add a "Load" button that calls `listBoards()` and `loadBoard(id)`:

```jsx
import { listBoards, loadBoard, deserializeElement } from '../../api/whiteboardApi';

const handleLoad = async () => {
  const boards = await listBoards();
  // Show a picker UI, then:
  const board = await loadBoard(selectedId);
  // Re-create elements (roughEle/path are not stored — regenerate them):
  const restoredElements = board.elements.map(dto => {
    const base = deserializeElement(dto);
    return createElement(dto.elementIndex, base.x1, base.y1, base.x2, base.y2, {
      type: base.type,
      stroke: base.stroke,
      fill: base.fill,
      size: base.size,
    });
  });
  // Dispatch to BoardProvider to replace the canvas
};
```

---

## Switching to PostgreSQL

1. In `pom.xml`, replace the H2 dependency with:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. In `application.properties`, follow the commented-out PostgreSQL block.

---

## Environment Variable

Set `REACT_APP_API_URL` in your React `.env` to point to a deployed backend:

```
REACT_APP_API_URL=https://your-api.example.com/api
```
