package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;

/**
 * Общий тип предмета, которым робот может маскироваться.
 * Конкретные предметы задают собственное название и обозначение.
 */
public abstract class MaskingItem {

    private final GameField _field;
    private CellPosition _position;

    protected MaskingItem(GameField field) {
        if (field == null) {
            throw new IllegalArgumentException("Игровое поле не может быть null");
        }
        _field = field;
    }

    public GameField field() {
        return _field;
    }

    /** Позиция предмета; null означает, что он находится у робота. */
    public CellPosition position() {
        return _position;
    }

    public abstract String displayName();

    /** Короткое обозначение для отрисовки в клетке. */
    public abstract String symbol();

    /** Устанавливается игровым полем при размещении или подборе предмета. */
    boolean setPosition(CellPosition position) {
        if (position == null) {
            _position = null;
            return true;
        }
        if (!position.isValid() || _field.maskingItem(position) != null) {
            return false;
        }
        _position = position;
        return true;
    }
}
