package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaskingItemTest {

    @Test
    void itemDoesNotBlockMovementAndCanBePickedUp() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 8), new CellPosition(3, 3));
        field.addRobot(robot);
        BoxMaskingItem box = new BoxMaskingItem(field);
        CellPosition itemPosition = new CellPosition(2, 3);

        assertTrue(field.addMaskingItem(itemPosition, box));
        robot.makeMove(Direction.north());

        assertEquals(itemPosition, robot.position());
        assertTrue(robot.useMaskingItem());
        assertTrue(robot.isDisguised());
        assertSame(box, robot.maskingItem());
        assertNull(field.maskingItem(itemPosition));
    }

    @Test
    void disguisedRobotCannotMoveOpenDoorOrUseBattery() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(3, 3);
        Battery robotBattery = new Battery(field, 10, 8);
        Robot robot = new Robot(field, robotBattery, position);
        field.addRobot(robot);

        Door door = new Door(field);
        field.addDoor(new MiddlePosition(position, Direction.north()), door);
        Battery spareBattery = new Battery(field, 12, 10);
        field.addBattery(position, spareBattery);
        field.addMaskingItem(position, new BoxMaskingItem(field));
        robot.useMaskingItem();

        robot.makeMove(Direction.north());
        robot.openCloseDoor(Direction.north());
        robot.useBattery();

        assertEquals(position, robot.position());
        assertFalse(door.isOpen());
        assertEquals(8, robot.amountOfCharge());
        assertSame(spareBattery, field.battery(position));
    }

    @Test
    void robotCanRemoveMaskAndPickUpAnotherItem() {
        GameField field = new GameField();
        CellPosition start = new CellPosition(3, 3);
        Robot robot = new Robot(field, new Battery(field, 10, 8), start);
        field.addRobot(robot);

        BoxMaskingItem box = new BoxMaskingItem(field);
        BushMaskingItem bush = new BushMaskingItem(field);
        field.addMaskingItem(start, box);
        CellPosition nextPosition = new CellPosition(2, 3);
        field.addMaskingItem(nextPosition, bush);

        assertTrue(robot.useMaskingItem());
        assertTrue(robot.isDisguised());

        assertTrue(robot.useMaskingItem());
        assertFalse(robot.isDisguised());
        assertSame(box, field.maskingItem(start));

        robot.makeMove(Direction.north());
        assertEquals(nextPosition, robot.position());
        assertTrue(robot.useMaskingItem());
        assertSame(bush, robot.maskingItem());
        assertNull(field.maskingItem(nextPosition));
    }

    @Test
    void sensorAbilityIsBlockedWhileDisguised() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(3, 3);
        RadiationRobot robot = new RadiationRobot(field, new Battery(field, 10, 8), position);
        field.addRobot(robot);
        field.addMaskingItem(position, new BarrelMaskingItem(field));
        robot.useMaskingItem();

        assertThrows(IllegalStateException.class, robot::measureRadiation);
    }

    @Test
    void clearRemovesMaskingItemsFromField() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(5, 5);
        BoxMaskingItem box = new BoxMaskingItem(field);
        field.addMaskingItem(position, box);

        field.clear();

        assertNull(field.maskingItem(position));
        assertNull(box.position());
    }
}
