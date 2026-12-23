package brokenrobotgame.model;

import brokenrobotgame.model.navigation.MiddlePosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.WallPiece;
import java.util.ArrayList;


/**
 * GameField - àáñòðàêöèÿ ïîëÿ, ñîñòîÿùåãî èç ÿ÷ååê;  
 * êîíòåéíåð äëÿ èãðîâûõ þíèòîâ (ðîáîòà, ñòåí è áàòàðååê)
 */
public class GameField {

    // ------------------------------ Ðàçìåðû ---------------------------

    /**
     * Êîíñòðóêòîð èãðîâîãî ïîëÿ ñ ðîáîòîì â ïîçèöèè ïî óìîë÷àíèþ
     */
    public GameField (){
        setSize(10, 10);
    }

    /** Çàäàòü ðàçìåðû èãðîâîãî ïîëÿ
     *
     * @param width - øèðèíà
     * @param height - âûñîòà
     */
    public final void setSize(int width, int height) {
        CellPosition.setHorizontalRange(1, width);
        CellPosition.setVerticalRange(1, height);
    }

    /**
     * Ïîëó÷èòü øèðèíó ïîëÿ
     */
    public int width() {
        return CellPosition.horizontalRange().length();
    }

    /**
     * Ïîëó÷èòü âûñîòó ïîëÿ
     */
    public int height() {
        return CellPosition.verticalRange().length();
    }
	
    // ---------------------------- Ðîáîò ----------------------------

    /**
     * Ðîáîò
     */
    private Robot _robot;

    /**
     * Ïîëó÷èòü ðîáîòà
     */
    public Robot robot(){
        return _robot;
    }

    /** Äîáàâèòü ðîáîòà íà ïîëå
     *
     * @throws RuntimeException åñëè ðîáîò óæå åñòü íà ïîëå
     */
    public void addRobot() {
        if (_robot != null) {
            removeRobot();
        }
        _robot = new Robot(this);
    }

    /** Äîáàâèòü ðîáîòà ñ çàäàííûìè ïàðàìåòðàìè íà ïîëå
     *
     * @param pos - ïîçèöèÿ
     * @param bat - áàòàðåÿ
     * @throws RuntimeException åñëè ðîáîò óæå åñòü íà ïîëå
     */
    public void addRobot(CellPosition pos, Battery bat) {
        if (_robot != null) {
            removeRobot();
        }
        _robot = new Robot(this, bat, pos);
    }

    /**
     * Óäàëèòü ðîáîòà ñ ïîëÿ
     */
    /**
     * Register a robot that has already been created for this field.
     */
    public void addRobot(Robot robot) {
        if (robot == null || robot.field() != this) {
            throw new IllegalArgumentException("Robot must belong to this field");
        }
        if (_robot != null) {
            removeRobot();
        }
        _robot = robot;
    }

    public void removeRobot() {
        if (_robot != null) {
            Robot tmp = _robot;
            _robot = null;
            tmp.removeFromField();
        }
    }
	
    // ---------------------------- Ñòåíû ----------------------------

    /**
     * Ñïèñîê ñòåí íà ïîëå
     */
    private final ArrayList<WallPiece> _wallPool = new ArrayList<>();

    /** Åñòü ëè ñòåíà íà çàäàííîé ïîçèöèè
     *
     * @param pos - ïîçèöèÿ ìåæäó êëåòêàìè
     * @return true - ñòåíà åñòü, false - íåò
     */
    public boolean isWall(MiddlePosition pos){
        for (WallPiece obj : _wallPool)
        {
            if(obj.position().equals(pos)) { return true; }
        }
        
        return false;
    }

    /** Äîáàâèòü ñòåíó íà ïîëå
     *
     * @param pos - ïîçèöèÿ ìåæäó êëåòêàìè
     * @param obj - ñòåíà
     * @return true - ñòåíà óñïåøíî äîáàâëåíà, false - íå óäàëîñü äîáàâèòü
     */
    public boolean addWall(MiddlePosition pos, WallPiece obj){
        boolean success = obj.setPosition(pos);
        
        if(success) { _wallPool.add(obj); }
        
        return success;
    }

