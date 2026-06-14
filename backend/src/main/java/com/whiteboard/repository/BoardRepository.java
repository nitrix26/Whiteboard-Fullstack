package com.whiteboard.repository;

import com.whiteboard.model.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {

    /** Returns all boards ordered newest-first (for the "My Boards" list). */
    List<Board> findAllByOrderByUpdatedAtDesc();
}
