package brokenrobotgame.model;

/** RadiationRobot наследует общий контракт Robot и контракт датчика радиации. */
class RadiationRobotTest extends AbstractRadiationRobotContractTest {

    @Override
    protected Robot createRobot(GameField field) {
        return new RadiationRobot(field);
    }

    @Override
    protected RadiationSensor createRadiationSensor(GameField field) {
        return new RadiationRobot(field);
    }
}
