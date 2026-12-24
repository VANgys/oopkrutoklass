package brokenrobotgame.model;

/** Умение робота закрашивать клетку, на которой он находится. */
public interface CellPainter {
    /** @return true, если клетка была закрашена этим вызовом. */
    boolean paintCurrentCell();
}
