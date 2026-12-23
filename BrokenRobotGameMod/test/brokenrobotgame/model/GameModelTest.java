package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class GameModelTest {

    @Test
    void test_start() {
        GameModel gameModel = new GameModel();

        gameModel.start();

        assertNotNull(gameModel.field().robot());
        assertNotNull(gameModel.targetPosition());
        assertTrue(gameModel.robot().amountOfCharge() > 0);
    }

    @Test
    void test_start_createsGameObjects() {
        GameModel gameModel = new GameModel();
        gameModel.start();

        GameField field = gameModel.field();

        // Проверяем наличие робота и заданной обстановки
        assertNotNull(field.robot());
        CellPosition robotPos = gameModel.robot().position();
        assertTrue(field.isWall(new MiddlePosition(robotPos, Direction.east())));
        assertTrue(field.isWall(new MiddlePosition(robotPos, Direction.south())));
        assertEquals(robotPos.next(Direction.west()), gameModel.targetPosition());
        assertNotNull(field.battery(new CellPosition(2, 1)));
        assertNotNull(field.door(new MiddlePosition(new CellPosition(5, 4), Direction.east())));
        assertNotNull(field.door(new MiddlePosition(new CellPosition(1, 1), Direction.north())));
    }

    @Test
    void test_robotMovement() {
        GameModel gameModel = new GameModel();
        gameModel.start();

        Robot robot = gameModel.robot();
        int initialCharge = robot.amountOfCharge();
        CellPosition initialPosition = robot.position();


        if (robot.position().hasNext(Direction.west())) {
            robot.makeMove(Direction.west());

            assertEquals(initialCharge - 1, robot.amountOfCharge());
            assertNotEquals(initialPosition, robot.position());
        }
    }

    @Test
    void test_robotReachesTargetPosition_printsWinMessage() {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outputStream));

        GameModel gameModel = new GameModel();
        gameModel.start();

        Robot robot = gameModel.robot();
        CellPosition targetPos = gameModel.targetPosition();

        // Перемещаем робота в целевую позицию
        if (robot.position().hasNext(Direction.west())) {
            robot.makeMove(Direction.west());

            assertEquals(targetPos, robot.position());
            String output = outputStream.toString();
            assertTrue(output.contains("You reach target position!!!"));
        }

        System.setOut(originalOut);
    }
}
