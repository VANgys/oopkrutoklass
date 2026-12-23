package brokenrobotgame.model;

import java.util.concurrent.ThreadLocalRandom;
import brokenrobotgame.model.navigation.CellPosition;

/** Робот с датчиком радиации. Показания генерируются случайно. */
public class RadiationRobot extends Robot implements RadiationSensor {

    public RadiationRobot(GameField field, Battery battery, CellPosition position) {
        super(field, battery, position);
    }

    public RadiationRobot(GameField field) {
        super(field);
    }

    @Override
    public String typeName() {
        return "Робот-радиометр";
    }

    @Override
    public int measureRadiation() {
        ensureNotDisguised();
        return ThreadLocalRandom.current().nextInt(0, 101);
    }
}
