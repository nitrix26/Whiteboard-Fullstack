package com.whiteboard.repository;

import com.whiteboard.model.DrawingElement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DrawingElementRepository extends JpaRepository<DrawingElement, Long> {

    /** Load all elements for a board, in draw order. */
    List<DrawingElement> findByBoardIdOrderByElementIndexAsc(Long boardId);
}
