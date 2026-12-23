package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Проверки контракта Robot и умения закрашивать текущую клетку. */
class PainterRobotTest extends AbstractRobotContractTest {

    @Override
    protected Robot createRobot(GameField field) {
        return new PainterRobot(field);
    }

    @Test
    void painterCapabilityIsExposedThroughItsInterface() {
        assertInstanceOf(CellPainter.class, createRobot(new GameField()));
    }

    @Test
    void paintingMarksTheCurrentCellAndSecondAttemptDoesNotPaintAgain() {
        GameField field = new GameField();
        PainterRobot robot = new PainterRobot(field);
        CellPosition currentPosition = robot.position();

        assertFalse(field.isCellPainted(currentPosition));
        assertTrue(robot.paintCurrentCell());
        assertTrue(field.isCellPainted(currentPosition));
        assertFalse(robot.paintCurrentCell());
    }
}
