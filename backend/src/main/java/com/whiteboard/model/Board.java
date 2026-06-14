package com.whiteboard.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single whiteboard session (a named canvas the user can save and reload).
 */
@Entity
@Table(name = "boards")
@Getter
@Setter
@NoArgsConstructor
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-friendly name shown in the UI (e.g. "My Design Session") */
    @Column(nullable = false)
    private String name;

    /** ISO-8601 creation timestamp */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** ISO-8601 last-modified timestamp */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * All drawing elements on this board.
     * CascadeType.ALL + orphanRemoval means saving/deleting the board
     * automatically propagates to its elements.
     */
    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DrawingElement> elements = new ArrayList<>();

    @PrePersist
    private void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    private void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /** Convenience helper: replace all elements atomically. */
    public void replaceElements(List<DrawingElement> newElements) {
        this.elements.clear();
        newElements.forEach(e -> {
            e.setBoard(this);
            this.elements.add(e);
        });
    }
}