    // ---------------------------- Äâåðè ----------------------------

    /**
     * Ñïèñîê äâåðåé íà ïîëå
     */
    private final ArrayList<Door> _doorPool = new ArrayList<>();

    /** Ïîëó÷èòü äâåðü ñ çàäàííîé ïîçèöèè
     *
     * @param pos - ïîçèöèÿ ìåæäó êëåòêàìè
     * @return äâåðü â çàäàííîé ïîçèöèè (null åñëè äâåðè íåò)
     */
    public Door door(MiddlePosition pos){
        for (Door obj : _doorPool) {
            if(obj.position().equals(pos)) { return obj; }
        }
        
        return null;
    }

    /** Äîáàâèòü äâåðü â çàäàííóþ ïîçèöèþ
     *
     * @param pos - ïîçèöèÿ ìåæäó êëåòêàìè
     * @param obj - äâåðü
     * @return true - äâåðü óñïåøíî äîáàâëåíà, false - íå óäàëîñü äîáàâèòü
     */
    public boolean addDoor(MiddlePosition pos, Door obj){
        boolean success = obj.setPosition(pos);
        
        if(success) { _doorPool.add(obj); }
        
        return success;
    }
    
    // ---------------------------- Áàòàðåéêè ----------------------------

    /**
     * Ñïèñîê áàòàðåé íà ïîëå
     */
    private final ArrayList<Battery> _batteryPool = new ArrayList<>();

    /** Ïîëó÷èòü áàòàðåéêó ñ çàäàííîé ïîçèöèè
     *
     * @param pos - ïîçèöèÿ íà ïîëå
     * @return áàòàðåéêà â çàäàííîé ïîçèöèè (null åñëè áàòàðåéêè íåò)
     */
    public Battery battery(CellPosition pos){
        for (Battery obj : _batteryPool)
        {
            if(obj.position().equals(pos)) { return obj; }
        }
        
        return null;
    }

    /** Äîáàâèòü áàòàðåþ â çàäàííóþ ïîçèöèþ
     *
     * @param pos - ïîçèöèÿ íà ïîëå
     * @param obj - áàòàðåÿ
     * @return true - áàòàðåÿ óñïåøíî äîáàâëåíà, false - íå óäàëîñü äîáàâèòü
     */
    public boolean addBattery(CellPosition pos, Battery obj){
        boolean success = obj.setPosition(pos);
        
        if(success) { _batteryPool.add(obj); }
        
        return success;
    }

    /** Óäàëèòü áàòàðåþ ñ ïîëÿ
     *
     * @param obj - áàòàðåÿ
     * @return true - áàòàðåÿ óñïåøíî óäàëåíà, false - íå óäàëîñü óäàëèòü
     */
    public boolean removeBattery(Battery obj){
        boolean success = _batteryPool.remove(obj);
        
        if(success) { obj.setPosition(null); }
        
        return success;
    }
    
    // ---------------------------- Î÷èñòêà ----------------------------

    /**
     * Î÷èñòèòü ïîëå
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

        _doorPool.clear();
        _wallPool.clear();
        _batteryPool.clear();

        if (_robot != null) {
            removeRobot();
        }
    }

    /** Óäàëèòü ñòåíó ñ ïîëÿ
     *
     * @param wall - ñòåíà
     * @return óñïåøíîñòü óäàëåíèÿ
     */
    public boolean removeWall(WallPiece wall) {
        boolean success = _wallPool.remove(wall);
        if (success) {
            wall.removeFromField();
        }
        return success;
    }

    /** Óäàëèòü äâåðü ñ ïîëÿ
     *
     * @param door - äâåðü
     * @return óñïåøíîñòü óäàëåíèÿ
     */
    public boolean removeDoor(Door door) {
        boolean success = _doorPool.remove(door);
        if (success) {
            door.removeFromField();
        }
        return success;
    }

}