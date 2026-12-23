package brokenrobotgame.model;

import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.MiddlePosition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoorTest {

    @Test
    void test_setPosition_validPosition() {
        GameField field = new GameField();
        Door door = new Door(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        boolean result = door.setPosition(pos);

        assertTrue(result);
        assertEquals(pos, door.position());
    }

    @Test
    void test_setPosition_occupiedByWall() {
        GameField field = new GameField();
        Door door = new Door(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        WallPiece wall = new WallPiece(field);
        field.addWall(pos, wall);

        boolean result = door.setPosition(pos);

        assertFalse(result);
        assertNull(door.position());
    }

    @Test
    void test_setPosition_occupiedByDoor() {
        GameField field = new GameField();
        Door door = new Door(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        Door anotherDoor = new Door(field);
        field.addDoor(pos, anotherDoor);

        boolean result = door.setPosition(pos);

        assertFalse(result);
        assertNull(door.position());
    }

    @Test
    void test_orientation_vertical() {
        GameField field = new GameField();
        Door door = new Door(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        door.setPosition(pos);

        assertEquals(1, door.orientation());
    }

    @Test
    void test_orientation_horizontal() {
        GameField field = new GameField();
        Door door = new Door(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.west());
        door.setPosition(pos);

        assertEquals(2, door.orientation());
    }

    @Test
    void test_orientation_noPositionSet() {
        GameField field = new GameField();
        Door door = new Door(field);

        assertThrows(RuntimeException.class, door::orientation);
    }

    @Test
    void test_openAndClose() {
        GameField field = new GameField();
        Door door = new Door(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        door.setPosition(pos);
        assertFalse(door.isOpen());
        door.open();
        assertTrue(door.isOpen());
        door.close();
        assertFalse(door.isOpen());
    }

    @Test
    void test_equals_differentPositions() {
        GameField field = new GameField();
        MiddlePosition pos1 = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        MiddlePosition pos2 = new MiddlePosition(new CellPosition(6, 6), Direction.north());

        Door door1 = new Door(field);
        door1.setPosition(pos1);

        Door door2 = new Door(field);
        door2.setPosition(pos2);

        assertNotEquals(door1, door2);
    }

    @Test
    void test_equals_differentFields() {
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        Door door1 = new Door(new GameField());
        door1.setPosition(pos);

        Door door2 = new Door(new GameField());
        door2.setPosition(pos);

        assertNotEquals(door1, door2);
    }

    @Test
    void test_equals_withString() {
        GameField field = new GameField();
        Door door = new Door(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        door.setPosition(pos);
        String door_str = "door";

        assertNotEquals(door, door_str);
    }
}