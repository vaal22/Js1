import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

abstract class GamePanel extends JPanel implements ActionListener, KeyListener {
    private static final int WIDTH = 600;
    private static final int HEIGHT = 700;
    private static final int PLAYER_WIDTH = 60;
    private static final int PLAYER_HEIGHT = 60;
    private static final int HEART_SIZE = 30;
    private static final int TARGET_SCORE = 20;

    private Timer timer;
    private Timer heartSpawner;
    private int playerX;
    private int score;
    private boolean gameStarted;
    private boolean gameOver;
    private ArrayList<Heart> hearts;
    private Random random;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(255, 182, 193));
        setFocusable(true);
        addKeyListener(this);

        playerX = WIDTH / 2 - PLAYER_WIDTH / 2;
        score = 0;
        gameStarted = false;
        gameOver = false;
        hearts = new ArrayList<>();
        random = new Random();

        timer = new Timer(20, this);
        heartSpawner = new Timer(800, e -> spawnHeart());

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!gameStarted || gameOver) {
                    startGame();
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (gameStarted && !gameOver) {
                    playerX = Math.max(0, Math.min(WIDTH - PLAYER_WIDTH, e.getX() - PLAYER_WIDTH / 2));
                }
            }
        });
    }

    private void startGame() {
        gameStarted = true;
        gameOver = false;
        score = 0;
        hearts.clear();
        playerX = WIDTH / 2 - PLAYER_WIDTH / 2;
        timer.start();
        heartSpawner.start();
        repaint();
    }

    private void spawnHeart() {
        int x = random.nextInt(WIDTH - HEART_SIZE);
        hearts.add(new Heart(x, -HEART_SIZE));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameStarted || gameOver) return;

        for (int i = hearts.size() - 1; i >= 0; i--) {
            Heart heart = hearts.get(i);
            heart.y += 3;

            // Detectar colisión
            if (heart.y + HEART_SIZE >= HEIGHT - 80 && heart.y + HEART_SIZE <= HEIGHT - 60) {
                if (heart.x + HEART_SIZE > playerX && heart.x < playerX + PLAYER_WIDTH) {
                    score++;
                    hearts.remove(i);

                    if (score >= TARGET_SCORE) {
                        gameOver = true;
                        timer.stop();
                        heartSpawner.stop();
                    }
                }
            }

            // Eliminar corazones que salieron de la pantalla
            if (heart.y > HEIGHT) {
                hearts.remove(i);
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fondo degradado
        GradientPaint gradient = new GradientPaint(0, 0, new Color(255, 182, 193),
                0, HEIGHT, new Color(216, 191, 216));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        // Título
        g2d.setColor(new Color(219, 39, 119));
        g2d.setFont(new Font("Arial", Font.BOLD, 32));
        String title = "♥ Captura Corazones ♥";
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(title, (WIDTH - fm.stringWidth(title)) / 2, 50);

        // Puntuación
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        String scoreText = "Puntuación: " + score + " / " + TARGET_SCORE;
        g2d.drawString(scoreText, (WIDTH - fm.stringWidth(scoreText)) / 2, 90);

        if (!gameStarted) {
            // Pantalla de inicio
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(100, 250, 400, 200, 20, 20);

            g2d.setColor(new Color(75, 0, 130));
            g2d.setFont(new Font("Arial", Font.PLAIN, 18));
            String msg1 = "¡Usa las flechas del teclado o";
            String msg2 = "el ratón para mover la canasta!";
            String msg3 = "Haz clic para comenzar";

            g2d.drawString(msg1, (WIDTH - g2d.getFontMetrics().stringWidth(msg1)) / 2, 320);
            g2d.drawString(msg2, (WIDTH - g2d.getFontMetrics().stringWidth(msg2)) / 2, 350);

            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            g2d.setColor(new Color(219, 39, 119));
            g2d.drawString(msg3, (WIDTH - g2d.getFontMetrics().stringWidth(msg3)) / 2, 410);

        } else if (gameOver) {
            // Pantalla de victoria
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(50, 200, 500, 250, 20, 20);

            g2d.setColor(new Color(219, 39, 119));
            g2d.setFont(new Font("Arial", Font.BOLD, 22));
            String msg1 = "¡Felicidades!";
            String msg2 = "Eres la personita que se ha robado mi corazón.";
            String msg3 = "¡Te amo princesa";
            String msg4 = "eres increible! ♥";
            String msg5 = "Haz clic para jugar de nuevo";

            g2d.drawString(msg1, (WIDTH - g2d.getFontMetrics().stringWidth(msg1)) / 2, 250);
            g2d.setFont(new Font("Arial", Font.PLAIN, 18));
            g2d.drawString(msg2, (WIDTH - g2d.getFontMetrics().stringWidth(msg2)) / 2, 290);
            g2d.drawString(msg3, (WIDTH - g2d.getFontMetrics().stringWidth(msg3)) / 2, 320);
            g2d.drawString(msg4, (WIDTH - g2d.getFontMetrics().stringWidth(msg4)) / 2, 350);

            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            g2d.setColor(new Color(147, 51, 234));
            g2d.drawString(msg5, (WIDTH - g2d.getFontMetrics().stringWidth(msg5)) / 2, 410);

        } else {
            // Área de juego
            g2d.setColor(new Color(186, 230, 253));
            g2d.fillRoundRect(50, 120, WIDTH - 100, HEIGHT - 150, 15, 15);
            g2d.setColor(new Color(219, 39, 119));
            g2d.setStroke(new BasicStroke(4));
            g2d.drawRoundRect(50, 120, WIDTH - 100, HEIGHT - 150, 15, 15);

            // Dibujar corazones
            g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, HEART_SIZE));
            for (Heart heart : hearts) {
                g2d.drawString("❤", heart.x, heart.y + HEART_SIZE);
            }

            // Dibujar jugador (canasta)
            g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, PLAYER_HEIGHT));
            g2d.drawString("🧺", playerX, HEIGHT - 90);

            // Instrucciones
            g2d.setColor(new Color(75, 85, 99));   // Un gris oscuro para el texto
            g2d.setFont(new Font("Arial", Font.PLAIN, 14));
            String instructions = "Usa las flechas ← → o mueve el ratón para controlar la canasta";
            g2d.drawString(instructions, (WIDTH - g2d.getFontMetrics().stringWidth(instructions)) / 2, HEIGHT - 10);
        }
    }}