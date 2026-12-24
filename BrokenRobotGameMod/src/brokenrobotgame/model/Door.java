package brokenrobotgame.model;

import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;

/**
 * Door - чтобы пройти робот должен открыть дверь
 */
public class Door {

    // ------------------- Устанавливаем связь с игровым полем -----------------

    /**
     * Игровое поле
     */
    private GameField _field;

    /** Конструктор двери
     *
     * @param field - игровое поле
     */
    public Door(GameField field) {
        _field = field;
    }

    /**
     * Удалить дверь с игрового поля
     */
    void removeFromField() {
        _field = null;
        _position = null;
    }

    // ----------------------- Позиция двери -------------------------

    /**
     * Позиция двери
     */
    private MiddlePosition _position;

    /**
     * Получить позицию двери
     */
    public MiddlePosition position(){
        return _position;
    }

    /** Установить позицию двери
     *
     * @param pos - позиция
     * @return успешность установления позиции
     */
    boolean setPosition(MiddlePosition pos){
        if((!_field.isWall(pos)) && (_field.door(pos) == null))  // позиция свободна
        {
            _position = pos;
            return true;
        }
        
        return false;
    }
    
    // ----------------------- Ориентация двери -------------------------
    
    public  static final int VERTICAL = 1; 
    public  static final int HORIZONTAL = 2;

    /** Получить ориентацию двери
     *
     * @return ориентация двери
     * @throws RuntimeException если у двери некорректная ориентация
     */
    public int orientation()
    {
        Direction direct = position().direction();

        if(direct.equals(Direction.south()) || direct.equals(Direction.north()))   return VERTICAL;
        if(direct.equals(Direction.west()) || direct.equals(Direction.east()))     return HORIZONTAL;

        throw new RuntimeException("Некорректная ориентация у двери");
    }  
    
    // ---------------------- Открывание/закрывание двери ----------------------

    /**
     * Флаг: является ли дверь открытой
     */
    private boolean _isOpen = false;

    /**
     * Открыть дверь
     */
    public void open(){
        _isOpen = true;
    }
    /**
     * Закрыть дверь
     */
    public void close(){
        _isOpen = false;
    }

    /** Проверить, является ли дверь открытой
     *
     * @return true - открыта, false - закрыта
     */
    public boolean isOpen(){
        return _isOpen;
    }

    /** Эквивалентность двух дверей
     *
     * @param other вторая дверь (другой объект)
     * @return true - двери равны, false - нет
     */
    @Override
    public boolean equals(Object other){
        if (other instanceof Door) {
            Door otherDoor = (Door)other;
            return (_field == otherDoor._field) && _position.equals(otherDoor._position) && (isOpen() == otherDoor.isOpen());
        }

        return false;
    }
}
