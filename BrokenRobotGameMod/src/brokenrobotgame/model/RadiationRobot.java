package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Робот, оснащенный датчиком радиации.
 */
public class RadiationRobot extends Robot implements RadiationSensor {

    public RadiationRobot(GameField field, Battery battery, CellPosition position) {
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
}
