package brokenrobotgame.model;

/** Маскировочный предмет в виде камня. */
public class RockMaskingItem extends MaskingItem {

    public RockMaskingItem(GameField field) {
        super(field);
    }

    @Override
    public String displayName() {
        return "камень";
    }

    @Override
    public String displayText() {
        return "К";
    }
}
