package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;

/**
 * Общий абстрактный тип предмета, которым робот может маскироваться.
 * Конкретные виды предметов определяют своё название и строку отображения.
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

    /** Позиция предмета; null означает, что предмет находится у робота. */
    public CellPosition position() {
        return _position;
    }

    public abstract String displayName();

    /** Текст, которым предмет рисуется внутри клетки. */
    public abstract String displayText();

    /** Устанавливается игровым полем при размещении или снятии с поля. */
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
