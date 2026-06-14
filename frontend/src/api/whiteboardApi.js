/**
 * whiteboardApi.js
 * Connects the React whiteboard frontend to the Spring Boot backend.
 *
 * Set REACT_APP_API_URL in a .env file to change the backend URL.
 * Default: http://localhost:8080/api
 */

const BASE_URL = process.env.REACT_APP_API_URL || "http://localhost:8080/api";

// ── Helpers ───────────────────────────────────────────────────────────────────

async function handleResponse(res) {
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data?.error || `Request failed: ${res.status}`);
  }
  return data;
}

// ── Board CRUD ────────────────────────────────────────────────────────────────

/** List all saved boards (no elements — summary only). */
export async function listBoards() {
  const res = await fetch(`${BASE_URL}/boards`);
  return handleResponse(res);
}

/** Load a single board with all its elements. */
export async function loadBoard(boardId) {
  const res = await fetch(`${BASE_URL}/boards/${boardId}`);
  return handleResponse(res);
}

/**
 * Save the current whiteboard as a NEW board.
 * Store the returned board.id for subsequent saves.
 */
export async function createBoard(name, elements) {
  const res = await fetch(`${BASE_URL}/boards`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      name,
      elements: elements.map(serializeElement),
    }),
  });
  return handleResponse(res);
}

/** Update an EXISTING board (replaces all elements). */
export async function updateBoard(boardId, name, elements) {
  const res = await fetch(`${BASE_URL}/boards/${boardId}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      name,
      elements: elements.map(serializeElement),
    }),
  });
  return handleResponse(res);
}

/** Delete a saved board. */
export async function deleteBoard(boardId) {
  const res = await fetch(`${BASE_URL}/boards/${boardId}`, { method: "DELETE" });
  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data?.error || `Delete failed: ${res.status}`);
  }
}

// ── Serialization ─────────────────────────────────────────────────────────────

function serializeElement(el, index) {
  return {
    elementIndex: index,
    type: el.type,
    x1: el.x1 ?? null,
    y1: el.y1 ?? null,
    x2: el.x2 ?? null,
    y2: el.y2 ?? null,
    stroke: el.stroke ?? null,
    fill: el.fill ?? null,
    size: el.size ?? null,
    text: el.text ?? null,
    // Brush points: serialize array → JSON string for DB storage
    pointsJson: el.points ? JSON.stringify(el.points) : null,
  };
}

/**
 * Convert a backend DTO back to a whiteboard element.
 * NOTE: roughEle and Path2D must be re-created using createElement()
 * from utils/element.js after loading.
 */
export function deserializeElement(dto) {
  return {
    type: dto.type,
    x1: dto.x1,
    y1: dto.y1,
    x2: dto.x2,
    y2: dto.y2,
    stroke: dto.stroke,
    fill: dto.fill,
    size: dto.size,
    text: dto.text ?? "",
    points: dto.pointsJson ? JSON.parse(dto.pointsJson) : [],
  };
}
