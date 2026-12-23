package brokenrobotgame.model.navigation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CellRangeTest {

    @ParameterizedTest
    @CsvSource({
            "5, 10",
            "5, 5",
            "0, 100",
            "1, 1"
    })
    void test_constructor_validParameters(int min, int max) {
        CellRange range = new CellRange(min, max);

        assertEquals(min, range.min());
        assertEquals(max, range.max());
        assertEquals(max - min + 1, range.length());
        assertTrue(CellRange.isValidRange(min, max));
    }

    @Test
    void test_constructor_negativeMin() {
        CellRange range = new CellRange(-5, 10);

        assertEquals(0, range.min());
        assertEquals(10, range.max());
        assertFalse(CellRange.isValidRange(-5, 10));
    }

    @Test
    void test_constructor_maxLessThanMin() {
        CellRange range = new CellRange(10, 5);

        assertEquals(10, range.min());
        assertEquals(10, range.max());
        assertFalse(CellRange.isValidRange(10, 5));
    }

    @ParameterizedTest
    @CsvSource({
            "1, 10, 5, true",
            "1, 10, 1, true",
            "1, 10, 10, true",
            "1, 10, 0, false",
            "1, 10, 11, false",
            "5, 5, 5, true",
    })
    void test_contains(int min, int max, int value, boolean expected) {
        CellRange range = new CellRange(min, max);

        assertEquals(expected, range.contains(value));
    }
}