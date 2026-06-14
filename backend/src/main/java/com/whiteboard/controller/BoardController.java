package com.whiteboard.controller;

import com.whiteboard.dto.BoardDto;
import com.whiteboard.dto.BoardSummaryDto;
import com.whiteboard.service.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for whiteboard sessions.
 *
 * Base path: /api/boards
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │  GET    /api/boards          → list all boards (summary)         │
 * │  GET    /api/boards/{id}     → load a board with all elements    │
 * │  POST   /api/boards          → create a new board                │
 * │  PUT    /api/boards/{id}     → update name + replace elements    │
 * │  DELETE /api/boards/{id}     → delete a board                    │
 * └──────────────────────────────────────────────────────────────────┘
 */
@Slf4j
@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    /**
     * List all boards (lightweight — no elements).
     * Used for a "My Boards" / session picker screen.
     */
    @GetMapping
    public ResponseEntity<List<BoardSummaryDto>> listBoards() {
        log.debug("GET /api/boards");
        return ResponseEntity.ok(boardService.listBoards());
    }

    /**
     * Load a single board with all its drawing elements.
     * The React frontend calls this when the user picks a saved session.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BoardDto> getBoard(@PathVariable Long id) {
        log.debug("GET /api/boards/{}", id);
        return ResponseEntity.ok(boardService.getBoard(id));
    }

    /**
     * Create (save) a new board.
     * Call this when the user clicks "Save" for the first time.
     *
     * Request body example:
     * {
     *   "name": "My Design",
     *   "elements": [
     *     { "elementIndex": 0, "type": "BRUSH", "stroke": "#000000",
     *       "pointsJson": "[{\"x\":100,\"y\":200}]" },
     *     { "elementIndex": 1, "type": "RECTANGLE",
     *       "x1": 50, "y1": 50, "x2": 200, "y2": 150,
     *       "stroke": "#ff0000", "fill": "#ffff00", "size": 2 }
     *   ]
     * }
     */
    @PostMapping
    public ResponseEntity<BoardDto> createBoard(@Valid @RequestBody BoardDto dto) {
        log.debug("POST /api/boards name={}", dto.getName());
        BoardDto created = boardService.createBoard(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Update an existing board (name + full element replacement).
     * Call this on subsequent "Save" clicks (auto-save).
     * The entire elements list is replaced — no partial patch needed
     * because the frontend always holds the full state in memory.
     */
    @PutMapping("/{id}")
    public ResponseEntity<BoardDto> updateBoard(
            @PathVariable Long id,
            @Valid @RequestBody BoardDto dto) {
        log.debug("PUT /api/boards/{}", id);
        return ResponseEntity.ok(boardService.updateBoard(id, dto));
    }

    /**
     * Delete a board and all its elements.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBoard(@PathVariable Long id) {
        log.debug("DELETE /api/boards/{}", id);
        boardService.deleteBoard(id);
        return ResponseEntity.noContent().build();
    }
}
