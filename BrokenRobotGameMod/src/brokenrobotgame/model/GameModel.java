package brokenrobotgame.model;

import brokenrobotgame.model.events.RobotActionEvent;
import brokenrobotgame.model.events.RobotActionListener;
import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import java.util.Random;

/**
 * GameModel - àáñòðàêöèÿ âñåé èãðû; ãåíåðèðóåò ñòàðòîâóþ îáñòàíîâêó; 
 * ñëåäèò çà ðîáîòîì ñ öåëüþ îïðåäåëåíèÿ êîíöà èãðû
 */
public class GameModel {

    // ----------------------- Èãðîâîå ïîëå è ðîáîò íà íåì ------------------

    /**
     * Èãðîâîå ïîëå
     */
    GameField _field = new GameField();

    /**
     * Ïîëó÷èòü èãðîâîå ïîëå
     */
    public GameField field(){
        return _field;
    }

    /**
     * Ïîëó÷èòü ðîáîòà íà èãðîâîì ïîëå
     */
    public Robot robot(){
        return _field.robot();
    }

    /**
     * Íà÷àòü èãðó
     */
    public void start(){
        _gameOver = false;
        generateField();
        System.out.println("New game started. Robot: " + robot().getClass().getSimpleName());
        identifyGameOver();
        _field.robot().addRobotActionListener(new RobotObserver());
    }

    // -------------------- Öåëåâàÿ ïîçèöèÿ ðîáîòà --------------------------

    /**
     * Öåëåâàÿ ïîçèöèÿ ðîáîòà
     */
    CellPosition _targetPos;

    private boolean _gameOver;

    /**
     * Ïîëó÷èòü öåëåâóþ ïîçèöèþ
     */
    public CellPosition targetPosition(){
        return _targetPos;
    }
    
    // ------------ Çàäàåì îáñòàíîâêó è ñëåäèì çà îêîí÷àíèåì èãðû ------------

    /**
     * Ñãåíåðèðîâàòü èãðîâîå ïîëå
     */
    private void generateField(){
        _field.clear();

        // Îáñòàíîâêà = ðîáîò+ñòåíû+áàòàðåéêà íà ïîëå+äâåðè

        CellPosition robotPos = new CellPosition(3,3);
        Battery robotBattery = new Battery(_field,15,15);

        Robot selectedRobot;
        switch (new Random().nextInt(5)) {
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
        //_field.addBattery(robot().position().next(Direction.south()).next(Direction.south()), outBattery);
        _field.addDoor(new MiddlePosition(new CellPosition(5, 4), Direction.east()), new Door(_field));
        _field.addDoor(new MiddlePosition(new CellPosition(1, 1), Direction.north()), new Door(_field));

        // Öåëåâàÿ ïîçèöèÿ ðÿäîì ñ ðîáîòîì
        _targetPos = robot().position().next(Direction.west());
    }

    /**
     * Ïðîâåðèòü, íå çàêîí÷èëàñü ëè èãðà
     */
    private void identifyGameOver(){
        if (_gameOver) {
            return;
        }

        if(robot().position().equals(_targetPos)) {
            _gameOver = true;
            System.out.println("You reached the target position. You win!");
        }
        else if(robot().amountOfCharge() == 0) {
            _gameOver = true;
            System.out.println("The robot has run out of charge. Game over.");
        }
    }

    /**
     * Êëàññ ñëóøàòåëÿ çà ðîáîòîì
     */
    private class RobotObserver implements RobotActionListener{

        /** Îáðàáîòàòü ñîáûòèå ïåðåäâèæåíèÿ ðîáîòà
         *
         * @param e - ñîáûòèå, ñâÿçàííîå ñ ïåðåäâèæåíèåì ðîáîòà
         */
        @Override
        public void robotMakedMove(RobotActionEvent e) {
            identifyGameOver();
        }
    }
}
