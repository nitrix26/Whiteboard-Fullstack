package com.whiteboard.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a single drawing element on a whiteboard.
 *
 * Maps directly to the element objects used in the React frontend:
 *   { type, x1, y1, x2, y2, stroke, fill, size, text, points }
 *
 * Supported types (from frontend constants.js):
 *   BRUSH, LINE, RECTANGLE, CIRCLE, ARROW, ERASER, TEXT
 */
@Entity
@Table(name = "drawing_elements")
@Getter
@Setter
@NoArgsConstructor
public class DrawingElement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The board this element belongs to */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;

    /**
     * Position of the element in the frontend's elements[] array.
     * Needed so the frontend can restore elements in the correct order.
     */
    @Column(nullable = false)
    private Integer elementIndex;

    /** Tool type: BRUSH | LINE | RECTANGLE | CIRCLE | ARROW | TEXT */
    @Column(nullable = false, length = 20)
    private String type;

    // ── Coordinates ──────────────────────────────────────────────────────────

    private Double x1;
    private Double y1;
    private Double x2;
    private Double y2;

    // ── Style ─────────────────────────────────────────────────────────────────

    /** CSS color string for stroke, e.g. "#ff0000" */
    @Column(length = 20)
    private String stroke;

    /** CSS color string for fill (rectangles, circles) */
    @Column(length = 20)
    private String fill;

    /** Stroke / font size */
    private Integer size;

    // ── Text tool ─────────────────────────────────────────────────────────────

    @Column(length = 2000)
    private String text;

    // ── Brush tool ────────────────────────────────────────────────────────────

    /**
     * JSON-serialized array of {x, y} points for the BRUSH tool.
     * Example: "[{\"x\":100,\"y\":200},{\"x\":101,\"y\":202}]"
     *
     * We store as TEXT so we don't need a separate points table.
     * The frontend reconstructs the Path2D from these points using perfect-freehand.
     */
    @Column(columnDefinition = "TEXT")
    private String pointsJson;
}
