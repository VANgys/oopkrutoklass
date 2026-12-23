package brokenrobotgame.model;

import brokenrobotgame.model.events.RobotActionEvent;
import brokenrobotgame.model.events.RobotActionListener;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import brokenrobotgame.model.navigation.CellPosition;
import java.util.ArrayList;

/**
 * Robot - может передвигаться по полю, если имеется заряд внутренней батарейки; 
 * самостоятельно определяет, куда может ходить; может использовать батарейки,
 * находящиеся в поле
 */
public class Robot
{
    /** Название базовой версии робота для интерфейса. */
    public String typeName() {
        return "Обычный робот";
    }
    // ------------------- Устанавливаем связь с игровым полем -----------------

    /**
     *  Игровое поле
     */
    private GameField _field;

    /**
     * Получить игровое поле
     */
    public GameField field() {
        return _field;
    }

    /** Удалить робота с игрового поля
     *
     * @throws RuntimeException если метод вызывает не игровое поле
     */
    public void removeFromField() {
        if (_field == null) {
            return;
        }
        if (_field.robot() != null) {
            throw new RuntimeException("Робот не может сам у себя удалить поле");
        }
        _field = null;
        _position = null;
        _maskingItem = null;
        _listeners.clear();
    }

    /** Конструктор робота (позиция и батарея по умолчанию)
     *
     * @param field - игровое поле
     */
    public Robot(GameField field) {
        this(field, new Battery(field, 5,5), new CellPosition(1,1));
    }

    /** Конструктор робота
     *
     * @param field - игровое поле
     * @param battery - батарея
     * @param position - позиция
     */
    public Robot(GameField field, Battery battery, CellPosition position) {
        _field = field;
        _battery = battery;
        _position = position;
    }
  
    // ------------------- Робот "питается" от батарейки и может их менять -----------------

    /**
     * Батарея робота
     */
    private Battery _battery;

    /** Использовать батарею
     *
     * @throws RuntimeException если нет батарейки возле робота
     */
    public void useBattery() {
        if (isDisguised()) {
            return;
        }
        Battery newBattery = _field.battery(_position);

        // Новая батарейка должна находиться рядом с роботом или быть вне поля
        if(newBattery == null) {
            throw new RuntimeException("Батарейка должна находиться рядом с роботом");
        }
               
        // Уничтожаем старую батарейку
        _battery.destroy();
        
        // Вставляем батарейку в робота
        _battery = newBattery;
        _field.removeBattery(newBattery);
        
        // Генерируем событие
        fireRobotAction();
    }

    /**
     * Получить количество заряда
     */
    public int amountOfCharge(){ return _battery.amountOfCharge(); }

    // ------------------- Маскировка -------------------

    /** Предмет, которым робот в данный момент маскируется. */
    private MaskingItem _maskingItem;

    /** Проверяет, замаскирован ли робот. */
    public boolean isDisguised() {
        return _maskingItem != null;
    }

    /** Возвращает предмет маскировки или null, если робот не замаскирован. */
    public MaskingItem maskingItem() {
        return _maskingItem;
    }

    /**
     * Подобрать предмет в текущей клетке, снять маскировку или заменить предмет.
     * Если в клетке нет другого предмета, текущий предмет оставляется на поле.
     *
     * @return true, если состояние маскировки изменилось
     */
    public boolean useMaskingItem() {
        if (_field == null || _position == null) {
            return false;
        }

        MaskingItem itemAtPosition = _field.maskingItem(_position);
        if (itemAtPosition == null) {
            if (_maskingItem == null || !_field.addMaskingItem(_position, _maskingItem)) {
                return false;
            }
            _maskingItem = null;
        } else {
            if (!_field.removeMaskingItem(itemAtPosition)) {
                return false;
            }

            MaskingItem previousItem = _maskingItem;
            _maskingItem = itemAtPosition;

            if (previousItem != null && !_field.addMaskingItem(_position, previousItem)) {
                _maskingItem = previousItem;
                _field.addMaskingItem(_position, itemAtPosition);
                return false;
            }
        }

        fireRobotAction();
        return true;
    }

