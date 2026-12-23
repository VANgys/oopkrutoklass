package brokenrobotgame.model.events;

import java.util.EventListener;

/**
 * Интерфейс слушателя событий робота
 */
public interface RobotActionListener extends EventListener {

    /** Метод обработки сообщения о перемещении робота
     *
     * @param e - событие, связанное с перемещением робота
     */
    void robotMakedMove(RobotActionEvent e);
}
