package brokenrobotgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BatteryMaskingItem наследует общий контракт MaskingItem.
 * Все проверки базового контракта выполняются автоматически.
 */
class BatteryMaskingItemTest extends AbstractMaskingItemContractTest {

    @Override
    protected MaskingItem createItem(GameField field) {
        return new BatteryMaskingItem(field);
    }

    @Override
    protected String expectedDisplayName() {
        return "батарейка";
    }

    @Override
    protected String expectedDisplayText() {
        return "Б/5";
    }

    @Test
    void batteryMaskingItemHasItsOwnTypeAndIsNotAnOrdinaryBattery() {
        Object item = createItem(new GameField());

        assertTrue(item instanceof BatteryMaskingItem);
        assertTrue(item instanceof MaskingItem);
        assertFalse(item instanceof Battery);
    }
}
