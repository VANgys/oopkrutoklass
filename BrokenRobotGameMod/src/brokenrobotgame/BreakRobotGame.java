
package brokenrobotgame;

import brokenrobotgame.model.GameModel;
import brokenrobotgame.view.GameFieldPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;


public class BreakRobotGame extends JFrame {

    private GameModel _model;
    
    private GameFieldPanel _gamePanel;
    private JLabel _robotNameLabel;
    
    //===================================================================== main
    public static void main(String[] args) {

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new BreakRobotGame();
            }
        });
    }
    
    //============================================================== constructor
    public BreakRobotGame() {
        
        this.setTitle("Ñëîìàííûé ðîáîò");
        
        _model = new GameModel();
        _model.start();
        _gamePanel = new GameFieldPanel(_model);
        
        //... Create button and check box.
        JButton newGameBtn = new JButton("\u041d\u043e\u0432\u0430\u044f \u0438\u0433\u0440\u0430");
        newGameBtn.setFocusable(false);
        newGameBtn.addActionListener(new ActionNewGame());
        
        // Top panel: current robot and new game.
        _robotNameLabel = new JLabel(robotLabel());
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.add(_robotNameLabel);
        controlPanel.add(newGameBtn);

        //... Create content pane with graphics area in center (so it expands)
        JPanel content = new JPanel();
        content.setLayout(new BorderLayout());
        content.add(controlPanel, BorderLayout.NORTH);
        content.add(_gamePanel, BorderLayout.CENTER);

        JPanel instructionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        instructionsPanel.add(new JLabel("<html><b>\u0423\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u0435:</b> "
                + "\u0441\u0442\u0440\u0435\u043b\u043a\u0438 - \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u0435; Ctrl + \u0441\u0442\u0440\u0435\u043b\u043a\u0430 - \u0434\u0432\u0435\u0440\u044c; "
                + "Space - \u0431\u0430\u0442\u0430\u0440\u0435\u0439\u043a\u0430; Z - \u0440\u0430\u0434\u0438\u0430\u0446\u0438\u044f; "
                + "X - \u0442\u0435\u043c\u043f\u0435\u0440\u0430\u0442\u0443\u0440\u0430; C - \u043f\u043e\u043a\u0440\u0430\u0441\u043a\u0430.</html>"));
        content.add(instructionsPanel, BorderLayout.SOUTH);
        
        //... Set this window's characteristics.
        setContentPane(content);
        setTitle("Ñëîìàííûé ðîáîò");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);

        _gamePanel.setFocusable(true);
        _gamePanel.requestFocusInWindow();
        _gamePanel.setVisible(true);        
}
    

    private String robotLabel() {
        return "\u0422\u0435\u043a\u0443\u0449\u0438\u0439 \u0440\u043e\u0431\u043e\u0442: " + _model.robot().getClass().getSimpleName();
    }

    class ActionNewGame implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evt) {
            _model = new GameModel();
            _model.start();
            _gamePanel.setModel(_model);
            _robotNameLabel.setText(robotLabel());
            _gamePanel.repaint();
            _gamePanel.requestFocusInWindow();
        }
    }    
}
