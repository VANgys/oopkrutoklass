package brokenrobotgame.model;

import java.util.concurrent.ThreadLocalRandom;
import brokenrobotgame.model.navigation.CellPosition;

/** Робот с датчиком температуры. Показания генерируются случайно. */
public class TemperatureRobot extends Robot implements TemperatureSensor {

    public TemperatureRobot(GameField field, Battery battery, CellPosition position) {
        super(field, battery, position);
    }

    public TemperatureRobot(GameField field) {
        super(field);
    }

    @Override
    public String typeName() {
        return "Робот-термометр";
    }

    @Override
    public int measureTemperature() {
        ensureNotDisguised();
        return ThreadLocalRandom.current().nextInt(-50, 51);
    }
}
