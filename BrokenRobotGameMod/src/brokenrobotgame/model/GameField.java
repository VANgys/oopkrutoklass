package brokenrobotgame.model;

import brokenrobotgame.model.navigation.MiddlePosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.WallPiece;
import java.util.ArrayList;


/**
 * GameField - абстракция поля, состоящего из ячеек;  
 * контейнер для игровых юнитов (робота, стен и батареек)
 */
public class GameField {

    // ------------------------------ Размеры ---------------------------

    /**
     * Конструктор игрового поля с роботом в позиции по умолчанию
     */
    private boolean[][] _paintedCells;

    public GameField (){
        setSize(10, 10);
    }

    /** Задать размеры игрового поля
     *
     * @param width - ширина
     * @param height - высота
     */
    public final void setSize(int width, int height) {
        CellPosition.setHorizontalRange(1, width);
        CellPosition.setVerticalRange(1, height);
        _paintedCells = new boolean[height + 1][width + 1];
    }

    /** Закрашивает клетку. Возвращает false, если она уже была закрашена. */
    public boolean paintCell(CellPosition position) {
        if (position == null || !position.isValid()) {
            throw new IllegalArgumentException("Некорректная позиция клетки");
        }
        int row = position.row();
        int column = position.column();
        if (_paintedCells[row][column]) {
            return false;
        }
        _paintedCells[row][column] = true;
        return true;
    }

    /** Проверяет, закрашена ли указанная клетка. */
    public boolean isCellPainted(CellPosition position) {
        if (position == null || !position.isValid()) {
            return false;
        }
        return _paintedCells[position.row()][position.column()];
    }

    /**
     * Получить ширину поля
     */
    public int width() {
        return CellPosition.horizontalRange().length();
    }

    /**
     * Получить высоту поля
     */
    public int height() {
        return CellPosition.verticalRange().length();
    }
	
    // ---------------------------- Робот ----------------------------

    /**
     * Робот
     */
    private Robot _robot;

    /**
     * Получить робота
     */
    public Robot robot(){
        return _robot;
    }

    /** Добавить робота на поле
     *
     * @throws RuntimeException если робот уже есть на поле
     */
    public void addRobot() {
        addRobot(new Robot(this));
    }

    /** Добавить робота с заданными параметрами на поле
     *
     * @param pos - позиция
     * @param bat - батарея
     * @throws RuntimeException если робот уже есть на поле
     */
    public void addRobot(CellPosition pos, Battery bat) {
        addRobot(new Robot(this, bat, pos));
    }

    /** Устанавливает на поле экземпляр любого класса-наследника Robot. */
    public void addRobot(Robot robot) {
        if (robot == null) {
            throw new IllegalArgumentException("Робот не может быть null");
        }
        if (robot.field() != this) {
            throw new IllegalArgumentException("Робот создан для другого игрового поля");
        }
        if (_robot == robot) {
            return;
        }
        if (_robot != null) {
            removeRobot();
        }
        _robot = robot;
    }

    /**
     * Удалить робота с поля
     */
    public void removeRobot() {
        if (_robot != null) {
            Robot tmp = _robot;
            _robot = null;
            tmp.removeFromField();
        }
    }
	
    // ---------------------------- Стены ----------------------------

    /**
     * Список стен на поле
     */
    private final ArrayList<WallPiece> _wallPool = new ArrayList<>();

    /** Есть ли стена на заданной позиции
     *
     * @param pos - позиция между клетками
     * @return true - стена есть, false - нет
     */
    public boolean isWall(MiddlePosition pos){
        for (WallPiece obj : _wallPool)
        {
            if(obj.position().equals(pos)) { return true; }
        }
        
        return false;
    }

    /** Добавить стену на поле
     *
     * @param pos - позиция между клетками
     * @param obj - стена
     * @return true - стена успешно добавлена, false - не удалось добавить
     */
    public boolean addWall(MiddlePosition pos, WallPiece obj){
        boolean success = obj.setPosition(pos);
        
        if(success) { _wallPool.add(obj); }
        
        return success;
    }

    // ---------------------------- Двери ----------------------------

    /**
     * Список дверей на поле
     */
    private final ArrayList<Door> _doorPool = new ArrayList<>();

    /** Получить дверь с заданной позиции
     *
     * @param pos - позиция между клетками
     * @return дверь в заданной позиции (null если двери нет)
     */
    public Door door(MiddlePosition pos){
        for (Door obj : _doorPool) {
            if(obj.position().equals(pos)) { return obj; }
        }
        
        return null;
    }

