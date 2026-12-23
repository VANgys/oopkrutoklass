package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Робот, оснащенный датчиком температуры.
 */
public class TemperatureRobot extends Robot implements TemperatureSensor {

    public TemperatureRobot(GameField field, Battery battery, CellPosition position) {
        super(field, battery, position);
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
}
