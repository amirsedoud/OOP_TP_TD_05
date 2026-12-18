import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Exercise 2 (Swing): Snake game with a timer loop, keyboard controls,
 * collision detection, levels, obstacles, a local top-5 high score list
 * and procedural sound effects.
 */
public class SnakeGame extends JFrame {

    public SnakeGame() {
        super("OOP TD-TP 5 - Snake");
        GamePanel panel = new GamePanel();
        setContentPane(panel);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                panel.requestFocusInWindow();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SnakeGame().setVisible(true));
    }

    private static class GamePanel extends JPanel implements ActionListener, KeyListener {

        private enum State { READY, RUNNING, PAUSED, GAME_OVER }

        private static final int COLS = 28;
        private static final int ROWS = 20;
        private static final int CELL = 26;
        private static final int HUD = 54;
        private static final int WIDTH = COLS * CELL;
        private static final int HEIGHT = HUD + ROWS * CELL;

        private static final Color BG_TOP = new Color(15, 23, 42);
        private static final Color BG_BOTTOM = new Color(2, 6, 23);
        private static final Color HUD_BG = new Color(15, 23, 42);
        private static final Color TEXT = new Color(241, 245, 249);
        private static final Color MUTED = new Color(148, 163, 184);
        private static final Color SNAKE_HEAD = new Color(74, 222, 128);
        private static final Color SNAKE_TAIL = new Color(21, 128, 61);
        private static final Color FOOD = new Color(248, 113, 113);
        private static final Color OBSTACLE = new Color(71, 85, 105);

        private final List<Point> snake = new ArrayList<>();
        private final List<Point> obstacles = new ArrayList<>();
        private final Random random = new Random();

        private Point food;
        private int dx = 1;
        private int dy = 0;
        private int pendingDx = 1;
        private int pendingDy = 0;

        private int score = 0;
        private int level = 1;
        private int foodsEaten = 0;
        private int best = 0;
        private boolean won = false;
        private State state = State.READY;

        private final List<Integer> highScores = new ArrayList<>();
        private final Path highScorePath = Paths.get(
                System.getProperty("user.home"), ".snake_highscores.txt");

        private final javax.swing.Timer timer;

        GamePanel() {
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            setBackground(BG_TOP);
            setFocusable(true);
            addKeyListener(this);
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

            loadHighScores();
            if (!highScores.isEmpty()) {
                best = highScores.get(0);
            }

            timer = new javax.swing.Timer(delayForLevel(), this);
            resetGame();
        }

        private int delayForLevel() {
            return Math.max(55, 150 - (level - 1) * 13);
        }

        private void resetGame() {
            timer.stop();
            snake.clear();
            obstacles.clear();

            int cx = COLS / 2;
            int cy = ROWS / 2;
            snake.add(new Point(cx, cy));
            snake.add(new Point(cx - 1, cy));
            snake.add(new Point(cx - 2, cy));

            dx = 1;
            dy = 0;
            pendingDx = 1;
            pendingDy = 0;

            score = 0;
            level = 1;
            foodsEaten = 0;
            won = false;
            state = State.READY;
            timer.setDelay(delayForLevel());
            placeFood();
            repaint();
        }

        private void startNewGame() {
            resetGame();
            state = State.RUNNING;
            timer.start();
        }

        private boolean placeFood() {
            List<Point> free = new ArrayList<>();
            for (int y = 0; y < ROWS; y++) {
                for (int x = 0; x < COLS; x++) {
                    Point p = new Point(x, y);
                    if (!snake.contains(p) && !obstacles.contains(p)) {
                        free.add(p);
                    }
                }
            }
            if (free.isEmpty()) {
                food = null;
                return false;
            }
            food = free.get(random.nextInt(free.size()));
            return true;
        }

        private void addObstacles(int count) {
            int added = 0;
            int attempts = 0;
            Point head = snake.get(0);
            while (added < count && attempts < 400) {
                attempts++;
                Point candidate = new Point(random.nextInt(COLS), random.nextInt(ROWS));
                int distanceFromHead = Math.abs(candidate.x - head.x) + Math.abs(candidate.y - head.y);
                if (snake.contains(candidate)
                        || obstacles.contains(candidate)
                        || candidate.equals(food)
                        || distanceFromHead <= 4) {
                    continue;
                }
                obstacles.add(candidate);
                added++;
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            tick();
        }

        private void tick() {
            if (state != State.RUNNING) {
                return;
            }

            dx = pendingDx;
            dy = pendingDy;

            Point head = snake.get(0);
            Point next = new Point(head.x + dx, head.y + dy);

            if (next.x < 0 || next.x >= COLS || next.y < 0 || next.y >= ROWS) {
                finish(false);
                return;
            }
            if (obstacles.contains(next)) {
                finish(false);
                return;
            }

            boolean grows = next.equals(food);

            int bodyLimit = grows ? snake.size() : snake.size() - 1;
            for (int i = 0; i < bodyLimit; i++) {
                if (snake.get(i).equals(next)) {
                    finish(false);
                    return;
                }
            }

            if (!grows) {
                snake.remove(snake.size() - 1);
            }
            snake.add(0, next);

            if (grows) {
                foodsEaten++;
                score += 10 * level;
                Sound.play(880, 45);

                int newLevel = 1 + foodsEaten / 5;
                if (newLevel > level) {
                    level = newLevel;
                    timer.setDelay(delayForLevel());
                    addObstacles(2);
                    Sound.play(1250, 90);
                }

                if (!placeFood()) {
                    finish(true);
                    return;
                }
            }

            repaint();
        }

        private void finish(boolean playerWon) {
            if (state == State.GAME_OVER) {
                return;
            }
            state = State.GAME_OVER;
            won = playerWon;
            timer.stop();
            if (score > 0) {
                recordScore(score);
            }
            Sound.play(playerWon ? 1200 : 160, playerWon ? 180 : 280);
            repaint();
        }

        private void setDirection(int ndx, int ndy) {
            if (state == State.READY) {
                state = State.RUNNING;
                timer.start();
            }
            if (state != State.RUNNING) {
                return;
            }
            // Reject an immediate 180-degree turn relative to the current direction.
            if (ndx == -dx && ndy == -dy) {
                return;
            }
            if (ndx == dx && ndy == dy) {
                return;
            }
            pendingDx = ndx;
            pendingDy = ndy;
        }

        private void togglePause() {
            if (state == State.RUNNING) {
                state = State.PAUSED;
                timer.stop();
                repaint();
            } else if (state == State.PAUSED) {
                state = State.RUNNING;
                timer.start();
                repaint();
            }
        }

        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP, KeyEvent.VK_W -> setDirection(0, -1);
                case KeyEvent.VK_DOWN, KeyEvent.VK_S -> setDirection(0, 1);
                case KeyEvent.VK_LEFT, KeyEvent.VK_A -> setDirection(-1, 0);
                case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> setDirection(1, 0);
                case KeyEvent.VK_P -> togglePause();
                case KeyEvent.VK_R -> resetGame();
                case KeyEvent.VK_SPACE -> {
                    if (state == State.READY) {
                        state = State.RUNNING;
                        timer.start();
                    } else if (state == State.RUNNING || state == State.PAUSED) {
                        togglePause();
                    } else {
                        startNewGame();
                    }
                }
                case KeyEvent.VK_ENTER -> {
                    if (state == State.READY || state == State.GAME_OVER) {
                        startNewGame();
                    }
                }
                default -> {
                    // ignore other keys
                }
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
        }

        @Override
        public void keyTyped(KeyEvent e) {
        }

        // ---------- High scores ----------
        private void loadHighScores() {
            highScores.clear();
            try {
                if (Files.exists(highScorePath)) {
                    for (String line : Files.readAllLines(highScorePath)) {
                        try {
                            highScores.add(Integer.parseInt(line.trim()));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            } catch (IOException ignored) {
            }
            highScores.sort(Collections.reverseOrder());
            if (highScores.size() > 5) {
                highScores.subList(5, highScores.size()).clear();
            }
        }

        private void recordScore(int newScore) {
            highScores.add(newScore);
            highScores.sort(Collections.reverseOrder());
            if (highScores.size() > 5) {
                highScores.subList(5, highScores.size()).clear();
            }
            best = highScores.isEmpty() ? 0 : highScores.get(0);
            try {
                List<String> lines = new ArrayList<>();
                for (int value : highScores) {
                    lines.add(String.valueOf(value));
                }
                Files.write(highScorePath, lines);
            } catch (IOException ignored) {
            }
        }

        // ---------- Rendering ----------
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            drawBoard(g2);
            drawObstacles(g2);
            drawFood(g2);
            drawSnake(g2);
            drawHud(g2);

            if (state == State.READY) {
                drawOverlay(g2, "SNAKE",
                        new String[]{
                                "Use Arrow keys or WASD to move",
                                "SPACE: start / pause     P: pause     R: restart",
                                "Eat the food, avoid walls, your tail and blocks."
                        },
                        "Press SPACE or an Arrow key to begin");
            } else if (state == State.PAUSED) {
                drawOverlay(g2, "PAUSED",
                        new String[]{"Take a breath."},
                        "Press SPACE or P to resume");
            } else if (state == State.GAME_OVER) {
                String[] lines = new String[2 + highScores.size()];
                lines[0] = "Score: " + score + "     Level: " + level;
                lines[1] = "Best: " + best;
                for (int i = 0; i < highScores.size(); i++) {
                    lines[i + 2] = (i + 1) + ". " + highScores.get(i);
                }
                drawOverlay(g2, won ? "YOU WIN!" : "GAME OVER", lines,
                        "Press SPACE or ENTER to play again");
            }

            g2.dispose();
        }

        private void drawBoard(Graphics2D g2) {
            GradientPaint gradient = new GradientPaint(0, HUD, BG_TOP, 0, HEIGHT, BG_BOTTOM);
            g2.setPaint(gradient);
            g2.fillRect(0, HUD, WIDTH, ROWS * CELL);

            g2.setStroke(new BasicStroke(1f));
            g2.setColor(new Color(51, 65, 85, 55));
            for (int x = 0; x <= COLS; x++) {
                g2.drawLine(x * CELL, HUD, x * CELL, HEIGHT);
            }
            for (int y = 0; y <= ROWS; y++) {
                g2.drawLine(0, HUD + y * CELL, WIDTH, HUD + y * CELL);
            }
        }

        private void drawHud(Graphics2D g2) {
            g2.setColor(HUD_BG);
            g2.fillRect(0, 0, WIDTH, HUD);

            g2.setColor(new Color(51, 65, 85));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(0, HUD, WIDTH, HUD);

            g2.setFont(new Font("SansSerif", Font.BOLD, 17));
            g2.setColor(TEXT);
            g2.drawString("Score: " + score, 20, 34);

            String levelText = "Level: " + level;
            int levelWidth = g2.getFontMetrics().stringWidth(levelText);
            g2.drawString(levelText, (WIDTH - levelWidth) / 2, 34);

            String bestText = "Best: " + best;
            int bestWidth = g2.getFontMetrics().stringWidth(bestText);
            g2.setColor(MUTED);
            g2.drawString(bestText, WIDTH - bestWidth - 20, 34);
        }

        private void drawSnake(Graphics2D g2) {
            for (int i = snake.size() - 1; i >= 0; i--) {
                Point p = snake.get(i);
                int x = p.x * CELL;
                int y = HUD + p.y * CELL;

                float t = snake.size() <= 1 ? 0f : (float) i / (snake.size() - 1);
                Color color = blend(SNAKE_HEAD, SNAKE_TAIL, t);

                g2.setColor(new Color(0, 0, 0, 70));
                g2.fillRoundRect(x + 4, y + 5, CELL - 6, CELL - 6, 9, 9);
                g2.setColor(color);
                g2.fillRoundRect(x + 2, y + 2, CELL - 4, CELL - 4, 9, 9);

                if (i == 0) {
                    g2.setColor(new Color(220, 252, 231));
                    g2.fillRoundRect(x + 5, y + 5, CELL - 10, CELL - 10, 6, 6);
                    drawEyes(g2, x, y);
                }
            }
        }

        private void drawEyes(Graphics2D g2, int x, int y) {
            double cx = x + CELL / 2.0;
            double cy = y + CELL / 2.0;
            double forwardX = dx * 5.0;
            double forwardY = dy * 5.0;
            double perpX = -dy * 5.0;
            double perpY = dx * 5.0;

            int[] eyeX = {
                    (int) Math.round(cx + forwardX + perpX),
                    (int) Math.round(cx + forwardX - perpX)
            };
            int[] eyeY = {
                    (int) Math.round(cy + forwardY + perpY),
                    (int) Math.round(cy + forwardY - perpY)
            };

            for (int i = 0; i < 2; i++) {
                g2.setColor(Color.WHITE);
                g2.fillOval(eyeX[i] - 3, eyeY[i] - 3, 6, 6);
                g2.setColor(new Color(15, 23, 42));
                g2.fillOval(eyeX[i] - 2 + dx, eyeY[i] - 2 + dy, 4, 4);
            }
        }

        private void drawFood(Graphics2D g2) {
            if (food == null) {
                return;
            }
            int x = food.x * CELL;
            int y = HUD + food.y * CELL;
            double pulse = (Math.sin(System.currentTimeMillis() / 170.0) + 1.0) / 2.0;

            g2.setColor(new Color(248, 113, 113, 50 + (int) (60 * pulse)));
            g2.fillOval(x - 1, y - 1, CELL + 2, CELL + 2);

            g2.setColor(FOOD);
            g2.fillOval(x + 4, y + 4, CELL - 8, CELL - 8);
            g2.setColor(new Color(254, 202, 202));
            g2.fillOval(x + 8, y + 8, 5, 5);

            g2.setColor(new Color(74, 222, 128));
            g2.fillOval(x + CELL / 2, y + 2, 6, 4);
        }

        private void drawObstacles(Graphics2D g2) {
            for (Point p : obstacles) {
                int x = p.x * CELL;
                int y = HUD + p.y * CELL;
                g2.setColor(OBSTACLE);
                g2.fillRoundRect(x + 2, y + 2, CELL - 4, CELL - 4, 7, 7);
                g2.setColor(new Color(100, 116, 139));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x + 2, y + 2, CELL - 4, CELL - 4, 7, 7);
                g2.drawLine(x + 7, y + 7, x + CELL - 7, y + CELL - 7);
                g2.drawLine(x + CELL - 7, y + 7, x + 7, y + CELL - 7);
            }
        }

        private void drawOverlay(Graphics2D g2, String title, String[] lines, String footer) {
            g2.setColor(new Color(2, 6, 23, 195));
            g2.fillRect(0, HUD, WIDTH, ROWS * CELL);

            int centerY = HUD + (ROWS * CELL) / 2;

            g2.setColor(TEXT);
            g2.setFont(new Font("SansSerif", Font.BOLD, 48));
            drawCentered(g2, title, centerY - 120);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            int y = centerY - 60;
            for (String line : lines) {
                g2.setColor(new Color(203, 213, 225));
                drawCentered(g2, line, y);
                y += 28;
            }

            g2.setFont(new Font("SansSerif", Font.BOLD, 17));
            g2.setColor(SNAKE_HEAD);
            drawCentered(g2, footer, centerY + 140);
        }

        private void drawCentered(Graphics2D g2, String text, int y) {
            FontMetrics fm = g2.getFontMetrics();
            int x = (WIDTH - fm.stringWidth(text)) / 2;
            g2.drawString(text, x, y);
        }

        private static Color blend(Color from, Color to, float t) {
            t = Math.max(0f, Math.min(1f, t));
            int r = Math.round(from.getRed() + (to.getRed() - from.getRed()) * t);
            int g = Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * t);
            int b = Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * t);
            return new Color(r, g, b);
        }
    }

    /**
     * Tiny procedural sound generator (no external audio files needed).
     * Fails silently when no audio device is available.
     */
    private static class Sound {
        static void play(float hz, int durationMs) {
            Thread thread = new Thread(() -> {
                try {
                    float sampleRate = 8000f;
                    int samples = (int) (sampleRate * durationMs / 1000.0);
                    byte[] buffer = new byte[samples * 2];

                    for (int i = 0; i < samples; i++) {
                        double envelope = 1.0 - (double) i / samples;
                        double angle = 2.0 * Math.PI * hz * i / sampleRate;
                        short value = (short) (Math.sin(angle) * 12000 * envelope);
                        buffer[2 * i] = (byte) (value & 0xff);
                        buffer[2 * i + 1] = (byte) ((value >> 8) & 0xff);
                    }

                    AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
                    try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                        line.open(format);
                        line.start();
                        line.write(buffer, 0, buffer.length);
                        line.drain();
                    }
                } catch (Throwable ignored) {
                }
            }, "snake-sound");
            thread.setDaemon(true);
            thread.start();
        }
    }
}
