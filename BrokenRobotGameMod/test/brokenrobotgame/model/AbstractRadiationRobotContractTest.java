package brokenrobotgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Контракт всех роботов, умеющих измерять радиацию. */
abstract class AbstractRadiationRobotContractTest extends AbstractRobotContractTest {

    protected abstract RadiationSensor createRadiationSensor(GameField field);

    @Test
    void radiationMeasurementStaysWithinDocumentedRange() {
        RadiationSensor sensor = createRadiationSensor(new GameField());

        for (int i = 0; i < 100; i++) {
            int value = sensor.measureRadiation();
            assertTrue(value >= 0 && value <= 100,
                    "Радиация должна быть в диапазоне от 0 до 100, получено: " + value);
        }
    }

    @Test
    void radiationCapabilityIsExposedThroughItsInterface() {
        assertInstanceOf(RadiationSensor.class, createRobot(new GameField()));
    }
}