    /** Запрещает умения, которые нельзя применять во время маскировки. */
    protected void ensureNotDisguised() {
        if (isDisguised()) {
            throw new IllegalStateException(
                    "Замаскированный робот не может выполнять другие действия");
        }
    }

    /**
     * Получить емкость батареи
     */
    public int chargeCapacity(){ return _battery.chargeCapacity(); }

    /** Уменьшить количество заряда
     *
     * @param delta - вычитаемое значение
     */
    protected void reduceCharge(int delta){
        _battery.reduceCharge(delta);

        if (_battery.amountOfCharge() == 0) {
            _battery.destroy();
        }
    }

    // ------------------- Робот может открывать и закрывать двери -----------------

    /** Открыть/закрыть дверь
     *
     * @param direct - направление
     */
    public void openCloseDoor(Direction direct) {
        // робот должен иметь заряд
        if(amountOfCharge() > 0 && !isDisguised()) {

            Door door = _field.door(new MiddlePosition(this._position, direct));
            // перед роботом дверь
            if(door != null) {
                // Открыть или закрыть дверь
                if (door.isOpen()) {
                    door.close();
                } else {
                    door.open();
                }

                // Используем заряд
                reduceCharge(1);

                // Генерируем событие
                fireRobotAction();
            }
        }    
    }
    
    // ------------------- Позиция робота -----------------

    /**
     * Позиция робота
     */
    private CellPosition _position;

    /**
     * Получить позицию робота
     */
    public CellPosition position(){
        return _position;
    }

    /** Установить позицию робота
     *
     * @param pos - новая позиция
     * @return успешность установки
     */
    protected boolean setPosition(CellPosition pos){
        _position = pos;
        return true;
    }
	

    // ------------------- Двигаем робота -----------------

    /** Двинуть робота в заданном направлении
     *
     * @param direct - направление движения
     */
    public void makeMove(Direction direct) {
        // робот должен иметь заряд
        if(amountOfCharge() > 0 && !isDisguised()) {

            // роботу есть куда ходить и ему ничего не мешает
            if(moveIsPossible(direct)) {

                // Перемещаемся в другую клетку
                setPosition(position().next(direct));
                // Используем заряд
                reduceCharge(1);
                // Генерируем событие
                fireRobotAction();
            }
        }    
    }

    /** Проверяет, возможно ли движение в заданном направлении
     *
     * @param direct - направление
     * @return true - движение возможно, false - нет
     */
    private boolean moveIsPossible(Direction direct){
        // поле уже закончилось
        if(!position().hasNext(direct)) { return false; }

        MiddlePosition nextMiddlePos = new MiddlePosition(position(), direct);        
        
        // встретилась стена
        if(_field.isWall(nextMiddlePos)) { return false; }

        // встретилась закрытая дверь
        Door door = _field.door(nextMiddlePos);
        if(door != null && !door.isOpen()) { return false; }

        return true;
    }
    
    // ---------------------- Порождает события -----------------------------

    /**
     * Список слушателей робота
     */
    private final ArrayList<RobotActionListener> _listeners = new ArrayList<>();

    /** Присоединяет слушателя роботу
     *
     * @param l - слушатель
     * @throws IllegalArgumentException если такой слушатель уже добавлен
     */
    public void addRobotActionListener(RobotActionListener l) {
        if (_listeners.contains(l)) {
            throw new IllegalArgumentException("Такой слушатель уже добавлен");
        }

        _listeners.add(l);
    }

    /** Отсоединяет слушателя
     *
     * @param l - слушатель
     * @throws IllegalArgumentException если такого слушателя нет в списке слушателей
     */
    public void removeRobotActionListener(RobotActionListener l) {
        if (!_listeners.contains(l)) {
            throw new IllegalArgumentException("Такого слушателя нет");
        }

        _listeners.remove(l);
    }

    /**
     * Оповещает слушателей о событии
     */
    protected void fireRobotAction() {
        RobotActionEvent event = new RobotActionEvent(this);

        for (RobotActionListener listener : _listeners) {
            listener.robotMakedMove(event);
        }
    }
}