package brokenrobotgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Проверки контракта Robot и дополнительного умения измерять температуру. */
class TemperatureRobotTest extends AbstractRobotContractTest {

    @Override
    protected Robot createRobot(GameField field) {
        return new TemperatureRobot(field);
    }

    @Test
    void temperatureCapabilityIsExposedThroughItsInterface() {
        assertInstanceOf(TemperatureSensor.class, createRobot(new GameField()));
    }

    @Test
    void temperatureMeasurementStaysWithinDocumentedRange() {
        TemperatureSensor sensor = new TemperatureRobot(new GameField());

        for (int i = 0; i < 100; i++) {
            int value = sensor.measureTemperature();
            assertTrue(value >= -50 && value <= 50,
                    "Температура должна быть в диапазоне от -50 до 50, получено: " + value);
        }
    }
}