    /** Добавить дверь в заданную позицию
     *
     * @param pos - позиция между клетками
     * @param obj - дверь
     * @return true - дверь успешно добавлена, false - не удалось добавить
     */
    public boolean addDoor(MiddlePosition pos, Door obj){
        boolean success = obj.setPosition(pos);
        
        if(success) { _doorPool.add(obj); }
        
        return success;
    }
    
    // ---------------------------- Батарейки ----------------------------

    /**
     * Список батарей на поле
     */
    private final ArrayList<Battery> _batteryPool = new ArrayList<>();

    /** Получить батарейку с заданной позиции
     *
     * @param pos - позиция на поле
     * @return батарейка в заданной позиции (null если батарейки нет)
     */
    public Battery battery(CellPosition pos){
        for (Battery obj : _batteryPool)
        {
            if(obj.position().equals(pos)) { return obj; }
        }
        
        return null;
    }

    /** Добавить батарею в заданную позицию
     *
     * @param pos - позиция на поле
     * @param obj - батарея
     * @return true - батарея успешно добавлена, false - не удалось добавить
     */
    public boolean addBattery(CellPosition pos, Battery obj){
        boolean success = obj.setPosition(pos);
        
        if(success) { _batteryPool.add(obj); }
        
        return success;
    }

    /** Удалить батарею с поля
     *
     * @param obj - батарея
     * @return true - батарея успешно удалена, false - не удалось удалить
     */
    public boolean removeBattery(Battery obj){
        boolean success = _batteryPool.remove(obj);
        
        if(success) { obj.setPosition(null); }
        
        return success;
    }
    
    // ---------------------- Предметы маскировки ----------------------

    /** Список предметов маскировки, находящихся на поле. */
    private final ArrayList<MaskingItem> _maskingItemPool = new ArrayList<>();

    /** Получить предмет маскировки в указанной клетке или null. */
    public MaskingItem maskingItem(CellPosition pos) {
        if (pos == null || !pos.isValid()) {
            return null;
        }
        for (MaskingItem item : _maskingItemPool) {
            if (item.position() != null && item.position().equals(pos)) {
                return item;
            }
        }
        return null;
    }

    /** Разместить предмет маскировки в клетке. */
    public boolean addMaskingItem(CellPosition pos, MaskingItem item) {
        if (pos == null || !pos.isValid()) {
            throw new IllegalArgumentException("Некорректная позиция предмета маскировки");
        }
        if (item == null) {
            throw new IllegalArgumentException("Предмет маскировки не может быть null");
        }
        if (item.field() != this) {
            throw new IllegalArgumentException("Предмет создан для другого игрового поля");
        }
        if (_maskingItemPool.contains(item) || item.position() != null) {
            return false;
        }

        boolean success = item.setPosition(pos);
        if (success) {
            _maskingItemPool.add(item);
        }
        return success;
    }

    /** Убрать предмет маскировки с поля (например, когда робот его подбирает). */
    public boolean removeMaskingItem(MaskingItem item) {
        boolean success = _maskingItemPool.remove(item);
        if (success) {
            item.setPosition(null);
        }
        return success;
    }

    // ---------------------------- Очистка ----------------------------

    /**
     * Очистить поле
     */
    public void clear() {
        for (WallPiece wall : _wallPool) {
            wall.removeFromField();
        }
        for (Door door : _doorPool) {
            door.removeFromField();
        }
        for (Battery battery : _batteryPool) {
            battery.setPosition(null);
        }
        for (MaskingItem item : _maskingItemPool) {
            item.setPosition(null);
        }

        _maskingItemPool.clear();
        _doorPool.clear();
        _wallPool.clear();
        _batteryPool.clear();

        for (int row = 0; row < _paintedCells.length; row++) {
            java.util.Arrays.fill(_paintedCells[row], false);
        }

        if (_robot != null) {
            removeRobot();
        }
    }

    /** Удалить стену с поля
     *
     * @param wall - стена
     * @return успешность удаления
     */
    public boolean removeWall(WallPiece wall) {
        boolean success = _wallPool.remove(wall);
        if (success) {
            wall.removeFromField();
        }
        return success;
    }

    /** Удалить дверь с поля
     *
     * @param door - дверь
     * @return успешность удаления
     */
    public boolean removeDoor(Door door) {
        boolean success = _doorPool.remove(door);
        if (success) {
            door.removeFromField();
        }
        return success;
    }

}