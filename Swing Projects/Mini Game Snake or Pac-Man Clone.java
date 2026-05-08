import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

public class SnakeGame extends JFrame {

    public SnakeGame() {
        setTitle("Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel panel = new GamePanel();
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        panel.requestFocusInWindow();
    }

    // ---- Inner Game Panel ----
    static class GamePanel extends JPanel implements ActionListener, KeyListener {

        private static final int CELL = 22;
        private static final int COLS = 28;
        private static final int ROWS = 24;
        private static final int WIDTH = COLS * CELL;
        private static final int HEIGHT = ROWS * CELL;

        private Deque<Point> snake = new ArrayDeque<>();
        private Point food;
        private int dx = 1, dy = 0;
        private int nextDx = 1, nextDy = 0;
        private boolean running = false;
        private boolean gameOver = false;
        private int score = 0;
        private int highScore = 0;
        private int level = 1;
        private int delay = 130;
        private Timer timer;
        private Random rand = new Random();

        // Colors
        private final Color BG = new Color(15, 17, 26);
        private final Color GRID = new Color(25, 28, 42);
        private final Color SNAKE_HEAD = new Color(0, 230, 120);
        private final Color SNAKE_BODY = new Color(0, 180, 90);
        private final Color FOOD_COLOR = new Color(255, 80, 80);
        private final Color TEXT_COLOR = Color.WHITE;

        public GamePanel() {
            setPreferredSize(new Dimension(WIDTH, HEIGHT + 50));
            setBackground(BG);
            setFocusable(true);
            addKeyListener(this);
            initGame();
        }

        private void initGame() {
            snake.clear();
            snake.addFirst(new Point(COLS / 2, ROWS / 2));
            snake.addFirst(new Point(COLS / 2 + 1, ROWS / 2));
            snake.addFirst(new Point(COLS / 2 + 2, ROWS / 2));
            dx = 1; dy = 0;
            nextDx = 1; nextDy = 0;
            score = 0;
            level = 1;
            delay = 130;
            spawnFood();
            gameOver = false;
            running = true;
            if (timer != null) timer.stop();
            timer = new Timer(delay, this);
            timer.start();
        }

        private void spawnFood() {
            boolean valid;
            do {
                food = new Point(rand.nextInt(COLS), rand.nextInt(ROWS));
                valid = true;
                for (Point p : snake) {
                    if (p.equals(food)) { valid = false; break; }
                }
            } while (!valid);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (!running) return;
            dx = nextDx;
            dy = nextDy;

            Point head = snake.peekFirst();
            Point newHead = new Point(head.x + dx, head.y + dy);

            // Wall collision
            if (newHead.x < 0 || newHead.x >= COLS || newHead.y < 0 || newHead.y >= ROWS) {
                endGame(); return;
            }

            // Self collision
            for (Point p : snake) {
                if (p.equals(newHead)) { endGame(); return; }
            }

            snake.addFirst(newHead);

            if (newHead.equals(food)) {
                score += 10 * level;
                if (score > highScore) highScore = score;
                spawnFood();
                // Level up every 50 points
                int newLevel = score / 50 + 1;
                if (newLevel > level) {
                    level = newLevel;
                    delay = Math.max(50, 130 - (level - 1) * 15);
                    timer.setDelay(delay);
                }
            } else {
                snake.removeLast();
            }
            repaint();
        }

        private void endGame() {
            running = false;
            gameOver = true;
            timer.stop();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Grid
            g2.setColor(GRID);
            for (int x = 0; x < COLS; x++)
                for (int y = 0; y < ROWS; y++)
                    g2.drawRect(x * CELL, y * CELL + 50, CELL, CELL);

            // HUD
            g2.setColor(new Color(30, 33, 50));
            g2.fillRect(0, 0, WIDTH, 50);
            g2.setColor(TEXT_COLOR);
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.drawString("Score: " + score, 15, 32);
            g2.drawString("High Score: " + highScore, WIDTH / 2 - 70, 32);
            g2.drawString("Level: " + level, WIDTH - 90, 32);

            // Food (pulsing circle)
            g2.setColor(FOOD_COLOR);
            int fx = food.x * CELL + 3;
            int fy = food.y * CELL + 50 + 3;
            g2.fillOval(fx, fy, CELL - 6, CELL - 6);
            g2.setColor(new Color(255, 160, 160, 120));
            g2.fillOval(fx - 2, fy - 2, CELL - 2, CELL - 2);

            // Snake
            boolean first = true;
            for (Point p : snake) {
                int sx = p.x * CELL + 2;
                int sy = p.y * CELL + 50 + 2;
                g2.setColor(first ? SNAKE_HEAD : SNAKE_BODY);
                g2.fillRoundRect(sx, sy, CELL - 4, CELL - 4, 8, 8);
                if (first) {
                    // Eyes
                    g2.setColor(Color.BLACK);
                    g2.fillOval(sx + 4, sy + 5, 4, 4);
                    g2.fillOval(sx + CELL - 12, sy + 5, 4, 4);
                }
                first = false;
            }

            // Game Over screen
            if (gameOver) {
                g2.setColor(new Color(0, 0, 0, 160));
                g2.fillRect(0, 0, WIDTH, HEIGHT + 50);

                g2.setColor(new Color(0, 230, 120));
                g2.setFont(new Font("SansSerif", Font.BOLD, 48));
                String go = "GAME OVER";
                int gw = g2.getFontMetrics().stringWidth(go);
                g2.drawString(go, (WIDTH - gw) / 2, HEIGHT / 2 - 20);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
                String sc = "Score: " + score + "   High Score: " + highScore;
                int sw = g2.getFontMetrics().stringWidth(sc);
                g2.drawString(sc, (WIDTH - sw) / 2, HEIGHT / 2 + 25);

                g2.setColor(new Color(255, 200, 50));
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                String restart = "Press ENTER to play again  |  ESC to quit";
                int rw = g2.getFontMetrics().stringWidth(restart);
                g2.drawString(restart, (WIDTH - rw) / 2, HEIGHT / 2 + 65);
            }

            // Start screen
            if (!running && !gameOver) {
                g2.setColor(new Color(0, 230, 120));
                g2.setFont(new Font("SansSerif", Font.BOLD, 36));
                String s = "Press ENTER to Start";
                g2.drawString(s, (WIDTH - g2.getFontMetrics().stringWidth(s)) / 2, HEIGHT / 2 + 50);
            }
        }

        @Override
        public void keyPressed(KeyEvent e) {
            int k = e.getKeyCode();
            switch (k) {
                case KeyEvent.VK_UP:    if (dy == 0) { nextDx = 0; nextDy = -1; } break;
                case KeyEvent.VK_DOWN:  if (dy == 0) { nextDx = 0; nextDy = 1; }  break;
                case KeyEvent.VK_LEFT:  if (dx == 0) { nextDx = -1; nextDy = 0; } break;
                case KeyEvent.VK_RIGHT: if (dx == 0) { nextDx = 1;  nextDy = 0; } break;
                case KeyEvent.VK_W:     if (dy == 0) { nextDx = 0; nextDy = -1; } break;
                case KeyEvent.VK_S:     if (dy == 0) { nextDx = 0; nextDy = 1; }  break;
                case KeyEvent.VK_A:     if (dx == 0) { nextDx = -1; nextDy = 0; } break;
                case KeyEvent.VK_D:     if (dx == 0) { nextDx = 1;  nextDy = 0; } break;
                case KeyEvent.VK_ENTER: initGame(); break;
                case KeyEvent.VK_ESCAPE: System.exit(0); break;
            }
        }

        public void keyReleased(KeyEvent e) {}
        public void keyTyped(KeyEvent e) {}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SnakeGame::new);
    }
}