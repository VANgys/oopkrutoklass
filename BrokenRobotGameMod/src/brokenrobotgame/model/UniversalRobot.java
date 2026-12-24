package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;

/** Робот, совмещающий все три дополнительных умения. */
public class UniversalRobot extends RadiationRobot
        implements TemperatureSensor, CellPainter {

    public UniversalRobot(GameField field, Battery battery, CellPosition position) {
        super(field, battery, position);
    }

    public UniversalRobot(GameField field) {
        super(field);
    }

    @Override
    public String typeName() {
        return "Универсальный робот";
    }

    @Override
    public int measureTemperature() {
        ensureNotDisguised();
        return java.util.concurrent.ThreadLocalRandom.current().nextInt(-50, 51);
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
