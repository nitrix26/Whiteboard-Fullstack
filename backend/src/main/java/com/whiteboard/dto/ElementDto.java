package com.whiteboard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * A single drawing element.
 * Field names intentionally mirror the React frontend element object so
 * the client can (de)serialize with minimal transformation.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ElementDto {

    /** DB primary key — null when sending new elements to the server */
    private Long id;

    /** Position in the elements[] array (0-based) */
    @NotNull
    private Integer elementIndex;

    /** BRUSH | LINE | RECTANGLE | CIRCLE | ARROW | TEXT */
    @NotBlank
    private String type;

    // ── Coordinates ──────────────────────────────────────────────────────────
    private Double x1;
    private Double y1;
    private Double x2;
    private Double y2;

    // ── Style ─────────────────────────────────────────────────────────────────
    private String stroke;
    private String fill;
    private Integer size;

    // ── Text tool ─────────────────────────────────────────────────────────────
    private String text;

    /**
     * Brush points as a JSON-array string: "[{\"x\":100,\"y\":200}, ...]"
     * The frontend serializes this before saving and parses it after loading.
     */
    private String pointsJson;
}
