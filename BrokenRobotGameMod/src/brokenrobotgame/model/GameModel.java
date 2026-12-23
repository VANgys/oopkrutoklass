package brokenrobotgame.model;

import brokenrobotgame.model.events.RobotActionEvent;
import brokenrobotgame.model.events.RobotActionListener;
import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import java.util.Random;

/**
 * GameModel - абстракция всей игры; генерирует стартовую обстановку; 
 * следит за роботом с целью определения конца игры
 */
public class GameModel {

    /** Сообщение о завершении игры для отображения в интерфейсе. */
    private String _gameOverMessage;

    // ----------------------- Игровое поле и робот на нем ------------------

    /**
     * Игровое поле
     */
    GameField _field = new GameField();

    /**
     * Получить игровое поле
     */
    public GameField field(){
        return _field;
    }

    /**
     * Получить робота на игровом поле
     */
    public Robot robot(){
        return _field.robot();
    }

    /**
     * Получить сообщение о завершении игры; null, если игра продолжается.
     */
    public String gameOverMessage() {
        return _gameOverMessage;
    }

    /**
     * Начать игру
     */
    public void start(){
        // Создаем игровое поле
        generateField();
        
        // Вдруг игра завершилась, еще не начавшись
        identifyGameOver();
        
        // "Следим" за роботом
        _field.robot().addRobotActionListener(new RobotObserver());
    }
    
    // -------------------- Целевая позиция робота --------------------------

    /**
     * Целевая позиция робота
     */
    CellPosition _targetPos;

    /**
     * Получить целевую позицию
     */
    public CellPosition targetPosition(){
        return _targetPos;
    }
    
    // ------------ Задаем обстановку и следим за окончанием игры ------------

    /**
     * Сгенерировать игровое поле
     */
    private void generateField(){
        _field.clear();

        // Обстановка = робот+стены+батарейка на поле+двери

        CellPosition robotPos = new CellPosition(3,3);
        Battery robotBattery = new Battery(_field,15,15);
        // Случайно выбираем один из пяти типов робота прямо здесь.
        Random random = new Random();
        Robot selectedRobot;
        switch (random.nextInt(5)) {
            case 0:
                selectedRobot = new Robot(_field, robotBattery, robotPos);
                break;
            case 1:
                selectedRobot = new RadiationRobot(_field, robotBattery, robotPos);
                break;
            case 2:
                selectedRobot = new TemperatureRobot(_field, robotBattery, robotPos);
                break;
            case 3:
                selectedRobot = new PainterRobot(_field, robotBattery, robotPos);
                break;
            default:
                selectedRobot = new UniversalRobot(_field, robotBattery, robotPos);
                break;
        }
        _field.addRobot(selectedRobot);


        _field.addWall(new MiddlePosition(robot().position(), Direction.east()), new WallPiece(_field));
        _field.addWall(new MiddlePosition(robot().position(), Direction.south()), new WallPiece(_field));
        _field.addWall(new MiddlePosition(new CellPosition(3,4), Direction.east()), new WallPiece(_field));
        Battery outBattery = new Battery(_field, 5, 3);
        _field.addBattery(new CellPosition(2, 1), outBattery);

        // Маскировочные предметы располагаются прямо в клетках и не мешают движению.
        _field.addMaskingItem(new CellPosition(2, 3), new BoxMaskingItem(_field));
        _field.addMaskingItem(new CellPosition(4, 6), new BushMaskingItem(_field));
        _field.addMaskingItem(new CellPosition(7, 7), new BarrelMaskingItem(_field));
        //_field.addBattery(robot().position().next(Direction.south()).next(Direction.south()), outBattery);
        _field.addDoor(new MiddlePosition(new CellPosition(5, 4), Direction.east()), new Door(_field));
        _field.addDoor(new MiddlePosition(new CellPosition(1, 1), Direction.north()), new Door(_field));

        // Целевая позиция рядом с роботом
        _targetPos = robot().position().next(Direction.west());
    }

    /**
     * Проверить, не закончилась ли игра
     */
    private void identifyGameOver(){
        // Не перезаписываем уже показанное сообщение о завершении игры.
        if (_gameOverMessage != null) {
            return;
        }

        if(robot().position().equals(_targetPos))
        {
            _gameOverMessage = "Победа! Робот достиг целевой клетки.";
            System.out.println("You reach target position!!!");
        }
        else if(robot().amountOfCharge()==0)
        {
            _gameOverMessage = "Игра окончена: заряд робота исчерпан.";
            System.out.println("You amount of charge is null!!!");
        }
    }

    /**
     * Класс слушателя за роботом
     */
    private class RobotObserver implements RobotActionListener{

        /** Обработать событие передвижения робота
         *
         * @param e - событие, связанное с передвижением робота
         */
        @Override
        public void robotMakedMove(RobotActionEvent e) {
            identifyGameOver();
        }
    }
}
