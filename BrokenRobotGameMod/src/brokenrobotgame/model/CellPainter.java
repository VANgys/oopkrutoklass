package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;

/**
 * Умение окрашивать клетки игрового поля.
 */
public interface CellPainter {
    void paintCell();

    boolean isCellPainted(CellPosition position);
}
