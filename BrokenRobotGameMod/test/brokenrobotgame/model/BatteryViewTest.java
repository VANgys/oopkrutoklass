package brokenrobotgame.view;

import brokenrobotgame.model.Battery;
import brokenrobotgame.model.GameField;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BatteryViewTest {

    private Battery createBattery() {
        return new Battery(new GameField(), 10, 5);
    }

    @Test
    void test_initiallyVisible() {
        BatteryView view = new BatteryView(createBattery());

        assertTrue(view.isVisible());
    }

    @Test
    void test_blinkOnce_hides() {
        BatteryView view = new BatteryView(createBattery());

        view.blink();

        assertFalse(view.isVisible());
    }

    @Test
    void test_blinkTwice_showsAgain() {
        BatteryView view = new BatteryView(createBattery());

        view.blink();
        view.blink();

        assertTrue(view.isVisible());
    }

    @Test
    void test_blinkAlternatesState() {
        BatteryView view = new BatteryView(createBattery());

        for (int i = 1; i <= 6; i++) {
            view.blink();
            assertEquals(i % 2 == 0, view.isVisible(), "шаг " + i);
        }
    }

    @Test
    void test_battery_returnsSameModel() {
        Battery battery = createBattery();
        BatteryView view = new BatteryView(battery);

        assertSame(battery, view.battery());
    }

    @Test
    void test_blink_doesNotChangeBatteryModel() {
        Battery battery = createBattery();
        BatteryView view = new BatteryView(battery);

        view.blink();
        view.blink();
        view.blink();

        assertEquals(5, battery.amountOfCharge());
        assertEquals(10, battery.chargeCapacity());
    }

    @Test
    void test_twoViewsAreIndependent() {
        BatteryView first = new BatteryView(createBattery());
        BatteryView second = new BatteryView(createBattery());

        first.blink();

        assertFalse(first.isVisible());
        assertTrue(second.isVisible());
    }
}
