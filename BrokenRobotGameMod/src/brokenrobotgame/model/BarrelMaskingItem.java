package brokenrobotgame.model;

/** Предмет маскировки: бочка. */
public class BarrelMaskingItem extends MaskingItem {

    public BarrelMaskingItem(GameField field) {
        super(field);
    }

    @Override
    public String displayName() {
        return "бочка";
    }

    @Override
    public String symbol() {
        return "Б";
    }
}
