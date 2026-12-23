package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Общий контракт всех разновидностей робота.
 * Конкретные тестовые классы наследуют эти тесты и предоставляют свой тип робота.
 */
abstract class AbstractRobotContractTest {

    protected abstract Robot createRobot(GameField field);

    @Test
    void everyVariantIsAUsableRobot() {
        GameField field = new GameField();
        Robot robot = createRobot(field);

        assertNotNull(robot);
        assertInstanceOf(Robot.class, robot);
        assertSame(field, robot.field());
        assertEquals(new CellPosition(1, 1), robot.position());
        assertTrue(robot.amountOfCharge() > 0);
        assertTrue(robot.chargeCapacity() >= robot.amountOfCharge());
        assertFalse(robot.typeName().isBlank());
    }

    @Test
    void inheritedMovementContractIsPreserved() {
        GameField field = new GameField();
        Robot robot = createRobot(field);
        CellPosition start = robot.position();
        int chargeBeforeMove = robot.amountOfCharge();

        robot.makeMove(Direction.south());

        assertEquals(start.next(Direction.south()), robot.position());
        assertEquals(chargeBeforeMove - 1, robot.amountOfCharge());
    }

    @Test
    void gameFieldCanStoreTheSpecificRobotSubtype() {
        GameField field = new GameField();
        Robot robot = createRobot(field);

        field.addRobot(robot);

        assertSame(robot, field.robot());
        assertSame(field, field.robot().field());
    }
}
