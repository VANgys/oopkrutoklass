package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RobotTest {

    @Test
    void test_constructor_defaultConstructor() {
        GameField field = new GameField();
        Robot robot = new Robot(field);

        assertNotNull(robot);
        assertEquals(field, robot.field());
        assertEquals(new CellPosition(1, 1), robot.position());
        assertEquals(5, robot.amountOfCharge());
        assertEquals(5, robot.chargeCapacity());
    }

    @Test
    void test_constructor_constructorWithParameters() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 8);
        CellPosition position = new CellPosition(3, 3);
        Robot robot = new Robot(field, battery, position);

        assertEquals(field, robot.field());
        assertEquals(position, robot.position());
        assertEquals(8, robot.amountOfCharge());
        assertEquals(10, robot.chargeCapacity());
    }

    @Test
    void test_removeFromField_success() {
        GameField field = new GameField();
        Robot robot = new Robot(field);
        field.addRobot(robot.position(), new Battery(field, 10, 5));

        field.removeRobot();
        robot.removeFromField();

        assertNull(robot.field());
        assertNull(robot.position());
    }

    @Test
    void test_removeFromField_incorrectRemoving() {
        GameField field = new GameField();
        Robot robot = new Robot(field);
        field.addRobot(robot.position(), new Battery(field, 10, 5));

        assertThrows(RuntimeException.class, robot::removeFromField);
    }

    @Test
    void test_useBattery_newBatteryLargerThanOld() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        Battery newBattery = new Battery(field, 15, 12);
        field.addBattery(new CellPosition(3, 3), newBattery);

        robot.useBattery();

        assertEquals(12, robot.amountOfCharge());
        assertEquals(15, robot.chargeCapacity());
        assertNull(field.battery(new CellPosition(3, 3)));
    }

    @Test
    void test_useBattery_newBatterySmallerThanOld() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        Battery newBattery = new Battery(field, 7, 3);
        field.addBattery(new CellPosition(3, 3), newBattery);

        robot.useBattery();

        assertEquals(3, robot.amountOfCharge());
        assertEquals(7, robot.chargeCapacity());
        assertNull(field.battery(new CellPosition(3, 3)));
    }

    @Test
    void test_useBattery_noBatteryAtPosition() {
        GameField field = new GameField();
        Robot robot = new Robot(field);

        assertThrows(RuntimeException.class, robot::useBattery);
    }

    @Test
    void test_makeMove_success() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        Direction direction = Direction.north();

        robot.makeMove(direction);

        assertEquals(new CellPosition(2,3), robot.position());
        assertEquals(4, robot.amountOfCharge());
    }

    @Test
    void test_makeMove_noCharge() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 0), new CellPosition(3, 3));

        robot.makeMove(Direction.north());

        assertEquals(new CellPosition(3, 3), robot.position());
        assertEquals(0, robot.amountOfCharge());
    }

    @Test
    void test_makeMove_blockedByWall() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        WallPiece wall = new WallPiece(field);
        field.addWall(new MiddlePosition(robot.position(), Direction.north()), wall);

        robot.makeMove(Direction.north());

        assertEquals(new CellPosition(3, 3), robot.position());
        assertEquals(5, robot.amountOfCharge());
    }

    @Test
    void test_makeMove_blockedByClosedDoor() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        Door door = new Door(field);
        field.addDoor(new MiddlePosition(robot.position(), Direction.north()), door);

        robot.makeMove(Direction.north());

        assertEquals(new CellPosition(3, 3), robot.position());
        assertEquals(5, robot.amountOfCharge());
    }

    @Test
    void test_makeMove_throughOpenDoor() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        Door door = new Door(field);
        field.addDoor(new MiddlePosition(robot.position(), Direction.north()), door);
        door.open();

        robot.makeMove(Direction.north());

        assertEquals(new CellPosition(2, 3), robot.position());
        assertEquals(4, robot.amountOfCharge());
    }

    @Test
    void test_makeMove_blockedByBounds() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(1, 1));

        robot.makeMove(Direction.north());

        assertEquals(new CellPosition(1, 1), robot.position());
        assertEquals(5, robot.amountOfCharge());
    }

    @Test
    void test_openCloseDoor_success() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        Door door = new Door(field);
        field.addDoor(new MiddlePosition(robot.position(), Direction.north()), door);

        robot.openCloseDoor(Direction.north());

        assertTrue(door.isOpen());
        assertEquals(4, robot.amountOfCharge());
    }

    @Test
    void test_openCloseDoor_openDoor() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        Door door = new Door(field);
        field.addDoor(new MiddlePosition(robot.position(), Direction.north()), door);

        robot.openCloseDoor(Direction.north());
        assertTrue(door.isOpen());

        assertEquals(4, robot.amountOfCharge());
    }

    @Test
    void test_openCloseDoor_openAndCloseDoor() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));
        Door door = new Door(field);
        field.addDoor(new MiddlePosition(robot.position(), Direction.north()), door);

        robot.openCloseDoor(Direction.north());
        robot.openCloseDoor(Direction.north());
        assertFalse(door.isOpen());

        assertEquals(3, robot.amountOfCharge());
    }

    @Test
    void test_openCloseDoor_noDoor() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 5), new CellPosition(3, 3));

        robot.openCloseDoor(Direction.north());

        assertEquals(5, robot.amountOfCharge());
    }

    @Test
    void test_openCloseDoor_noCharge() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 0), new CellPosition(3, 3));
        Door door = new Door(field);
        field.addDoor(new MiddlePosition(robot.position(), Direction.north()), door);

        robot.openCloseDoor(Direction.north());

        assertFalse(door.isOpen());
        assertEquals(0, robot.amountOfCharge());
    }

}