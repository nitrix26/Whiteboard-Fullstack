package com.whiteboard.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Lightweight board listing (no elements) used for the "My Boards" list.
 */
@Data
public class BoardSummaryDto {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int elementCount;
}
