package brokenrobotgame.view;

import brokenrobotgame.model.Battery;
import brokenrobotgame.model.Door;
import brokenrobotgame.model.GameModel;
import brokenrobotgame.model.MaskingItem;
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
 * Панель игрового поля
 */
public class GameFieldPanel extends JPanel implements KeyListener {

    // ------------------------------ Модель игры ------------------------------

    /**
     * Модель игры
     */
    private GameModel _model;

    // ------------------------------ Мерцание батареек ------------------------

    /**
     * Представления батареек, по одному на каждую модель батарейки
     */
    private final Map<Battery, BatteryView> _batteryViews = new HashMap<>();

    /**
     * Таймер, который периодически переключает мерцание батареек
     */
    private final Timer _blinkTimer;

    /**
     * Период мерцания в миллисекундах
     */
    private static final int BLINK_PERIOD = 500;

    // ------------------------------ Размеры ---------------------------------

    private static final int CELL_SIZE = 30;
    private static final int GAP = 2;
    private static final int FONT_HEIGHT = 15;

    // ------------------------- Цветовое оформление ---------------------------

    private static final Color BACKGROUND_COLOR = new Color(175, 255, 175);
    private static final Color GRID_COLOR = Color.GREEN;
    private static final Color PAINTED_CELL_COLOR = new Color(255, 220, 120);


    /** Конструктор панели игрового поля
     *
     * @param model модель игры
     */
    public GameFieldPanel(GameModel model){
        _model = model;

        // Инициализация графики
        int width = 2*GAP + CELL_SIZE * _model.field().width();
        int height = 2*GAP + CELL_SIZE * _model.field().height();
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.RED);

        _model.robot().addRobotActionListener(new GameFieldPanel.RepaintByAction());
        addKeyListener(this);

