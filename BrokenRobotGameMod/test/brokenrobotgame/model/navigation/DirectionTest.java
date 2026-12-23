package brokenrobotgame.model.navigation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DirectionTest {

    @Test
    void test_opposite() {
        assertEquals(Direction.south(), Direction.north().opposite());
        assertEquals(Direction.north(), Direction.south().opposite());
    }

    @Test
    void test_clockwise() {
        assertEquals(Direction.east(), Direction.north().clockwise());
        assertEquals(Direction.south(), Direction.east().clockwise());
        assertEquals(Direction.west(), Direction.south().clockwise());
        assertEquals(Direction.north(), Direction.west().clockwise());
    }

    @Test
    void test_anticlockwise() {
        assertEquals(Direction.west(), Direction.north().anticlockwise());
        assertEquals(Direction.north(), Direction.east().anticlockwise());
        assertEquals(Direction.east(), Direction.south().anticlockwise());
        assertEquals(Direction.south(), Direction.west().anticlockwise());
    }

    @Test
    void test_rightword() {
        assertEquals(Direction.north().clockwise(), Direction.north().rightword());
        assertEquals(Direction.east().clockwise(), Direction.east().rightword());
    }

    @Test
    void test_leftword() {
        assertEquals(Direction.north().anticlockwise(), Direction.north().leftword());
        assertEquals(Direction.east().anticlockwise(), Direction.east().leftword());
    }

    @Test
    void test_isOpposite() {
        assertTrue(Direction.north().isOpposite(Direction.south()));
        assertTrue(Direction.south().isOpposite(Direction.north()));

        assertTrue(Direction.east().isOpposite(Direction.west()));
        assertTrue(Direction.west().isOpposite(Direction.east()));

        assertFalse(Direction.north().isOpposite(Direction.north()));
        assertFalse(Direction.north().isOpposite(Direction.east()));
    }

    @Test
    void test_equals_withDifferentType() {
        Direction north = Direction.north();
        String north_str = "north";

        assertNotEquals(north_str, north);
    }
}