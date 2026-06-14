import React, { useContext, useState } from "react";
import classes from "./index.module.css";
import cx from "classnames";
import {
  FaSlash,
  FaRegCircle,
  FaArrowRight,
  FaPaintBrush,
  FaEraser,
  FaUndoAlt,
  FaRedoAlt,
  FaFont,
  FaDownload,
  FaSave,
  FaFolderOpen,
  FaTrash,
} from "react-icons/fa";
import { LuRectangleHorizontal } from "react-icons/lu";
import { TOOL_ITEMS } from "../../constants";
import boardContext from "../../store/board-context";
import {
  listBoards,
  createBoard,
  updateBoard,
  deleteBoard,
  deserializeElement,
} from "../../api/whiteboardApi";
import { createElement } from "../../utils/element";

const Toolbar = () => {
  const { activeToolItem, changeToolHandler, undo, redo, elements, loadElements } =
    useContext(boardContext);

  const [savedBoardId, setSavedBoardId] = useState(null);
  const [savedBoardName, setSavedBoardName] = useState("");
  const [showLoadModal, setShowLoadModal] = useState(false);
  const [boards, setBoards] = useState([]);
  const [status, setStatus] = useState("");

  // ── Download canvas as PNG ────────────────────────────────────────────────
  const handleDownloadClick = () => {
    const canvas = document.getElementById("canvas");
    const data = canvas.toDataURL("image/png");
    const anchor = document.createElement("a");
    anchor.href = data;
    anchor.download = "board.png";
    anchor.click();
  };

  // ── Save board to backend ─────────────────────────────────────────────────
  const handleSave = async () => {
    try {
      let name = savedBoardName;
      if (!name) {
        name = window.prompt("Enter a name for this board:", "My Whiteboard");
        if (!name) return;
        setSavedBoardName(name);
      }

      if (savedBoardId) {
        await updateBoard(savedBoardId, name, elements);
        setStatus("✅ Saved!");
      } else {
        const board = await createBoard(name, elements);
        setSavedBoardId(board.id);
        setSavedBoardName(board.name);
        setStatus("✅ Saved!");
      }
    } catch (err) {
      setStatus("❌ Save failed");
      console.error(err);
    }
    setTimeout(() => setStatus(""), 2000);
  };

  // ── Open load modal ───────────────────────────────────────────────────────
  const handleOpenLoad = async () => {
    try {
      const data = await listBoards();
      setBoards(data);
      setShowLoadModal(true);
    } catch (err) {
      setStatus("❌ Could not reach backend");
      setTimeout(() => setStatus(""), 2000);
    }
  };

  // ── Load a board ──────────────────────────────────────────────────────────
  const handleLoad = async (board) => {
    try {
      const restored = board.elements.map((dto) => {
        const base = deserializeElement(dto);
        return createElement(
          dto.elementIndex,
          base.x1,
          base.y1,
          base.x2 ?? base.x1,
          base.y2 ?? base.y1,
          {
            type: base.type,
            stroke: base.stroke,
            fill: base.fill,
            size: base.size,
          }
        );
      });
      loadElements(restored);
      setSavedBoardId(board.id);
      setSavedBoardName(board.name);
      setShowLoadModal(false);
      setStatus(`✅ Loaded "${board.name}"`);
    } catch (err) {
      setStatus("❌ Load failed");
      console.error(err);
    }
    setTimeout(() => setStatus(""), 2000);
  };

  // ── Delete a board from the list ──────────────────────────────────────────
  const handleDelete = async (e, boardId) => {
    e.stopPropagation();
    if (!window.confirm("Delete this board?")) return;
    try {
      await deleteBoard(boardId);
      setBoards((prev) => prev.filter((b) => b.id !== boardId));
      if (savedBoardId === boardId) {
        setSavedBoardId(null);
        setSavedBoardName("");
      }
    } catch (err) {
      setStatus("❌ Delete failed");
      setTimeout(() => setStatus(""), 2000);
    }
  };

  return (
    <>
      <div className={classes.container}>
        {/* ── Drawing tools ── */}
        <div
          className={cx(classes.toolItem, { [classes.active]: activeToolItem === TOOL_ITEMS.BRUSH })}
          onClick={() => changeToolHandler(TOOL_ITEMS.BRUSH)}
          title="Brush"
        >
          <FaPaintBrush />
        </div>
        <div
          className={cx(classes.toolItem, { [classes.active]: activeToolItem === TOOL_ITEMS.LINE })}
          onClick={() => changeToolHandler(TOOL_ITEMS.LINE)}
          title="Line"
        >
          <FaSlash />
        </div>
        <div
          className={cx(classes.toolItem, { [classes.active]: activeToolItem === TOOL_ITEMS.RECTANGLE })}
          onClick={() => changeToolHandler(TOOL_ITEMS.RECTANGLE)}
          title="Rectangle"
        >
          <LuRectangleHorizontal />
        </div>
        <div
          className={cx(classes.toolItem, { [classes.active]: activeToolItem === TOOL_ITEMS.CIRCLE })}
          onClick={() => changeToolHandler(TOOL_ITEMS.CIRCLE)}
          title="Circle"
        >
          <FaRegCircle />
        </div>
        <div
          className={cx(classes.toolItem, { [classes.active]: activeToolItem === TOOL_ITEMS.ARROW })}
          onClick={() => changeToolHandler(TOOL_ITEMS.ARROW)}
          title="Arrow"
        >
          <FaArrowRight />
        </div>
        <div
          className={cx(classes.toolItem, { [classes.active]: activeToolItem === TOOL_ITEMS.ERASER })}
          onClick={() => changeToolHandler(TOOL_ITEMS.ERASER)}
          title="Eraser"
        >
          <FaEraser />
        </div>
        <div
          className={cx(classes.toolItem, { [classes.active]: activeToolItem === TOOL_ITEMS.TEXT })}
          onClick={() => changeToolHandler(TOOL_ITEMS.TEXT)}
          title="Text"
        >
          <FaFont />
        </div>

        {/* ── Divider ── */}
        <div className={classes.divider} />

        {/* ── History ── */}
        <div className={classes.toolItem} onClick={undo} title="Undo (Ctrl+Z)">
          <FaUndoAlt />
        </div>
        <div className={classes.toolItem} onClick={redo} title="Redo (Ctrl+Y)">
          <FaRedoAlt />
        </div>

        {/* ── Divider ── */}
        <div className={classes.divider} />

        {/* ── Save / Load / Download ── */}
        <div className={classes.toolItem} onClick={handleSave} title="Save to database">
          <FaSave />
        </div>
        <div className={classes.toolItem} onClick={handleOpenLoad} title="Load from database">
          <FaFolderOpen />
        </div>
        <div className={classes.toolItem} onClick={handleDownloadClick} title="Download as PNG">
          <FaDownload />
        </div>

        {/* ── Status message ── */}
        {status && <span className={classes.status}>{status}</span>}
        {savedBoardName && !status && (
          <span className={classes.boardName}>📋 {savedBoardName}</span>
        )}
      </div>

      {/* ── Load Modal ── */}
      {showLoadModal && (
        <div className={classes.modalOverlay} onClick={() => setShowLoadModal(false)}>
          <div className={classes.modal} onClick={(e) => e.stopPropagation()}>
            <h2 className={classes.modalTitle}>Load a Board</h2>
            {boards.length === 0 ? (
              <p className={classes.empty}>No saved boards yet. Draw something and hit Save!</p>
            ) : (
              <ul className={classes.boardList}>
                {boards.map((b) => (
                  <li key={b.id} className={classes.boardItem} onClick={() => handleLoad(b)}>
                    <div>
                      <strong>{b.name}</strong>
                      <span className={classes.meta}>
                        {b.elementCount} element{b.elementCount !== 1 ? "s" : ""} ·{" "}
                        {new Date(b.updatedAt).toLocaleDateString()}
                      </span>
                    </div>
                    <button
                      className={classes.deleteBtn}
                      onClick={(e) => handleDelete(e, b.id)}
                      title="Delete"
                    >
                      <FaTrash />
                    </button>
                  </li>
                ))}
              </ul>
            )}
            <button className={classes.closeBtn} onClick={() => setShowLoadModal(false)}>
              Close
            </button>
          </div>
        </div>
      )}
    </>
  );
};

export default Toolbar;
