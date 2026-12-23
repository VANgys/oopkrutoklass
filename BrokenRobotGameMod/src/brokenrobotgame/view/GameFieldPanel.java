package brokenrobotgame.view;

import brokenrobotgame.model.Battery;
import brokenrobotgame.model.CellPainter;
import brokenrobotgame.model.RadiationSensor;
import brokenrobotgame.model.TemperatureSensor;
import brokenrobotgame.model.Door;
import brokenrobotgame.model.GameModel;
import brokenrobotgame.model.Robot;
import brokenrobotgame.model.events.RobotActionEvent;
import brokenrobotgame.model.events.RobotActionListener;
import brokenrobotgame.model.navigation.CellPosition;
import brokenrobotgame.model.navigation.Direction;
import brokenrobotgame.model.navigation.MiddlePosition;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Ïàíåëü èãðîâîãî ïîëÿ
 */
public class GameFieldPanel extends JPanel implements KeyListener {

    // ------------------------------ Ìîäåëü èãðû ------------------------------

    /**
     * Ìîäåëü èãðû
     */
    private GameModel _model;

    // ------------------------------ Ìåðöàíèå áàòàðååê ------------------------

    /**
     * Ïðåäñòàâëåíèÿ áàòàðååê, ïî îäíîìó íà êàæäóþ ìîäåëü áàòàðåéêè
     */
    private final Map<Battery, BatteryView> _batteryViews = new HashMap<>();

    /**
     * Òàéìåð, êîòîðûé ïåðèîäè÷åñêè ïåðåêëþ÷àåò ìåðöàíèå áàòàðååê
     */
    private final Timer _blinkTimer;

    /**
     * Ïåðèîä ìåðöàíèÿ â ìèëëèñåêóíäàõ
     */
    private static final int BLINK_PERIOD = 500;

    // ------------------------------ Ðàçìåðû ---------------------------------

    private static final int CELL_SIZE = 30;
    private static final int GAP = 2;
    private static final int FONT_HEIGHT = 15;

    // ------------------------- Öâåòîâîå îôîðìëåíèå ---------------------------

    private static final Color BACKGROUND_COLOR = new Color(175, 255, 175);
    private static final Color GRID_COLOR = Color.GREEN;


    /** Êîíñòðóêòîð ïàíåëè èãðîâîãî ïîëÿ
     *
     * @param model ìîäåëü èãðû
     */
    public GameFieldPanel(GameModel model){
        _model = model;

        // Èíèöèàëèçàöèÿ ãðàôèêè
        int width = 2*GAP + CELL_SIZE * _model.field().width();
        int height = 2*GAP + CELL_SIZE * _model.field().height();
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.RED);

        _model.robot().addRobotActionListener(new GameFieldPanel.RepaintByAction());
        addKeyListener(this);

