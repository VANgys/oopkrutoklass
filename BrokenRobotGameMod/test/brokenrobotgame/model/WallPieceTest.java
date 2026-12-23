package brokenrobotgame.model;

import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import brokenrobotgame.model.navigation.CellPosition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class WallPieceTest {
    @Test
    void test_setPosition_validPosition() {
        GameField field = new GameField();
        WallPiece wallPiece = new WallPiece(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        boolean result = wallPiece.setPosition(pos);

        assertTrue(result);
        assertEquals(pos, wallPiece.position());
    }

    @Test
    void test_setPosition_occupiedByWall() {
        GameField field = new GameField();
        WallPiece wallPiece = new WallPiece(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        WallPiece anotherWall = new WallPiece(field);
        field.addWall(pos, anotherWall);

        boolean result = wallPiece.setPosition(pos);

        assertFalse(result);
        assertNull(wallPiece.position());
    }

    @Test
    void test_setPosition_occupiedByDoor() {
        GameField field = new GameField();
        WallPiece wallPiece = new WallPiece(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        Door door = new Door(field);
        field.addDoor(pos, door);

        boolean result = wallPiece.setPosition(pos);

        assertFalse(result);
        assertNull(wallPiece.position());
    }

    @Test
    void test_orientation_vertical() {
        GameField field = new GameField();
        WallPiece wallPiece = new WallPiece(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        wallPiece.setPosition(pos);

        assertEquals(1, wallPiece.orientation());
    }

    @Test
    void test_orientation_horizontal() {
        GameField field = new GameField();
        WallPiece wallPiece = new WallPiece(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.west());
        wallPiece.setPosition(pos);

        assertEquals(2, wallPiece.orientation());
    }

    @Test
    void test_orientation_noPositionSet() {
        GameField field = new GameField();
        WallPiece wallPiece = new WallPiece(field);

        assertThrows(RuntimeException.class, wallPiece::orientation);
    }

    @Test
    void test_equals_differentPositions() {
        GameField field = new GameField();
        MiddlePosition pos1 = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        MiddlePosition pos2 = new MiddlePosition(new CellPosition(6, 6), Direction.north());

        WallPiece wall1 = new WallPiece(field);
        wall1.setPosition(pos1);

        WallPiece wall2 = new WallPiece(field);
        wall2.setPosition(pos2);

        assertNotEquals(wall1, wall2);
    }

    @Test
    void test_equals_differentFields() {
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        WallPiece wall1 = new WallPiece(new GameField());
        wall1.setPosition(pos);

        WallPiece wall2 = new WallPiece(new GameField());
        wall2.setPosition(pos);

        assertNotEquals(wall1, wall2);
    }

    @Test
    void test_equals_withString() {
        GameField field = new GameField();
        WallPiece wallPiece = new WallPiece(field);
        MiddlePosition pos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        wallPiece.setPosition(pos);
        String wall_str = "wall";

        assertNotEquals(wallPiece, wall_str);
    }

}