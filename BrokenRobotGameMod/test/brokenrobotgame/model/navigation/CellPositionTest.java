package brokenrobotgame.model.navigation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CellPositionTest {

    @BeforeEach
    void setupRange() {
        CellPosition.setHorizontalRange(1, 10);
        CellPosition.setVerticalRange(1, 10);
    }

    @ParameterizedTest
    @CsvSource({
            "1, 1",
            "5, 5",
            "10, 10",
            "1, 10",
            "10, 1"
    })
    void test_constructor_validParameters(int row, int column) {
        CellPosition position = new CellPosition(row, column);

        assertEquals(row, position.row());
        assertEquals(column, position.column());
        assertTrue(position.isValid());
    }

    @ParameterizedTest
    @CsvSource({
            "0, 5",
            "11, 5",
            "5, 0",
            "5, 11",
            "0, 0",
    })
    void test_constructor_invalidParameters(int row, int column) {
        assertThrows(IllegalArgumentException.class, () -> {
            new CellPosition(row, column);
        });
    }

    @Test
    void test_isValid_afterRangeChange() {
        CellPosition position = new CellPosition(5, 5);

        CellPosition.setHorizontalRange(9, 10);
        CellPosition.setVerticalRange(9, 10);

        assertFalse(position.isValid());
    }

    @Test
    void test_hasNext_northFromTopRow() {
        CellPosition topPosition = new CellPosition(1, 5);

        assertFalse(topPosition.hasNext(Direction.north()));
    }

    @Test
    void test_hasNext_southFromTopRow() {
        CellPosition topPosition = new CellPosition(1, 5);

        assertTrue(topPosition.hasNext(Direction.south()));
    }

    @Test
    void test_hasNext_eastFromLeftColumn() {
        CellPosition leftPosition = new CellPosition(5, 1);

        assertTrue(leftPosition.hasNext(Direction.east()));
    }

    @Test
    void test_hasNext_westFromLeftColumn() {
        CellPosition leftPosition = new CellPosition(5, 1);

        assertFalse(leftPosition.hasNext(Direction.west()));
    }

    @Test
    void test_hasNext_fromCenter() {
        CellPosition center = new CellPosition(5, 5);

        assertTrue(center.hasNext(Direction.north()));
        assertTrue(center.hasNext(Direction.south()));
        assertTrue(center.hasNext(Direction.east()));
        assertTrue(center.hasNext(Direction.west()));
    }

    @Test
    void test_next_toNorth() {
        CellPosition position = new CellPosition(5, 5);
        CellPosition next_position = position.next(Direction.north());

        assertEquals(4, next_position.row());
        assertEquals(5, next_position.column());
    }

    @Test
    void test_next_toSouth() {
        CellPosition position = new CellPosition(5, 5);
        CellPosition next_position = position.next(Direction.south());

        assertEquals(6, next_position.row());
        assertEquals(5, next_position.column());
    }

    @Test
    void test_next_toEast() {
        CellPosition position = new CellPosition(5, 5);
        CellPosition next_position = position.next(Direction.east());

        assertEquals(5, next_position.row());
        assertEquals(6, next_position.column());
    }

    @Test
    void test_next_toWest() {
        CellPosition position = new CellPosition(5, 5);
        CellPosition next_position = position.next(Direction.west());

        assertEquals(5, next_position.row());
        assertEquals(4, next_position.column());
    }

    @Test
    void test_next_toNorthFromEdge() {
        CellPosition edgePosition = new CellPosition(1, 1);

        assertThrows(IllegalArgumentException.class, () -> {
            edgePosition.next(Direction.north());
        });
    }

    @Test
    void test_equals_sameRowAndColumn() {
        CellPosition pos1 = new CellPosition(5, 5);
        CellPosition pos2 = new CellPosition(5, 5);

        assertEquals(pos1, pos2);
    }

    @Test
    void test_equals_differentRowSameColumn() {
        CellPosition pos1 = new CellPosition(5, 5);
        CellPosition pos2 = new CellPosition(6, 5);

        assertNotEquals(pos1, pos2);
    }

    @Test
    void test_equals_differentColumnSameRow() {
        CellPosition pos1 = new CellPosition(5, 5);
        CellPosition pos2 = new CellPosition(5, 6);

        assertNotEquals(pos1, pos2);
    }

    @Test
    void test_equals_withString() {
        CellPosition position = new CellPosition(5, 5);
        String position_str = "pos";

        assertNotEquals("position_str", position);
    }
}