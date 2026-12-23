package brokenrobotgame.model;

/** Предмет маскировки: садовый куст. */
public class BushMaskingItem extends MaskingItem {

    public BushMaskingItem(GameField field) {
        super(field);
    }

    @Override
    public String displayName() {
        return "куст";
    }

    @Override
    public String symbol() {
        return "К";
    }
}
