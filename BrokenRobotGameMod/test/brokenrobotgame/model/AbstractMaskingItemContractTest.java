package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Общий контракт всех предметов маскировки.
 * Конкретные тестовые классы наследуют эти тесты и предоставляют свой вид предмета.
 */
abstract class AbstractMaskingItemContractTest {

    protected abstract MaskingItem createItem(GameField field);

    protected abstract String expectedDisplayName();

    protected abstract String expectedDisplayText();

    @Test
    void everyVariantIsAMaskingItemBoundToItsField() {
        GameField field = new GameField();
        MaskingItem item = createItem(field);

        assertNotNull(item);
        assertTrue(item instanceof MaskingItem);
        assertSame(field, item.field());
        assertNull(item.position());
    }

    @Test
    void everyVariantProvidesItsOwnDisplayData() {
        MaskingItem item = createItem(new GameField());

        assertEquals(expectedDisplayName(), item.displayName());
        assertEquals(expectedDisplayText(), item.displayText());
        assertFalse(item.displayName().isBlank());
        assertFalse(item.displayText().isBlank());
    }

    @Test
    void gameFieldStoresTheSpecificItemThroughTheBaseType() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(4, 5);
        MaskingItem item = createItem(field);

        assertTrue(field.addMaskingItem(position, item));

        MaskingItem storedItem = field.maskingItem(position);
        assertTrue(storedItem instanceof MaskingItem);
        assertSame(item, storedItem);
        assertEquals(position, storedItem.position());
    }

    @Test
    void itemCannotBePlacedOnAnotherGameField() {
        GameField ownerField = new GameField();
        GameField anotherField = new GameField();
        MaskingItem item = createItem(ownerField);

        assertThrows(IllegalArgumentException.class,
                () -> anotherField.addMaskingItem(new CellPosition(2, 2), item));
        assertNull(item.position());
        assertNull(anotherField.maskingItem(new CellPosition(2, 2)));
    }

    @Test
    void twoItemsCannotOccupyTheSameCell() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(5, 5);
        MaskingItem firstItem = createItem(field);
        MaskingItem secondItem = createItem(field);

        assertTrue(field.addMaskingItem(position, firstItem));
        assertFalse(field.addMaskingItem(position, secondItem));

        assertSame(firstItem, field.maskingItem(position));
        assertEquals(position, firstItem.position());
        assertNull(secondItem.position());
    }

    @Test
    void robotCanPickUpMoveWithAndDropEveryVariant() {
        GameField field = new GameField();
        CellPosition start = new CellPosition(3, 3);
        CellPosition nextPosition = start.next(Direction.north());
        Robot robot = new Robot(field, new Battery(field, 10, 8), start);
        MaskingItem item = createItem(field);
        field.addRobot(robot);
        assertTrue(field.addMaskingItem(start, item));

        assertTrue(robot.useMaskingItem());
        assertTrue(robot.isDisguised());
        assertSame(item, robot.maskingItem());
        assertNull(field.maskingItem(start));

        int chargeBeforeMove = robot.amountOfCharge();
        robot.makeMove(Direction.north());

        assertEquals(nextPosition, robot.position());
        assertEquals(chargeBeforeMove - 1, robot.amountOfCharge());
        assertTrue(robot.isDisguised());
        assertSame(item, robot.maskingItem());

        assertTrue(robot.useMaskingItem());
        assertFalse(robot.isDisguised());
        assertNull(robot.maskingItem());
        assertSame(item, field.maskingItem(nextPosition));
    }

    @Test
    void robotCanReplaceOneMaskingItemWithAnotherVariantOfTheSameContract() {
        GameField field = new GameField();
        CellPosition start = new CellPosition(3, 3);
        CellPosition nextPosition = start.next(Direction.north());
        Robot robot = new Robot(field, new Battery(field, 10, 8), start);
        MaskingItem firstItem = createItem(field);
        MaskingItem secondItem = createItem(field);
        field.addRobot(robot);
        assertTrue(field.addMaskingItem(start, firstItem));
        assertTrue(field.addMaskingItem(nextPosition, secondItem));

        assertTrue(robot.useMaskingItem());
        assertSame(firstItem, robot.maskingItem());

        robot.makeMove(Direction.north());
        assertTrue(robot.isDisguised());

        assertTrue(robot.useMaskingItem());
        assertSame(secondItem, robot.maskingItem());
        assertSame(firstItem, field.maskingItem(nextPosition));
        assertTrue(robot.isDisguised());
    }

    @Test
    void clearingFieldRemovesEveryPlacedItem() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(6, 6);
        MaskingItem item = createItem(field);
        assertTrue(field.addMaskingItem(position, item));

        field.clear();

        assertNull(field.maskingItem(position));
        assertNull(item.position());
    }
}
