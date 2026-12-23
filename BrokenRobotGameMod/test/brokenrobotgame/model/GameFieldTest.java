package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class GameFieldTest {

    @ParameterizedTest
    @CsvSource({
            "5, 5",
            "5, 10",
            "10, 1",
            "1, 1"
    })
    void test_setSize(int width, int height) {
        GameField field = new GameField();
        field.setSize(width, height);

        assertEquals(width, field.width());
        assertEquals(height, field.height());
    }

    @Test
    void test_addRobot_default() {
        GameField field = new GameField();
        field.addRobot();

        assertNotNull(field.robot());
        assertEquals(field, field.robot().field());
        assertEquals(new CellPosition(1, 1), field.robot().position());
    }

    @Test
    void test_addRobot_withParameters() {
        GameField field = new GameField();
        CellPosition pos = new CellPosition(3, 3);
        Battery battery = new Battery(field, 10, 8);

        field.addRobot(pos, battery);

        assertNotNull(field.robot());
        assertNotNull(field.robot().field());
        assertEquals(pos, field.robot().position());
        assertEquals(8, field.robot().amountOfCharge());
        assertEquals(10, field.robot().chargeCapacity());
    }

    @Test
    void test_addRobot_replacesExisting() {
        GameField field = new GameField();

        field.addRobot(new CellPosition(2, 2), new Battery(field, 10, 5));
        Robot firstRobot = field.robot();

        field.addRobot(new CellPosition(3, 3), new Battery(field, 8, 6));

        assertNotEquals(firstRobot, field.robot());
        assertNotNull(field.robot());
        assertEquals(new CellPosition(3, 3), field.robot().position());
        assertNull(firstRobot.field());
    }

    @Test
    void test_removeRobot() {
        GameField field = new GameField();
        field.addRobot();
        Robot robot = field.robot();

        field.removeRobot();

        assertNull(field.robot());
        assertNull(robot.field());
    }

    @Test
    void test_addWall() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        WallPiece wall = new WallPiece(field);

        boolean result = field.addWall(pos, wall);

        assertTrue(result);
        assertTrue(field.isWall(pos));
        assertEquals(pos, wall.position());
    }

    @Test
    void test_addWall_positionOccupiedByWall() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        WallPiece wall1 = new WallPiece(field);
        WallPiece wall2 = new WallPiece(field);

        field.addWall(pos, wall1);
        boolean result = field.addWall(pos, wall2);

        assertFalse(result);
        assertFalse(field.isWall(wall2.position()));
    }

    @Test
    void test_addWall_positionOccupiedByDoor() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        Door door = new Door(field);
        WallPiece wall = new WallPiece(field);

        field.addDoor(pos, door);
        boolean result = field.addWall(pos, wall);

        assertFalse(result);
        assertFalse(field.isWall(pos));
    }

    @Test
    void test_isWall() {
        GameField field = new GameField();
        MiddlePosition pos1 = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        MiddlePosition pos2 = new MiddlePosition(new CellPosition(6, 6), Direction.east());
        WallPiece wall = new WallPiece(field);

        field.addWall(pos1, wall);

        assertTrue(field.isWall(pos1));
        assertFalse(field.isWall(pos2));
    }

    @Test
    void test_removeWall_success() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        WallPiece wall = new WallPiece(field);
        field.addWall(pos, wall);

        boolean result = field.removeWall(wall);

        assertTrue(result);
        assertFalse(field.isWall(pos));
        assertThrows(RuntimeException.class, wall::orientation);
    }

    @Test
    void test_removeWall_notExist() {
        GameField field = new GameField();
        WallPiece wall = new WallPiece(field);

        boolean result = field.removeWall(wall);

        assertFalse(result);
    }

    @Test
    void test_addDoor_success() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        Door door = new Door(field);

        boolean result = field.addDoor(pos, door);

        assertTrue(result);
        assertEquals(door, field.door(pos));
        assertEquals(pos, door.position());
    }

    @Test
    void test_addDoor_positionOccupiedByDoor() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        Door door1 = new Door(field);
        Door door2 = new Door(field);

        field.addDoor(pos, door1);
        boolean result = field.addDoor(pos, door2);

        assertFalse(result);
        assertEquals(door1.position(), pos);
        assertNull(door2.position());
    }

    @Test
    void test_addDoor_positionOccupiedByWall() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        WallPiece wall = new WallPiece(field);
        Door door = new Door(field);

        field.addWall(pos, wall);
        boolean result = field.addDoor(pos, door);

        assertFalse(result);
        assertNull(door.position());
    }

    @Test
    void test_removeDoor_success() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        Door door = new Door(field);
        field.addDoor(pos, door);

        boolean result = field.removeDoor(door);

        assertTrue(result);
        assertNull(field.door(pos));
        assertThrows(RuntimeException.class, door::orientation);
    }

    @Test
    void test_removeDoor_notExist() {
        GameField field = new GameField();
        Door door = new Door(field);

        boolean result = field.removeDoor(door);

        assertFalse(result);
    }

    @Test
    void test_addBattery_success() {
        GameField field = new GameField();
        CellPosition pos = new CellPosition(5, 5);
        Battery battery = new Battery(field, 10, 8);

        boolean result = field.addBattery(pos, battery);

        assertTrue(result);
        assertEquals(battery, field.battery(pos));
        assertEquals(pos, battery.position());
    }

    @Test
    void test_addBattery_positionAlreadyOccupied() {
        GameField field = new GameField();
        CellPosition pos = new CellPosition(5, 5);
        Battery battery1 = new Battery(field, 10, 8);
        Battery battery2 = new Battery(field, 8, 6);

        field.addBattery(pos, battery1);
        boolean result = field.addBattery(pos, battery2);

        assertFalse(result);
        assertEquals(battery1, field.battery(pos));
        assertNull(battery2.position());
    }

    @Test
    void test_removeBattery_success() {
        GameField field = new GameField();
        CellPosition pos = new CellPosition(5, 5);
        Battery battery = new Battery(field, 10, 8);
        field.addBattery(pos, battery);

        boolean result = field.removeBattery(battery);

        assertTrue(result);
        assertNull(field.battery(pos));
        assertNull(battery.position());
    }

    @Test
    void test_removeBattery_notExist() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 8);

        boolean result = field.removeBattery(battery);

        assertFalse(result);
    }

    @Test
    void test_clear_onlyWithRobot() {
        GameField field = new GameField();
        field.addRobot(new CellPosition(3, 3), new Battery(field, 10, 5));
        Robot robot = field.robot();
        field.clear();
        assertNull(field.robot());
        assertNull(robot.field());
    }

    @Test
    void test_clear_withAllObjects() {
        GameField field = new GameField();
        field.addRobot(new CellPosition(3, 3), new Battery(field, 10, 5));
        Robot robot = field.robot();

        MiddlePosition wallPos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        WallPiece wall = new WallPiece(field);
        field.addWall(wallPos, wall);

        MiddlePosition doorPos = new MiddlePosition(new CellPosition(6, 6), Direction.east());
        Door door = new Door(field);
        field.addDoor(doorPos, door);

        CellPosition batteryPos = new CellPosition(7, 7);
        Battery battery = new Battery(field, 10, 8);
        field.addBattery(batteryPos, battery);

        field.clear();

        assertNull(field.robot());
        assertFalse(field.isWall(wallPos));
        assertNull(field.door(doorPos));
        assertNull(field.battery(batteryPos));

        assertThrows(RuntimeException.class, wall::orientation);
        assertThrows(RuntimeException.class, door::orientation);
        assertNull(battery.position());
        assertNull(robot.field());
    }

    @Test
    void test_wallAndDoorSamePos() {
        GameField field = new GameField();
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        WallPiece wall = new WallPiece(field);
        Door door = new Door(field);

        boolean wallResult = field.addWall(pos, wall);
        assertTrue(wallResult);

        boolean doorResult = field.addDoor(pos, door);
        assertFalse(doorResult);

        assertTrue(field.isWall(pos));
        assertNull(field.door(pos));
    }

    @Test
    void test_multipleWalls() {
        GameField field = new GameField();
        MiddlePosition pos1 = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        MiddlePosition pos2 = new MiddlePosition(new CellPosition(6, 6), Direction.east());
        WallPiece wall1 = new WallPiece(field);
        WallPiece wall2 = new WallPiece(field);

        field.addWall(pos1, wall1);
        field.addWall(pos2, wall2);

        assertTrue(field.isWall(pos1));
        assertTrue(field.isWall(pos2));
        assertEquals(pos1, wall1.position());
        assertEquals(pos2, wall2.position());
    }

    @Test
    void test_robotAndBattery() {
        GameField field = new GameField();
        CellPosition pos = new CellPosition(3, 3);
        Battery robotBattery = new Battery(field, 10, 5);
        field.addRobot(pos, robotBattery);

        Battery battery = new Battery(field, 8, 6);
        field.addBattery(pos, battery);

        field.robot().useBattery();

        assertNull(field.battery(pos));
        assertEquals(6, field.robot().amountOfCharge());
    }


}