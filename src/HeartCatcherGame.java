import javax.swing.*;
import java.awt.event.KeyEvent;

public class HeartCatcherGame extends JFrame {
    private GamePanel gamePanel;

    public HeartCatcherGame() {
        setTitle("♥ Captura Corazones ♥");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel() {
            @Override
            public void keyTyped(KeyEvent e) {

            }

            @Override
            public void keyPressed(KeyEvent e) {

            }

            @Override
            public void keyReleased(KeyEvent e) {

            }
        };
        add(gamePanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Aquí está el método main
    public static void main(String[] args) {
        // Ejecuta el juego en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> new HeartCatcherGame());
    }
}
