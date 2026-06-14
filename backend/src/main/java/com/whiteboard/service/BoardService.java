package com.whiteboard.service;

import com.whiteboard.dto.BoardDto;
import com.whiteboard.dto.BoardSummaryDto;
import com.whiteboard.dto.ElementDto;
import com.whiteboard.model.Board;
import com.whiteboard.model.DrawingElement;
import com.whiteboard.repository.BoardRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository boardRepository;

    // ── List ─────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<BoardSummaryDto> listBoards() {
        return boardRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(this::toSummaryDto)
                .collect(Collectors.toList());
    }

    // ── Get ──────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public BoardDto getBoard(Long id) {
        Board board = findOrThrow(id);
        return toBoardDto(board);
    }

    // ── Create ───────────────────────────────────────────────────────────────

    @Transactional
    public BoardDto createBoard(BoardDto dto) {
        Board board = new Board();
        board.setName(dto.getName());

        if (dto.getElements() != null) {
            List<DrawingElement> elements = dto.getElements().stream()
                    .map(e -> toEntity(e, board))
                    .collect(Collectors.toList());
            board.replaceElements(elements);
        }

        Board saved = boardRepository.save(board);
        log.info("Created board id={} name={}", saved.getId(), saved.getName());
        return toBoardDto(saved);
    }

    // ── Update (replace elements entirely) ───────────────────────────────────

    @Transactional
    public BoardDto updateBoard(Long id, BoardDto dto) {
        Board board = findOrThrow(id);
        board.setName(dto.getName());

        List<DrawingElement> newElements = (dto.getElements() == null)
                ? List.of()
                : dto.getElements().stream()
                        .map(e -> toEntity(e, board))
                        .collect(Collectors.toList());

        board.replaceElements(newElements);
        Board saved = boardRepository.save(board);
        log.info("Updated board id={} elementCount={}", saved.getId(), saved.getElements().size());
        return toBoardDto(saved);
    }

    // ── Delete ───────────────────────────────────────────────────────────────

    @Transactional
    public void deleteBoard(Long id) {
        if (!boardRepository.existsById(id)) {
            throw new EntityNotFoundException("Board not found: " + id);
        }
        boardRepository.deleteById(id);
        log.info("Deleted board id={}", id);
    }

    // ── Mapping helpers ───────────────────────────────────────────────────────

    private Board findOrThrow(Long id) {
        return boardRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Board not found: " + id));
    }

    private BoardSummaryDto toSummaryDto(Board board) {
        BoardSummaryDto dto = new BoardSummaryDto();
        dto.setId(board.getId());
        dto.setName(board.getName());
        dto.setCreatedAt(board.getCreatedAt());
        dto.setUpdatedAt(board.getUpdatedAt());
        dto.setElementCount(board.getElements().size());
        return dto;
    }

    private BoardDto toBoardDto(Board board) {
        BoardDto dto = new BoardDto();
        dto.setId(board.getId());
        dto.setName(board.getName());
        dto.setCreatedAt(board.getCreatedAt());
        dto.setUpdatedAt(board.getUpdatedAt());

        List<ElementDto> elements = board.getElements().stream()
                .sorted((a, b) -> Integer.compare(a.getElementIndex(), b.getElementIndex()))
                .map(this::toElementDto)
                .collect(Collectors.toList());
        dto.setElements(elements);
        return dto;
    }

    private ElementDto toElementDto(DrawingElement e) {
        ElementDto dto = new ElementDto();
        dto.setId(e.getId());
        dto.setElementIndex(e.getElementIndex());
        dto.setType(e.getType());
        dto.setX1(e.getX1());
        dto.setY1(e.getY1());
        dto.setX2(e.getX2());
        dto.setY2(e.getY2());
        dto.setStroke(e.getStroke());
        dto.setFill(e.getFill());
        dto.setSize(e.getSize());
        dto.setText(e.getText());
        dto.setPointsJson(e.getPointsJson());
        return dto;
    }

    private DrawingElement toEntity(ElementDto dto, Board board) {
        DrawingElement e = new DrawingElement();
        e.setBoard(board);
        e.setElementIndex(dto.getElementIndex());
        e.setType(dto.getType());
        e.setX1(dto.getX1());
        e.setY1(dto.getY1());
        e.setX2(dto.getX2());
        e.setY2(dto.getY2());
        e.setStroke(dto.getStroke());
        e.setFill(dto.getFill());
        e.setSize(dto.getSize());
        e.setText(dto.getText());
        e.setPointsJson(dto.getPointsJson());
        return e;
    }
}
