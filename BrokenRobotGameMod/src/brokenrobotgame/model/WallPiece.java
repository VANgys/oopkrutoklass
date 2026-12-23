package brokenrobotgame.model;

import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;

/**
 * Участок стены длиной не более одной ячейки
 */
public class WallPiece
{
    // ------------------- Устанавливаем связь с игровым полем -----------------

    /**
     * Игровое поле
     */
    private GameField _field;

    /** Конструктор участка стены
     *
     * @param field - игровое поле
     */
    public WallPiece(GameField field) {
        _field = field;
    }

    /**
     * Удалить стену с игрового поля
     */
    void removeFromField() {
        _field = null;
        _position = null;
    }

    // ----------------------- Позиция стены -------------------------

    /**
     * Позиция стены
     */
    private MiddlePosition _position;

    /**
     * Получить позицию стены
     */
    public MiddlePosition position() { return _position; }

    /** Установить позицию стены
     *
     * @param pos - позиция
     * @return успешность установления позиции
     */
    boolean setPosition(MiddlePosition pos){
        if(!_field.isWall(pos) && (_field.door(pos) == null))    // позиция свободна
        {
            _position = pos;
            return true;
        }
        
        return false;
    }
    
    // ----------------------- Ориентация стены -------------------------

    public  static final int VERTICAL = 1; 
    public  static final int HORIZONTAL = 2;

    /** Получить ориентацию стены
     *
     * @return ориентация стены
     * @throws RuntimeException если у стены некорректная ориентация
     */
    public int orientation()
    {
        Direction direct = position().direction();

        if(direct.equals(Direction.south()) || direct.equals(Direction.north()))   return VERTICAL;
        if(direct.equals(Direction.west()) || direct.equals(Direction.east()))     return HORIZONTAL;

        throw new RuntimeException("Некорректная ориентация у стены");
    }

    /** Эквивалентность двух участков стены
     *
     * @param other второй участок стены (другой объект)
     * @return true - участки равны, false - нет
     */
    @Override
    public boolean equals(Object other){
        if (other instanceof WallPiece) {
            WallPiece otherWallPiece = (WallPiece)other;
            return (_field == otherWallPiece._field) && _position.equals(otherWallPiece._position);
        }

        return false;
    }

}
