package brokenrobotgame.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RockMaskingItem наследует общий контракт MaskingItem.
 * Все проверки базового контракта выполняются автоматически.
 */
class RockMaskingItemTest extends AbstractMaskingItemContractTest {

    @Override
    protected MaskingItem createItem(GameField field) {
        return new RockMaskingItem(field);
    }

    @Override
    protected String expectedDisplayName() {
        return "камень";
    }

    @Override
    protected String expectedDisplayText() {
        return "К";
    }

    @Test
    void rockMaskingItemHasItsOwnType() {
        MaskingItem item = createItem(new GameField());

        assertTrue(item instanceof RockMaskingItem);
        assertTrue(item instanceof MaskingItem);
    }
}
