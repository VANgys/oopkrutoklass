package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaskingItemTest {

    @Test
    void maskingItemsHaveDifferentPolymorphicAppearances() {
        GameField field = new GameField();
        MaskingItem battery = new BatteryMaskingItem(field);
        MaskingItem rock = new RockMaskingItem(field);

        assertEquals("батарейка", battery.displayName());
        assertEquals("Б/5", battery.displayText());
        assertEquals("камень", rock.displayName());
        assertEquals("К", rock.displayText());
    }

    @Test
    void itemDoesNotBlockMovementAndCanBePickedUp() {
        GameField field = new GameField();
        Robot robot = new Robot(field, new Battery(field, 10, 8), new CellPosition(3, 3));
        field.addRobot(robot);

        CellPosition itemPosition = new CellPosition(2, 3);
        BatteryMaskingItem item = new BatteryMaskingItem(field);
        assertTrue(field.addMaskingItem(itemPosition, item));

        robot.makeMove(Direction.north());

        assertEquals(itemPosition, robot.position());
        assertTrue(robot.useMaskingItem());
        assertTrue(robot.isDisguised());
        assertSame(item, robot.maskingItem());
        assertNull(field.maskingItem(itemPosition));
    }

    @Test
    void disguisedRobotCanMoveButCannotPerformOtherActions() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(3, 3);
        UniversalRobot robot = new UniversalRobot(field, new Battery(field, 10, 8), position);
        field.addRobot(robot);

        Door door = new Door(field);
        field.addDoor(new MiddlePosition(position, Direction.east()), door);
        Battery spareBattery = new Battery(field, 12, 10);
        field.addBattery(position, spareBattery);
        field.addMaskingItem(position, new BatteryMaskingItem(field));
        assertTrue(robot.useMaskingItem());

        robot.openCloseDoor(Direction.east());
        robot.useBattery();
        assertThrows(IllegalStateException.class, robot::measureRadiation);
        assertThrows(IllegalStateException.class, robot::measureTemperature);
        assertThrows(IllegalStateException.class, robot::paintCurrentCell);

        assertFalse(door.isOpen());
        assertSame(spareBattery, field.battery(position));
        assertEquals(8, robot.amountOfCharge());

        robot.makeMove(Direction.north());
        assertEquals(new CellPosition(2, 3), robot.position());
        assertEquals(7, robot.amountOfCharge());
        assertTrue(robot.isDisguised());
    }

    @Test
    void robotCanChangeMaskAndLeavesPreviousItemOnTheGround() {
        GameField field = new GameField();
        CellPosition start = new CellPosition(3, 3);
        CellPosition next = new CellPosition(2, 3);
        Robot robot = new Robot(field, new Battery(field, 10, 8), start);
        field.addRobot(robot);

        BatteryMaskingItem battery = new BatteryMaskingItem(field);
        RockMaskingItem rock = new RockMaskingItem(field);
        field.addMaskingItem(start, battery);
        field.addMaskingItem(next, rock);

        assertTrue(robot.useMaskingItem());
        assertSame(battery, robot.maskingItem());

        robot.makeMove(Direction.north());
        assertTrue(robot.isDisguised());

        assertTrue(robot.useMaskingItem());
        assertSame(rock, robot.maskingItem());
        assertSame(battery, field.maskingItem(next));
        assertTrue(robot.isDisguised());
    }

    @Test
    void pressingMaskActionWithoutGroundItemDropsCurrentMask() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(3, 3);
        Robot robot = new Robot(field, new Battery(field, 10, 8), position);
        field.addRobot(robot);

        RockMaskingItem rock = new RockMaskingItem(field);
        field.addMaskingItem(position, rock);
        assertTrue(robot.useMaskingItem());

        assertTrue(robot.useMaskingItem());
        assertFalse(robot.isDisguised());
        assertSame(rock, field.maskingItem(position));
    }

    @Test
    void clearRemovesMaskingItemsFromField() {
        GameField field = new GameField();
        CellPosition position = new CellPosition(5, 5);
        BatteryMaskingItem item = new BatteryMaskingItem(field);
        assertTrue(field.addMaskingItem(position, item));

        field.clear();

        assertNull(field.maskingItem(position));
        assertNull(item.position());
    }
}