        // Таймер мерцания батареек (javax.swing.Timer вызывает обработчик в потоке Swing)
        _blinkTimer = new Timer(BLINK_PERIOD, e -> {
            for (BatteryView view : _batteryViews.values()) {
                view.blink();
            }
            repaint();
        });
        _blinkTimer.start();
    }

    /**
     * Установить модель игры
     *
     * @param model модель игры
     */
    public void setModel(GameModel model) {
        _model = model;
        _batteryViews.clear();
        _model.robot().addRobotActionListener(new RepaintByAction());
    }

    /** Подобрать предмет маскировки, снять её или заменить другим предметом. */
    public void toggleMasking() {
        boolean changed = _model.robot().useMaskingItem();
        if (changed) {
            System.out.println(_model.robot().isDisguised()
                    ? "Робот замаскировался под "
                        + _model.robot().maskingItem().displayName()
                    : "Робот снял маскировку.");
        } else {
            System.out.println("В этой клетке нет предмета для маскировки.");
        }
        repaint();
    }

    /** Получить представление батарейки (создать, если его ещё нет)
     *
     * @param battery модель батарейки
     * @return представление батарейки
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
     * Отрисовка игрового поля
     */
    @Override
    public void paintComponent(Graphics g) {

        // Отрисовка фона
        int width  = getWidth();
        int height = getHeight();
        g.setColor(BACKGROUND_COLOR);
        g.fillRect(0, 0, width, height);
        drawPaintedCells(g);
        g.setColor(Color.BLACK);   // восстанавливаем цвет пера

        // Отрисовка сетки
        darwGrid(g);

        // Отрисовка робота
        Point lefTop = leftTopCell(_model.robot().position());
        drawRobot(g, _model.robot(), lefTop);

        // Отрисовка остальных юнитов, стен и дверей
        CellPosition pos = new  CellPosition(1,1);
        Direction direct = Direction.east();
        boolean isPostLastColumn;
        do
        {
            boolean isPostLastRow;
            do
            {
                // Обычные батарейки мерцают.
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

                // Предметы маскировки рисуются независимо от таймера батареек.
                MaskingItem maskingItem = _model.field().maskingItem(pos);
                if (maskingItem != null) {
                    lefTop = leftTopCell(pos);
                    drawMaskingItem(g, maskingItem, lefTop);
                }

                // Отрисовка стен и дверей
                Direction d = Direction.north();
                for(int n = 1; n<=4; n++)
                {
                    d = d.clockwise();
                    MiddlePosition mpos = new MiddlePosition(pos, d);

                    if(_model.field().isWall(mpos))      // Отрисовка стены
                    {
                        lefTop = leftTopCell(mpos);
                        drawWall(g, lefTop, mpos.direction());
                    }

                    else
                    {
                        Door door = _model.field().door(mpos);
                        if(door != null)                 // Отрисовка двери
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

        // Отрисовка целевой позиции
        lefTop = leftTopCell(_model.targetPosition());
        drawTargetPosition(g, lefTop);
    }

    /**
     * Отрисовка сетки игрового поля
     */
    /** Отрисовка клеток, закрашенных роботом. */
    private void drawPaintedCells(Graphics g) {
        g.setColor(PAINTED_CELL_COLOR);
        for (int row = 1; row <= _model.field().height(); row++) {
            for (int column = 1; column <= _model.field().width(); column++) {
                CellPosition position = new CellPosition(row, column);
                if (_model.field().isCellPainted(position)) {
                    int x = GAP + CELL_SIZE * (column - 1) + 1;
                    int y = GAP + CELL_SIZE * (row - 1) + 1;
                    g.fillRect(x, y, CELL_SIZE - 1, CELL_SIZE - 1);
                }
            }
        }
    }

    /** Отрисовка сетки игрового поля. */
    private void darwGrid(Graphics g) {
        //int width  = getWidth();
        //int height = getHeight();
        int width = GAP * 2 + CELL_SIZE * _model.field().width();
        int height = GAP * 2 + CELL_SIZE * _model.field().height();

        g.setColor(GRID_COLOR);

        for(int i = 1; i <= _model.field().width()+1; i++)  // вертикальные линии
        {
            int x = GAP + CELL_SIZE*(i-1);
            g.drawLine(x, 0, x, height);
        }

        for (int i = 1; i <= _model.field().height() + 1; i++)
        {
            int y = GAP + CELL_SIZE * (i - 1);
            g.drawLine(0, y, width, y);
        }

    }

    /**
     * Отрисовка робота
     */
    private void drawRobot(Graphics g, Robot robot, Point lefTop) {
        if (robot.isDisguised()) {
            // Маскировка не мерцает: рисуем предмет напрямую, без BatteryView.
            drawMaskingItem(g, robot.maskingItem(), lefTop);
        } else {
            g.setColor(Color.RED);
            String str = "Р/" + robot.amountOfCharge();
            g.drawString(str, lefTop.x+CELL_SIZE/8, lefTop.y+CELL_SIZE/4+FONT_HEIGHT);
            g.setColor(Color.BLACK);
        }
    }

    /** Отрисовка предмета маскировки на земле или на роботе. */
    private void drawMaskingItem(Graphics g, MaskingItem item, Point lefTop) {
        g.setColor(Color.RED);
        g.drawString(item.displayText(),
                lefTop.x+CELL_SIZE/8, lefTop.y+CELL_SIZE/4+FONT_HEIGHT);
        g.setColor(Color.BLACK);
    }

    /**
     * Отрисовка батареи
     */
    private void drawBattery(Graphics g, Battery battery, Point lefTop) {
        g.setColor(Color.RED);

        String str = "Б/" + battery.amountOfCharge();
        g.drawString(str, lefTop.x+CELL_SIZE/8, lefTop.y+CELL_SIZE/4+FONT_HEIGHT);

        g.setColor(Color.BLACK);   // восстанавливаем цвет пера
    }

    /**
     * Отрисовка стены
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

        g.setColor(Color.BLACK);   // восстанавливаем цвет пера
    }

    /**
     * Отрисовка целевой позиции
     */
    private void drawTargetPosition(Graphics g, Point lefTop) {
        g.setColor(Color.RED);

        g.drawString("Ц", lefTop.x+CELL_SIZE/3, lefTop.y+CELL_SIZE/4+FONT_HEIGHT);

        g.setColor(Color.BLACK);   // восстанавливаем цвет пера
    }

    /**
     * Отрисовка двери
     */
    private void drawDoor(Graphics g, Door door, Point lefTop) {
        g.setColor(Color.BLUE);

        Direction direct = door.position().direction();

        if(direct.equals(Direction.west()) || direct.equals(Direction.east()))  // гор. дверь
        {
            if(!door.isOpen())  // дверь закрытая
            {
                g.drawLine(lefTop.x, lefTop.y, lefTop.x, lefTop.y+CELL_SIZE);
            }
            else                // дверь открытая
            {
                g.drawLine(lefTop.x, lefTop.y, lefTop.x, lefTop.y+CELL_SIZE/5);
                g.drawLine(lefTop.x, lefTop.y+4*CELL_SIZE/5, lefTop.x, lefTop.y+CELL_SIZE);
            }
        }
        else    // верт. дверь
        {
            if(!door.isOpen())  // дверь закрытая
            {
                g.drawLine(lefTop.x, lefTop.y, lefTop.x+CELL_SIZE, lefTop.y);
            }
            else                // дверь открытая
            {
                g.drawLine(lefTop.x, lefTop.y, lefTop.x+CELL_SIZE/5, lefTop.y);
                g.drawLine(lefTop.x+4*CELL_SIZE/5, lefTop.y, lefTop.x+CELL_SIZE, lefTop.y);
            }
        }

        g.setColor(Color.BLACK);   // восстанавливаем цвет пера
    }

    /** Вычисление левой верхней точки клетки для отрисовки
     *
     * @param pos позиция клетки
     * @return точка левого верхнего угла клетки
     */
    private Point leftTopCell(CellPosition pos) {

        int left = GAP + CELL_SIZE * (pos.column()-1);
        int top = GAP + CELL_SIZE * (pos.row()-1);

        return new Point(left, top);
    }

    /** Вычисление левой верхней точки позиции на стыке двух ячеек
     *
     * @param mpos позиция между клетками
     * @return точка левого верхнего угла позиции на стыке двух ячеек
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
     * Обработка события нажатия клавиши
     */
    @Override
    public void keyPressed(KeyEvent ke) {
        // В маскировке разрешено двигаться, но запрещены двери и батарейки.
        if (_model.robot().isDisguised()
                && (ke.isControlDown() || ke.getKeyCode() == KeyEvent.VK_SPACE)) {
            System.out.println("Замаскированный робот может только двигаться или менять маскировку.");
            return;
        }

        if(ke.isControlDown())
        {
            if(ke.getKeyCode() == KeyEvent.VK_UP) {         // откр/закр дверь сверху
                _model.robot().openCloseDoor(Direction.north());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_DOWN) {  // откр/закр дверь снизу
                _model.robot().openCloseDoor(Direction.south());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_LEFT) {  // откр/закр дверь слева
                _model.robot().openCloseDoor(Direction.west());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_RIGHT) { // откр/закр дверь справа
                _model.robot().openCloseDoor(Direction.east());
            }
        } else {
            if(ke.getKeyCode() == KeyEvent.VK_UP) {         // перемещаемся вверх
                _model.robot().makeMove(Direction.north());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_DOWN) {  // перемещаемся вниз
                _model.robot().makeMove(Direction.south());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_LEFT) {  // перемещаемся влево
                _model.robot().makeMove(Direction.west());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_RIGHT) { // перемещаемся вправо
                _model.robot().makeMove(Direction.east());
            }
            else if(ke.getKeyCode() == KeyEvent.VK_SPACE) { // берем батарейку
                Battery battery = _model.field().battery(_model.robot().position());
                if(battery != null)
                {
                    _model.robot().useBattery();
                }
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    /**
     * Слушатель событий робота
     */
    private class RepaintByAction implements RobotActionListener{

        @Override
        public void robotMakedMove(RobotActionEvent e) {
            repaint();
        }
    }
}