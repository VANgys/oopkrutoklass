package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import java.util.ArrayList;
import java.util.List;

/**
 * Робот, который умеет окрашивать клетки.
 */
public class PainterRobot extends Robot implements CellPainter {

    private final List<CellPosition> paintedCells = new ArrayList<>();

    public PainterRobot(GameField field, Battery battery, CellPosition position) {
        super(field, battery, position);
    }

    @Override
    public void paintCell() {
        if (amountOfCharge() == 0) {
            System.out.println("Cannot paint a cell: the robot has no charge.");
            return;
        }

        if (isCellPainted(position())) {
            System.out.println("This cell is already painted.");
            return;
        }

        reduceCharge(1);
        paintedCells.add(position().clone());
        System.out.printf("Cell (%d, %d) painted.%n", position().row(), position().column());
        fireRobotAction();
    }

    @Override
    public boolean isCellPainted(CellPosition position) {
        for (CellPosition painted : paintedCells) {
            if (painted.equals(position)) {
                return true;
            }
        }
        return false;
    }
}
