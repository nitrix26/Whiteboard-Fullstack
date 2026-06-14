/**
 * whiteboardApi.js
 *
 * Drop this file into your React project (e.g. src/api/whiteboardApi.js).
 * It provides simple async functions for saving and loading boards.
 *
 * Usage example in BoardProvider.js:
 *   import { saveBoard, loadBoard, listBoards } from '../api/whiteboardApi';
 */

const BASE_URL = process.env.REACT_APP_API_URL || "http://localhost:8080/api";

// ── Helpers ───────────────────────────────────────────────────────────────────

async function handleResponse(res) {
  const data = await res.json();
  if (!res.ok) {
    const msg = data?.error || `Request failed: ${res.status}`;
    throw new Error(msg);
  }
  return data;
}

// ── Board CRUD ────────────────────────────────────────────────────────────────

/**
 * List all saved boards (no elements — summary only).
 * @returns {Promise<BoardSummary[]>}
 */
export async function listBoards() {
  const res = await fetch(`${BASE_URL}/boards`);
  return handleResponse(res);
}

/**
 * Load a single board with all its elements.
 * @param {number} boardId
 * @returns {Promise<Board>}
 */
export async function loadBoard(boardId) {
  const res = await fetch(`${BASE_URL}/boards/${boardId}`);
  return handleResponse(res);
}

/**
 * Save the current whiteboard as a NEW board session.
 *
 * Call this the first time the user clicks "Save".
 * Store the returned board.id so subsequent saves call updateBoard().
 *
 * @param {string} name   — Human-readable session name
 * @param {Element[]} elements — Current elements[] from BoardProvider state
 * @returns {Promise<Board>}   — The created board (includes assigned id)
 */
export async function createBoard(name, elements) {
  const body = {
    name,
    elements: elements.map((el, index) => serializeElement(el, index)),
  };

  const res = await fetch(`${BASE_URL}/boards`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  return handleResponse(res);
}

/**
 * Update an EXISTING board session (replace all elements).
 *
 * Call this on subsequent "Save" / auto-save triggers.
 *
 * @param {number} boardId
 * @param {string} name
 * @param {Element[]} elements
 * @returns {Promise<Board>}
 */
export async function updateBoard(boardId, name, elements) {
  const body = {
    name,
    elements: elements.map((el, index) => serializeElement(el, index)),
  };

  const res = await fetch(`${BASE_URL}/boards/${boardId}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  return handleResponse(res);
}

/**
 * Delete a saved board.
 * @param {number} boardId
 */
export async function deleteBoard(boardId) {
  const res = await fetch(`${BASE_URL}/boards/${boardId}`, {
    method: "DELETE",
  });
  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data?.error || `Delete failed: ${res.status}`);
  }
}

// ── Serialization helpers ─────────────────────────────────────────────────────

/**
 * Convert a React whiteboard element to the backend DTO shape.
 * Brush elements have a `points` array; we JSON-stringify it into pointsJson.
 */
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
    // Brush tool: serialize the points array to JSON string
    pointsJson: el.points ? JSON.stringify(el.points) : null,
  };
}

/**
 * Convert a backend DTO back to a React whiteboard element.
 * NOTE: roughEle and path (Path2D) are NOT stored — they must be
 *       re-created by calling createElement() from utils/element.js
 *       after loading.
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
    // Restore brush points
    points: dto.pointsJson ? JSON.parse(dto.pointsJson) : [],
  };
}
