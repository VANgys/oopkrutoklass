package brokenrobotgame.model;

/**
 * Маскировочный предмет, внешне похожий на обычную батарейку.
 * Это не Battery, поэтому он не попадает в механизм мерцания BatteryView.
 */
public class BatteryMaskingItem extends MaskingItem {

    private static final int DISPLAY_CHARGE = 5;

    public BatteryMaskingItem(GameField field) {
        super(field);
    }

    @Override
    public String displayName() {
        return "батарейка";
    }

    @Override
    public String displayText() {
        return "Б/" + DISPLAY_CHARGE;
    }
}
