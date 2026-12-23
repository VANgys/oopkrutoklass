package brokenrobotgame.view;

import brokenrobotgame.model.Battery;

/**
 * Представление батарейки на игровом поле.
 * Хранит состояние отображения (видна или скрыта в текущей фазе мерцания),
 * но не влияет на модель батарейки.
 */
public class BatteryView {

    /**
     * Модель батарейки, которую представляет этот объект
     */
    private final Battery _battery;

    /**
     * Видна ли батарейка в текущей фазе мерцания
     */
    private boolean _visible = true;

    /** Конструктор представления батарейки
     *
     * @param battery - модель батарейки
     */
    public BatteryView(Battery battery) {
        _battery = battery;
    }

    /**
     * Получить модель батарейки
     */
    public Battery battery() {
        return _battery;
    }

    /**
     * Проверить, нужно ли сейчас рисовать батарейку
     */
    public boolean isVisible() {
        return _visible;
    }

    /**
     * Переключить фазу мерцания
     */
    public void blink() {
        _visible = !_visible;
    }
}