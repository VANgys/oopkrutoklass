package brokenrobotgame.model;

import brokenrobotgame.model.navigation.CellPosition;

/**
 * Battery - обладает зарядом, который может отдавать другим устройствам
 */
public class Battery {

    // ---------------- После уничтожения батареи, доступ к ней запрещен -----------------

    /**
     * Уничтожена ли батарея
     */
    private boolean _isDestroy = false;

    /**
     * Уничтожить батарею
     */
    public void destroy() {
        _amountOfCharge = 0;
        _isDestroy = true;
    }
    
    // ------------------- Устанавливаем связь с игровым полем -----------------

    /**
     * Игровое поле
     */
    private final GameField _field;

    // ----------------------- Емкость и заряд батареи -------------------------

    /**
     * Емкость батареи в условных единицах
     */
    private int _chargeCapacity = 100;

    /**
     * Заряд батареи в условных единицах
     */
    private int _amountOfCharge = _chargeCapacity;

    /** Конструктор по полю, емкости и заряду
     *
     * @param field - игровое поле
     * @param capacity - емкость батареи
     * @param amount - заряд батареи
     * @throws IllegalArgumentException если заряд больше емкости батареи
     */
    public Battery(GameField field, int capacity, int amount) {
        if(amount > capacity) {
            throw new IllegalArgumentException("Заряд больше емкости батареи");
        }
        
        _field = field;
        _chargeCapacity = capacity;
        _amountOfCharge = amount;
    }

    /** Получить емкость батареи
     *
     * @throws RuntimeException если батарея уничтожена
     */
    public int chargeCapacity(){
        if (_isDestroy) {
            throw new RuntimeException("Батарея уничтожена");
        }
        return _chargeCapacity;
    }

    /** Получить заряд батареи
     *
     * @throws RuntimeException если батарея уничтожена
     */
    public int amountOfCharge(){
        return _amountOfCharge;
    }

    /** Уменьшить заряд батареи
     *
     * @param delta - вычитаемое значение
     * @throws RuntimeException если батарея уничтожена
     * @throws IllegalArgumentException если вычитаемое значение < 0
     */
    public void reduceCharge(int delta){
        if (_isDestroy) {
            throw new RuntimeException("Батарея уничтожена");
        }
        if (delta < 0){
            throw new IllegalArgumentException("Нельзя вычесть отрицательный заряд");
        }

        _amountOfCharge -= delta;
        if(_amountOfCharge < 0) { _amountOfCharge = 0; }
    }
    
    
    // ----------------------- Позиция батарейки -------------------------

    /**
     * Позиция батарейки
     */
    CellPosition _position;

    /** Получить позицию батареи
     *
     * @throws RuntimeException если батарея уничтожена
     */
    public CellPosition position(){
        if (_isDestroy) {
            throw new RuntimeException("Батарея уничтожена");
        }
        return _position;
    }

    /** Установить позицию батареи
     *
     * @param pos - позиция
     * @return true - удалось установить, false - нет
     * @throws RuntimeException если батарея уничтожена
     */
    boolean setPosition(CellPosition pos){
        if (_isDestroy) {
            throw new RuntimeException("Батарея уничтожена");
        }

        boolean success;
        
        if(pos == null) {   // Если батарейка вне поля
            _position = null;
            success = true;
        }
        else if(_field.battery(pos) != null) {  // Иначе если позиция уже занята другой батарейкой
            success = false;
        }
        else {  // Иначе (позиция свободна)
            _position = pos;
            success = true;
        }
        
        return success;
    }
}
