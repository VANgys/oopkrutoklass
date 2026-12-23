package brokenrobotgame.model.navigation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MiddlePositionTest {

    @BeforeEach
    void setUp() {
        CellPosition.setHorizontalRange(1, 10);
        CellPosition.setVerticalRange(1, 10);
    }

    @Test
    void test_constructor_invalidCellPosition() {
        CellPosition invalidCellPos = new CellPosition(5, 5);
        CellPosition.setHorizontalRange(10, 20);

        assertThrows(IllegalArgumentException.class, () -> {
            new MiddlePosition(invalidCellPos, Direction.north());
        });
    }

    @Test
    void test_normalize_southDirectionBecomesNorth() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 5), Direction.south());

        assertEquals(Direction.north(), middlePos.direction());
        assertEquals(new CellPosition(6, 5), middlePos.cellPosition());
    }

    @Test
    void test_normalize_eastDirectionBecomesWest() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 5), Direction.east());

        assertEquals(Direction.west(), middlePos.direction());
        assertEquals(new CellPosition(5, 6), middlePos.cellPosition());
    }

    @Test
    void test_normalize_southRemainsSouth() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(10, 5), Direction.south());

        assertEquals(Direction.south(), middlePos.direction());
        assertEquals(new CellPosition(10, 5), middlePos.cellPosition());
    }

    @Test
    void test_normalize_eastRemainsEast() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 10), Direction.east());

        assertEquals(Direction.east(), middlePos.direction());
        assertEquals(new CellPosition(5, 10), middlePos.cellPosition());
    }

    @Test
    void test_next_inSameDirection() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        MiddlePosition next = middlePos.next(Direction.east());

        assertEquals(new CellPosition(5, 6), next.cellPosition());
        assertEquals(Direction.north(), next.direction());
    }

    @Test
    void test_next_inOppositeDirection() {
        CellPosition pos = new CellPosition(5, 5);
        MiddlePosition middlePos = new MiddlePosition(pos, Direction.north());
        MiddlePosition next = middlePos.next(Direction.south());

        assertEquals(new CellPosition(6, 5), next.cellPosition());
        assertEquals(Direction.north(), next.direction());
    }

    @Test
    void test_next_inInvalidDirection() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(1, 1), Direction.north());

        assertNull(middlePos.next(Direction.north()));
    }

    @Test
    void test_hasNext_sameDirectionReturnsTrue() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        assertTrue(middlePos.hasNext(Direction.north()));
    }

    @Test
    void test_hasNext_oppositeDirectionReturnsTrue() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        assertTrue(middlePos.hasNext(Direction.south()));
    }

    @Test
    void test_hasNext_returnsFalse() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(1, 1), Direction.north());

        assertFalse(middlePos.hasNext(Direction.north()));
    }

    @Test
    void test_cellPosition_oppositeDirection() {
        CellPosition cell = new CellPosition(5, 5);
        MiddlePosition middlePos = new MiddlePosition(cell, Direction.north());

        CellPosition new_cell = middlePos.cellPosition(Direction.south());

        assertEquals(cell, new_cell);
    }

    @Test
    void test_cellPosition_sameDirection() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        CellPosition cell = middlePos.cellPosition(Direction.north());

        assertEquals(new CellPosition(4, 5), cell);
    }

    @Test
    void test_cellPosition_invalidDirection() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(1, 1), Direction.north());

        assertThrows(IllegalArgumentException.class, () -> {
            middlePos.cellPosition(Direction.north());
        });
    }

    @Test
    void test_hasCellPosition_oppositeDirection() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        assertTrue(middlePos.hasCellPosition(Direction.south()));
    }

    @Test
    void test_hasCellPosition_sameDirection() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        assertTrue(middlePos.hasCellPosition(Direction.north()));
    }

    @Test
    void test_hasCellPosition_noCellInDirection() {
        MiddlePosition middlePos = new MiddlePosition(new CellPosition(1, 1), Direction.north());

        assertFalse(middlePos.hasCellPosition(Direction.west()));
    }

    @Test
    void test_equals_sameCellAndDirection() {
        MiddlePosition pos1 = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        MiddlePosition pos2 = new MiddlePosition(new CellPosition(5, 5), Direction.north());

        assertEquals(pos1, pos2);
    }

    @Test
    void test_equals_sameCellDifferentDirection() {
        MiddlePosition pos1 = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        MiddlePosition pos2 = new MiddlePosition(new CellPosition(5, 5), Direction.south());

        assertNotEquals(pos1, pos2);
    }

    @Test
    void test_equals_differentCellSameDirection() {
        MiddlePosition pos1 = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        MiddlePosition pos2 = new MiddlePosition(new CellPosition(6, 5), Direction.north());

        assertNotEquals(pos1, pos2);
    }

    @Test
    void test_equals_withString() {
        MiddlePosition pos1 = new MiddlePosition(new CellPosition(5, 5), Direction.north());
        String pos2 = "MidPos";

        assertNotEquals(pos1, pos2);
    }
}
