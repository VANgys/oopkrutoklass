package brokenrobotgame;

import brokenrobotgame.model.CellPainter;
import brokenrobotgame.model.GameModel;
import brokenrobotgame.model.RadiationSensor;
import brokenrobotgame.model.TemperatureSensor;
import brokenrobotgame.view.GameFieldPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

public class BreakRobotGame extends JFrame {

    private GameModel _model;
    private GameFieldPanel _gamePanel;
    private JLabel _robotInfo;
    private JTextArea _controlHelp;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new BreakRobotGame();
            }
        });
    }

    public BreakRobotGame() {
        _model = new GameModel();
        _model.start();
        _gamePanel = new GameFieldPanel(_model);

        JButton newGameButton = new JButton("Новая игра");
        newGameButton.setFocusable(false);
        newGameButton.addActionListener(new ActionNewGame());

        _robotInfo = new JLabel();
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT/*, 10, 5*/));
        topPanel.add(newGameButton);
        topPanel.add(_robotInfo);

        // Нижняя панель содержит только постоянную справку по управлению.
        _controlHelp = new JTextArea(4, 44);
        _controlHelp.setEditable(false);
        _controlHelp.setFocusable(false);
        _controlHelp.setOpaque(false);
        _controlHelp.setLineWrap(true);
        _controlHelp.setWrapStyleWord(true);
        _controlHelp.setFont(_controlHelp.getFont().deriveFont(11.0f));
        _controlHelp.setText(
                "Стрелки — движение; Ctrl + стрелки — двери; Пробел — батарейка.\n" +
                "Z — радиация; X — температура; C — закраска клетки " +
                "(если соответствующее умение есть у робота).\n" +
                "M — подобрать маскировку, сменить её или снять."
        );
        _controlHelp.setCaretPosition(0);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Управление"),
                BorderFactory.createEmptyBorder(2, 6, 5, 6)));
        bottomPanel.add(_controlHelp, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.add(topPanel, BorderLayout.NORTH);
        content.add(_gamePanel, BorderLayout.CENTER);
        content.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(content);
        setTitle("Сломанный робот");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        installAbilityKeyBindings();
        updateRobotLabel();
        System.out.println("Игра началась. Робот: " + _model.robot().typeName());

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        _gamePanel.setFocusable(true);
        _gamePanel.requestFocusInWindow();
    }

    /** Привязка дополнительных умений к клавишам на уровне всего окна. */
    private void installAbilityKeyBindings() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_Z, 0), "measureRadiation");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_X, 0), "measureTemperature");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_C, 0), "paintCell");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "toggleMasking");

        getRootPane().getActionMap().put("measureRadiation", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                measureRadiation();
            }
        });
        getRootPane().getActionMap().put("measureTemperature", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                measureTemperature();
            }
        });
        getRootPane().getActionMap().put("paintCell", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                paintCurrentCell();
            }
        });
        getRootPane().getActionMap().put("toggleMasking", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                _gamePanel.toggleMasking();
            }
        });
    }

    /** Обновляет только подпись с типом выбранного робота. */
    private void updateRobotLabel() {
        _robotInfo.setText("Робот: " + _model.robot().typeName());
    }

    private void measureRadiation() {
        if (_model.robot().isDisguised()) {
            System.out.println("Замаскированный робот не может выполнять другие действия.");
            return;
        }
        if (!(_model.robot() instanceof RadiationSensor)) {
            System.out.println("Текущему роботу недоступно измерение радиации.");
            return;
        }
        int value = ((RadiationSensor) _model.robot()).measureRadiation();
        System.out.println("Уровень радиации: " + value);
    }

    private void measureTemperature() {
        if (_model.robot().isDisguised()) {
            System.out.println("Замаскированный робот не может выполнять другие действия.");
            return;
        }
        if (!(_model.robot() instanceof TemperatureSensor)) {
            System.out.println("Текущему роботу недоступно измерение температуры.");
            return;
        }
        int value = ((TemperatureSensor) _model.robot()).measureTemperature();
        System.out.println("Температура: " + value + " °C");
    }

    private void paintCurrentCell() {
        if (_model.robot().isDisguised()) {
            System.out.println("Замаскированный робот не может выполнять другие действия.");
            return;
        }
        if (!(_model.robot() instanceof CellPainter)) {
            System.out.println("Текущему роботу недоступна закраска клеток.");
            return;
        }
        boolean painted = ((CellPainter) _model.robot()).paintCurrentCell();
        System.out.println(painted
                ? "Клетка закрашена."
                : "Эта клетка уже закрашена.");
        _gamePanel.repaint();
    }

    class ActionNewGame implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evt) {
            _model = new GameModel();
            _model.start();
            _gamePanel.setModel(_model);
            updateRobotLabel();
            System.out.println("Началась новая игра. Робот: " + _model.robot().typeName());
            _gamePanel.repaint();
            _gamePanel.requestFocusInWindow();
        }
    }
}