        // Òàéìåð ìåðöàíèÿ áàòàðååê (javax.swing.Timer âûçûâàåò îáðàáîò÷èê â ïîòîêå Swing)
        _blinkTimer = new Timer(BLINK_PERIOD, e -> {
            for (BatteryView view : _batteryViews.values()) {
                view.blink();
            }
            repaint();
        });
        _blinkTimer.start();
    }

    /**
     * Óñòàíîâèòü ìîäåëü èãðû
     *
     * @param model ìîäåëü èãðû
     */
    public void setModel(GameModel model) {
        _model = model;
        _batteryViews.clear();
        _model.robot().addRobotActionListener(new RepaintByAction());
    }

    /** Ïîëó÷èòü ïðåäñòàâëåíèå áàòàðåéêè (ñîçäàòü, åñëè åãî åù¸ íåò)
     *
     * @param battery ìîäåëü áàòàðåéêè
     * @return ïðåäñòàâëåíèå áàòàðåéêè
     */
    private BatteryView batteryView(Battery battery) {
        BatteryView view = _batteryViews.get(battery);
        if (view == null) {
            view = new BatteryView(battery);
            _batteryViews.put(battery, view);
        }
        return view;
    }

    /**
     * Îòðèñîâêà èãðîâîãî ïîëÿ
     */
    @Override
    public void paintComponent(Graphics g) {

        // Îòðèñîâêà ôîíà
        int width  = getWidth();
        int height = getHeight();
        g.setColor(BACKGROUND_COLOR);
        g.fillRect(0, 0, width, height);
        drawPaintedCells(g);
        g.setColor(Color.BLACK);   // âîññòàíàâëèâàåì öâåò ïåðà

        // Îòðèñîâêà ñåòêè
        darwGrid(g);

        // Îòðèñîâêà ðîáîòà
        Point lefTop = leftTopCell(_model.robot().position());
        drawRobot(g, _model.robot(), lefTop);

        // Îòðèñîâêà îñòàëüíûõ þíèòîâ, ñòåí è äâåðåé
        CellPosition pos = new  CellPosition(1,1);
        Direction direct = Direction.east();
        boolean isPostLastColumn;
        do
        {
            boolean isPostLastRow;
            do
            {
                // Îòðèñîâêà áàòàðåéêè (òîëüêî â âèäèìîé ôàçå ìåðöàíèÿ)
                Battery battery = _model.field().battery(pos);
                if(battery != null)
                {
                    BatteryView view = batteryView(battery);
                    if(view.isVisible())
                    {
                        lefTop = leftTopCell(pos);
                        drawBattery(g, battery, lefTop);
                    }
                }

                // Îòðèñîâêà ñòåí è äâåðåé
                Direction d = Direction.north();
                for(int n = 1; n<=4; n++)
                {
                    d = d.clockwise();
                    MiddlePosition mpos = new MiddlePosition(pos, d);

                    if(_model.field().isWall(mpos))      // Îòðèñîâêà ñòåíû
                    {
                        lefTop = leftTopCell(mpos);
                        drawWall(g, lefTop, mpos.direction());
                    }

                    else
                    {
                        Door door = _model.field().door(mpos);
                        if(door != null)                 // Îòðèñîâêà äâåðè
                        {
                            lefTop = leftTopCell(mpos);
                            drawDoor(g, door, lefTop);
                        }
                    }
                }

                isPostLastRow = !pos.hasNext(direct);
                if(!isPostLastRow)    { pos = pos.next(direct); }
            }
            while(!isPostLastRow);

            direct = direct.opposite();

            isPostLastColumn = !pos.hasNext(Direction.south());
            if(!isPostLastColumn)    { pos = pos.next(Direction.south()); }
        }
        while( !isPostLastColumn );

        // Îòðèñîâêà öåëåâîé ïîçèöèè
        lefTop = leftTopCell(_model.targetPosition());
        drawTargetPosition(g, lefTop);
    }

    /**
     * Îòðèñîâêà ñåòêè èãðîâîãî ïîëÿ
     */
    private void drawPaintedCells(Graphics g) {
        if (!(_model.robot() instanceof CellPainter)) {
            return;
        }

        CellPainter painter = (CellPainter) _model.robot();
        g.setColor(new Color(255, 220, 120));
        for (int row = 1; row <= _model.field().height(); row++) {
            for (int column = 1; column <= _model.field().width(); column++) {
                CellPosition position = new CellPosition(row, column);
                if (painter.isCellPainted(position)) {
                    Point topLeft = leftTopCell(position);
                    g.fillRect(topLeft.x + 1, topLeft.y + 1, CELL_SIZE - 1, CELL_SIZE - 1);
                }
            }
        }
    }

    private void darwGrid(Graphics g) {
        int width  = getWidth();
        int height = getHeight();

        g.setColor(GRID_COLOR);

        for(int i = 1; i <= _model.field().width()+1; i++)  // âåðòèêàëüíûå ëèíèè
        {
            int x = GAP + CELL_SIZE*(i-1);
            g.drawLine(x, 0, x, height);
        }

        for(int i = 1; i <= _model.field().width()+1; i++)  // ãîðèçîíòàëüíûå ëèíèè
        {
            int y = GAP + CELL_SIZE*(i-1);
            g.drawLine(0, y, width, y);
        }

    }

    /**
     * Îòðèñîâêà ðîáîòà
     */
    private void drawRobot(Graphics g, Robot robot, Point lefTop) {
        g.setColor(Color.RED);

        String str = "Ð/" + robot.amountOfCharge();
        g.drawString(str, lefTop.x+CELL_SIZE/8, lefTop.y+CELL_SIZE/4+FONT_HEIGHT);

        g.setColor(Color.BLACK);   // âîññòàíàâëèâàåì öâåò ïåðà
    }

    /**
     * Îòðèñîâêà áàòàðåè
     */
    private void drawBattery(Graphics g, Battery battery, Point lefTop) {
        g.setColor(Color.RED);

        String str = "Á/" + battery.amountOfCharge();
        g.drawString(str, lefTop.x+CELL_SIZE/8, lefTop.y+CELL_SIZE/4+FONT_HEIGHT);

        g.setColor(Color.BLACK);   // âîññòàíàâëèâàåì öâåò ïåðà
    }

    /**
     * Îòðèñîâêà ñòåíû
     */
    private void drawWall(Graphics g, Point lefTop, Direction direct) {
        g.setColor(Color.RED);

        if(direct.equals(Direction.west()) || direct.equals(Direction.east()))
        {
            g.drawLine(lefTop.x, lefTop.y, lefTop.x, lefTop.y+CELL_SIZE);
        }
        else
        {
            g.drawLine(lefTop.x, lefTop.y, lefTop.x+CELL_SIZE, lefTop.y);
        }

        g.setColor(Color.BLACK);   // âîññòàíàâëèâàåì öâåò ïåðà
    }

    /**
     * Îòðèñîâêà öåëåâîé ïîçèöèè
     */
    private void drawTargetPosition(Graphics g, Point lefTop) {
        g.setColor(Color.RED);

        g.drawString("Ö", lefTop.x+CELL_SIZE/3, lefTop.y+CELL_SIZE/4+FONT_HEIGHT);

        g.setColor(Color.BLACK);   // âîññòàíàâëèâàåì öâåò ïåðà
    }

    /**
     * Îòðèñîâêà äâåðè
     */
    private void drawDoor(Graphics g, Door door, Point lefTop) {
        g.setColor(Color.BLUE);

        Direction direct = door.position().direction();

        if(direct.equals(Direction.west()) || direct.equals(Direction.east()))  // ãîð. äâåðü
        {
            if(!door.isOpen())  // äâåðü çàêðûòàÿ
            {
                g.drawLine(lefTop.x, lefTop.y, lefTop.x, lefTop.y+CELL_SIZE);
            }
            else                // äâåðü îòêðûòàÿ
            {
                g.drawLine(lefTop.x, lefTop.y, lefTop.x, lefTop.y+CELL_SIZE/5);
                g.drawLine(lefTop.x, lefTop.y+4*CELL_SIZE/5, lefTop.x, lefTop.y+CELL_SIZE);
            }
        }
        else    // âåðò. äâåðü
        {
            if(!door.isOpen())  // äâåðü çàêðûòàÿ
            {
                g.drawLine(lefTop.x, lefTop.y, lefTop.x+CELL_SIZE, lefTop.y);
            }
            else                // äâåðü îòêðûòàÿ
            {
                g.drawLine(lefTop.x, lefTop.y, lefTop.x+CELL_SIZE/5, lefTop.y);
                g.drawLine(lefTop.x+4*CELL_SIZE/5, lefTop.y, lefTop.x+CELL_SIZE, lefTop.y);
            }
        }

        g.setColor(Color.BLACK);   // âîññòàíàâëèâàåì öâåò ïåðà
    }

    /** Âû÷èñëåíèå ëåâîé âåðõíåé òî÷êè êëåòêè äëÿ îòðèñîâêè
     *
     * @param pos ïîçèöèÿ êëåòêè
     * @return òî÷êà ëåâîãî âåðõíåãî óãëà êëåòêè
     */
    private Point leftTopCell(CellPosition pos) {

        int left = GAP + CELL_SIZE * (pos.column()-1);
        int top = GAP + CELL_SIZE * (pos.row()-1);

        return new Point(left, top);
    }

    /** Âû÷èñëåíèå ëåâîé âåðõíåé òî÷êè ïîçèöèè íà ñòûêå äâóõ ÿ÷ååê
     *
     * @param mpos ïîçèöèÿ ìåæäó êëåòêàìè
     * @return òî÷êà ëåâîãî âåðõíåãî óãëà ïîçèöèè íà ñòûêå äâóõ ÿ÷ååê
     */
    private Point leftTopCell(MiddlePosition mpos) {

        Point p = leftTopCell(mpos.cellPosition());

        if(mpos.direction().equals(Direction.south()))
        {
            p.y += CELL_SIZE;
        }
        else if(mpos.direction().equals(Direction.east()))
        {
            p.x += CELL_SIZE;
        }

        return p;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    /**
     * Îáðàáîòêà ñîáûòèÿ íàæàòèÿ êëàâèøè
     */
    @Override
    public void keyPressed(KeyEvent ke) {
        if(ke.isControlDown())
        {
            if(ke.getKeyCode() == KeyEvent.VK_UP) {         // îòêð/çàêð äâåðü ñâåðõó
                _model.robot().openCloseDoor(Direction.north());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_DOWN) {  // îòêð/çàêð äâåðü ñíèçó
                _model.robot().openCloseDoor(Direction.south());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_LEFT) {  // îòêð/çàêð äâåðü ñëåâà
                _model.robot().openCloseDoor(Direction.west());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_RIGHT) { // îòêð/çàêð äâåðü ñïðàâà
                _model.robot().openCloseDoor(Direction.east());
            }
        } else {
            if(ke.getKeyCode() == KeyEvent.VK_UP) {         // ïåðåìåùàåìñÿ ââåðõ
                _model.robot().makeMove(Direction.north());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_DOWN) {  // ïåðåìåùàåìñÿ âíèç
                _model.robot().makeMove(Direction.south());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_LEFT) {  // ïåðåìåùàåìñÿ âëåâî
                _model.robot().makeMove(Direction.west());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_RIGHT) { // ïåðåìåùàåìñÿ âïðàâî
                _model.robot().makeMove(Direction.east());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_SPACE) { // áåðåì áàòàðåéêó
                Battery battery = _model.field().battery(_model.robot().position());
                if(battery != null)
                {
                    _model.robot().useBattery();
                }
            }
            else if (ke.getKeyCode() == KeyEvent.VK_Z
                    && _model.robot() instanceof RadiationSensor) {
                ((RadiationSensor) _model.robot()).measureRadiation();
            }
            else if (ke.getKeyCode() == KeyEvent.VK_X
                    && _model.robot() instanceof TemperatureSensor) {
                ((TemperatureSensor) _model.robot()).measureTemperature();
            }
            else if (ke.getKeyCode() == KeyEvent.VK_C
                    && _model.robot() instanceof CellPainter) {
                ((CellPainter) _model.robot()).paintCell();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    /**
     * Ñëóøàòåëü ñîáûòèé ðîáîòà
     */
    private class RepaintByAction implements RobotActionListener{

        @Override
        public void robotMakedMove(RobotActionEvent e) {
            repaint();
        }
    }
}