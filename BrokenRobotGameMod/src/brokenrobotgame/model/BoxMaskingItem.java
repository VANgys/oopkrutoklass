package brokenrobotgame.model;

/** Предмет маскировки: картонная коробка. */
public class BoxMaskingItem extends MaskingItem {

    public BoxMaskingItem(GameField field) {
        super(field);
    }

    @Override
    public String displayName() {
        return "коробка";
    }

    @Override
    public String symbol() {
        return "Я";
    }
}
