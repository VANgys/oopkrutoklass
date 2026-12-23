package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UniversalRobot наследует контракт радиометра и дополнительно реализует
 * контракты термометра и маляра. Тесты радиометра наследуются автоматически.
 */
class UniversalRobotTest extends AbstractRadiationRobotContractTest {

    @Override
    protected Robot createRobot(GameField field) {
        return new UniversalRobot(field);
    }

    @Override
    protected RadiationSensor createRadiationSensor(GameField field) {
        return new UniversalRobot(field);
    }

    @Test
    void universalRobotImplementsAllThreeAbilityContracts() {
        Robot robot = createRobot(new GameField());

        assertInstanceOf(RadiationSensor.class, robot);
        assertInstanceOf(TemperatureSensor.class, robot);
        assertInstanceOf(CellPainter.class, robot);
    }

    @Test
    void inheritedTemperatureAndPaintingAbilitiesWork() {
        GameField field = new GameField();
        UniversalRobot robot = new UniversalRobot(field);
        CellPosition position = robot.position();

        int temperature = robot.measureTemperature();
        assertTrue(temperature >= -50 && temperature <= 50);

        assertFalse(field.isCellPainted(position));
        assertTrue(robot.paintCurrentCell());
        assertTrue(field.isCellPainted(position));
        assertFalse(robot.paintCurrentCell());
    }
}
