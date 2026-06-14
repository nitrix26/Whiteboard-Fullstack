package com.whiteboard.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Full board payload including all drawing elements.
 * Used for both save (request) and load (response).
 */
@Data
public class BoardDto {

    /** Null when creating a new board */
    private Long id;

    @NotBlank(message = "Board name must not be blank")
    private String name;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Valid
    private List<ElementDto> elements;
}
