package brokenrobotgame.model.events;

import java.util.EventObject;

/**
 * Событие, связанное с любой деятельностью робота
 */
public class RobotActionEvent extends EventObject {
    public RobotActionEvent(Object source) { 
        super(source); 
    } 
}
