package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BatteryTest {

    @ParameterizedTest
    @CsvSource({
            "20, 10",
            "10, 10",
            "10, 0",
            "0, 0"
    })
    void test_constructor_validParameters(int capacity, int amount) {
        GameField field = new GameField();
        Battery battery = new Battery(field, capacity, amount);

        assertEquals(capacity, battery.chargeCapacity());
        assertEquals(amount, battery.amountOfCharge());
    }

    @Test
    void test_constructor_amountGreaterThanCapacity() {
        GameField field = new GameField();

        assertThrows(IllegalArgumentException.class, () -> {
            new Battery(field, 50, 100);
        });
    }

    @Test
    void test_reduceCharge() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);

        battery.reduceCharge(1);

        assertEquals(4, battery.amountOfCharge());
    }

    @Test
    void test_reduceCharge_toZero() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);

        battery.reduceCharge(5);

        assertEquals(0, battery.amountOfCharge());
    }

    @Test
    void test_reduceCharge_negativeAmount() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);

        assertThrows(IllegalArgumentException.class, () -> {
            battery.reduceCharge(-1);
        });
    }

    @Test
    void test_reduceCharge_reduceMoreThanAmount() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);

        battery.reduceCharge(6);

        assertEquals(0, battery.amountOfCharge());
    }

    @Test
    void test_destroy() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);

        battery.destroy();

        assertThrows(RuntimeException.class, battery::chargeCapacity);

        assertThrows(RuntimeException.class, () -> {
            battery.reduceCharge(1);
        });

        assertThrows(RuntimeException.class, battery::position);
    }

    @Test
    void test_setPosition_validPosition() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);
        CellPosition pos = new CellPosition(5, 5);

        boolean result = battery.setPosition(pos);

        assertTrue(result);
        assertEquals(pos, battery.position());
    }

    @Test
    void test_setPosition_nullPosition() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);
        CellPosition pos = new CellPosition(5, 5);

        boolean result = battery.setPosition(null);

        assertTrue(result);
        assertNull(battery.position());
    }

    @Test
    void test_setPosition_alreadyOccupiedPosition() {
        GameField field = new GameField();
        Battery battery1 = new Battery(field, 10, 5);
        Battery battery2 = new Battery(field, 8, 4);
        CellPosition pos = new CellPosition(5, 5);

        field.addBattery(pos, battery1);

        boolean result = battery2.setPosition(pos);

        assertFalse(result);
        assertNull(battery2.position());
    }

    @Test
    void test_setPosition_afterDestroy() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);
        CellPosition pos = new CellPosition(5, 5);

        battery.destroy();

        assertThrows(RuntimeException.class, () -> {
            battery.setPosition(pos);
        });
    }

    @Test
    void test_setPosition_multipleTimes() {
        GameField field = new GameField();
        Battery battery = new Battery(field, 10, 5);
        CellPosition pos1 = new CellPosition(5, 5);
        CellPosition pos2 = new CellPosition(6, 6);

        battery.setPosition(pos1);
        assertEquals(pos1, battery.position());

        battery.setPosition(pos2);
        assertEquals(pos2, battery.position());

        battery.setPosition(null);
        assertNull(battery.position());
    }
}