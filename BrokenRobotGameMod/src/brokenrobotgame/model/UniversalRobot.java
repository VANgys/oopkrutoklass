package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Универсальный робот со всеми тремя дополнительными умениями.
 */
public class UniversalRobot extends Robot
        implements RadiationSensor, TemperatureSensor, CellPainter {

    private final List<CellPosition> paintedCells = new ArrayList<>();

    public UniversalRobot(GameField field, Battery battery, CellPosition position) {
        super(field, battery, position);
    }

    @Override
    public void measureRadiation() {
        if (amountOfCharge() == 0) {
            System.out.println("Cannot measure radiation: the robot has no charge.");
            return;
        }

        double value = ThreadLocalRandom.current().nextDouble(0.01, 0.51);
        reduceCharge(1);
        System.out.printf("Radiation at (%d, %d): %.2f µSv/h%n",
                position().row(), position().column(), value);
        fireRobotAction();
    }

    @Override
    public void measureTemperature() {
        if (amountOfCharge() == 0) {
            System.out.println("Cannot measure temperature: the robot has no charge.");
            return;
        }

        double value = ThreadLocalRandom.current().nextDouble(-10.0, 40.0);
        reduceCharge(1);
        System.out.printf("Temperature at (%d, %d): %.1f C%n",
                position().row(), position().column(), value);
        fireRobotAction();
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
