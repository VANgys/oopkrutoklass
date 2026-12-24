package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;

/** Робот, который умеет закрашивать клетку под собой. */
public class PainterRobot extends Robot implements CellPainter {

    public PainterRobot(GameField field, Battery battery, CellPosition position) {
        super(field, battery, position);
    }

    public PainterRobot(GameField field) {
        super(field);
    }

    @Override
    public String typeName() {
        return "Робот-маляр";
    }

    @Override
    public boolean paintCurrentCell() {
        ensureNotDisguised();
        boolean painted = field().paintCell(position());
        if (painted) {
            fireRobotAction();
        }
        return painted;
    }
}
