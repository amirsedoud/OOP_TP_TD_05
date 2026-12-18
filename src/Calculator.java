import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.HashMap;
import java.util.Map;

/**
 * Exercise 1 (Swing): Interactive calculator with a custom theme,
 * animated button feedback, keyboard support and a calculation history.
 */
public class Calculator extends JFrame {

    // ---------- Theme ----------
    private static final Color BG = new Color(15, 23, 42);
    private static final Color PANEL = new Color(30, 41, 59);
    private static final Color PANEL_LIGHT = new Color(51, 65, 85);
    private static final Color DISPLAY_BG = new Color(10, 15, 28);
    private static final Color TEXT = new Color(241, 245, 249);
    private static final Color MUTED = new Color(148, 163, 184);
    private static final Color ACCENT = new Color(249, 115, 22);
    private static final Color FUNCTION = new Color(71, 85, 105);
    private static final Color NUMBER = new Color(38, 52, 73);
    private static final Color EQUALS = new Color(16, 185, 129);
    private static final Color ERROR = new Color(248, 113, 113);

    // ---------- Calculator state ----------
    private String current = "0";
    private double stored = 0;
    private String pendingOp = null;
    private boolean freshOperand = true;
    private boolean errorState = false;

    // ---------- UI ----------
    private final JTextField display = new JTextField("0");
    private final JLabel expressionLabel = new JLabel(" ");
    private final JTextArea historyArea = new JTextArea();
    private final Map<String, ThemeButton> buttons = new HashMap<>();

    public Calculator() {
        super("OOP TD-TP 5 - Calculator");
        buildUi();
        bindKeyboard();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 610);
        setMinimumSize(new Dimension(720, 540));
        setLocationRelativeTo(null);
    }

    private void buildUi() {
        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(22, 22, 22, 22));

        // ---- Left column: title + display + keypad ----
        JPanel left = new JPanel(new BorderLayout(0, 16));
        left.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JLabel title = new JLabel("Calculator");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        top.add(title, BorderLayout.NORTH);

        JPanel displayPanel = new JPanel(new BorderLayout(0, 4));
        displayPanel.setBackground(DISPLAY_BG);
        displayPanel.setBorder(new CompoundBorder(
                new LineBorder(new Color(51, 65, 85), 1, true),
                new EmptyBorder(12, 18, 12, 18)));

        expressionLabel.setForeground(MUTED);
        expressionLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        display.setEditable(false);
        display.setFocusable(false);
        display.setBackground(DISPLAY_BG);
        display.setForeground(TEXT);
        display.setFont(new Font("SansSerif", Font.BOLD, 38));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setBorder(null);

        displayPanel.add(expressionLabel, BorderLayout.NORTH);
        displayPanel.add(display, BorderLayout.CENTER);
        top.add(displayPanel, BorderLayout.CENTER);
        left.add(top, BorderLayout.NORTH);

        JPanel keypad = new JPanel(new GridLayout(5, 4, 10, 10));
        keypad.setOpaque(false);

        addButton(keypad, "C", FUNCTION, e -> clearAll());
        addButton(keypad, "\u232B", FUNCTION, e -> backspace());
        addButton(keypad, "%", FUNCTION, e -> percent());
        addButton(keypad, "\u00F7", ACCENT, e -> operator("/"));

        addButton(keypad, "7", NUMBER, e -> digit("7"));
        addButton(keypad, "8", NUMBER, e -> digit("8"));
        addButton(keypad, "9", NUMBER, e -> digit("9"));
        addButton(keypad, "\u00D7", ACCENT, e -> operator("*"));

        addButton(keypad, "4", NUMBER, e -> digit("4"));
        addButton(keypad, "5", NUMBER, e -> digit("5"));
        addButton(keypad, "6", NUMBER, e -> digit("6"));
        addButton(keypad, "\u2212", ACCENT, e -> operator("-"));

        addButton(keypad, "1", NUMBER, e -> digit("1"));
        addButton(keypad, "2", NUMBER, e -> digit("2"));
        addButton(keypad, "3", NUMBER, e -> digit("3"));
        addButton(keypad, "+", ACCENT, e -> operator("+"));

        addButton(keypad, "\u00B1", NUMBER, e -> toggleSign());
        addButton(keypad, "0", NUMBER, e -> digit("0"));
        addButton(keypad, ".", NUMBER, e -> decimal());
        addButton(keypad, "=", EQUALS, e -> equalsPressed());

        left.add(keypad, BorderLayout.CENTER);

        // ---- Right column: history ----
        JPanel historyPanel = new JPanel(new BorderLayout(0, 10));
        historyPanel.setBackground(PANEL);
        historyPanel.setPreferredSize(new Dimension(250, 0));
        historyPanel.setBorder(new CompoundBorder(
                new LineBorder(new Color(51, 65, 85), 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        JLabel historyTitle = new JLabel("History");
        historyTitle.setForeground(TEXT);
        historyTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        historyPanel.add(historyTitle, BorderLayout.NORTH);

        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setBackground(PANEL);
        historyArea.setForeground(new Color(203, 213, 225));
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        historyArea.setBorder(new EmptyBorder(4, 4, 4, 4));

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(new LineBorder(new Color(51, 65, 85)));
        scroll.getViewport().setBackground(PANEL);
        historyPanel.add(scroll, BorderLayout.CENTER);

        JButton clearHistory = new JButton("Clear history");
        clearHistory.setFocusPainted(false);
        clearHistory.setBackground(PANEL_LIGHT);
        clearHistory.setForeground(TEXT);
        clearHistory.setFont(new Font("SansSerif", Font.BOLD, 13));
        clearHistory.setBorder(new EmptyBorder(8, 12, 8, 12));
        clearHistory.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearHistory.addActionListener(e -> historyArea.setText(""));
        historyPanel.add(clearHistory, BorderLayout.SOUTH);

        content.add(left, BorderLayout.CENTER);
        content.add(historyPanel, BorderLayout.EAST);
        setContentPane(content);
    }

    private void addButton(JPanel panel, String label, Color base, java.util.function.Consumer<ThemeButton> action) {
        ThemeButton button = new ThemeButton(label, base);
        button.addActionListener(e -> {
            button.pulse();
            action.accept(button);
        });
        buttons.put(label, button);
        panel.add(button);
    }

    private void bindKeyboard() {
        bind(KeyEvent.VK_0, 0, "0");
        bind(KeyEvent.VK_1, 0, "1");
        bind(KeyEvent.VK_2, 0, "2");
        bind(KeyEvent.VK_3, 0, "3");
        bind(KeyEvent.VK_4, 0, "4");
        bind(KeyEvent.VK_5, 0, "5");
        bind(KeyEvent.VK_6, 0, "6");
        bind(KeyEvent.VK_7, 0, "7");
        bind(KeyEvent.VK_8, 0, "8");
        bind(KeyEvent.VK_9, 0, "9");

        bind(KeyEvent.VK_NUMPAD0, 0, "0");
        bind(KeyEvent.VK_NUMPAD1, 0, "1");
        bind(KeyEvent.VK_NUMPAD2, 0, "2");
        bind(KeyEvent.VK_NUMPAD3, 0, "3");
        bind(KeyEvent.VK_NUMPAD4, 0, "4");
        bind(KeyEvent.VK_NUMPAD5, 0, "5");
        bind(KeyEvent.VK_NUMPAD6, 0, "6");
        bind(KeyEvent.VK_NUMPAD7, 0, "7");
        bind(KeyEvent.VK_NUMPAD8, 0, "8");
        bind(KeyEvent.VK_NUMPAD9, 0, "9");

        bind(KeyEvent.VK_PERIOD, 0, ".");
        bind(KeyEvent.VK_DECIMAL, 0, ".");
        bind(KeyEvent.VK_ENTER, 0, "=");
        bind(KeyEvent.VK_EQUALS, 0, "=");
        bind(KeyEvent.VK_BACK_SPACE, 0, "\u232B");
        bind(KeyEvent.VK_ESCAPE, 0, "C");
        bind(KeyEvent.VK_DELETE, 0, "C");
        bind(KeyEvent.VK_SLASH, 0, "\u00F7");
        bind(KeyEvent.VK_DIVIDE, 0, "\u00F7");
        bind(KeyEvent.VK_MULTIPLY, 0, "\u00D7");
        bind(KeyEvent.VK_SUBTRACT, 0, "\u2212");
        bind(KeyEvent.VK_ADD, 0, "+");
        bind(KeyEvent.VK_MINUS, 0, "\u2212");
        bind(KeyEvent.VK_EQUALS, InputEvent.SHIFT_DOWN_MASK, "+");
        bind(KeyEvent.VK_8, InputEvent.SHIFT_DOWN_MASK, "\u00D7");
    }

    private void bind(int keyCode, int modifiers, String buttonLabel) {
        ThemeButton button = buttons.get(buttonLabel);
        if (button == null) {
            return;
        }
        KeyStroke stroke = KeyStroke.getKeyStroke(keyCode, modifiers);
        String actionKey = "press-" + buttonLabel + "-" + modifiers;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(stroke, actionKey);
        getRootPane().getActionMap().put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                button.doClick(0);
            }
        });
    }

    // ---------- Calculator logic ----------
    private void digit(String d) {
        if (errorState) {
            clearAll();
        }
        if (freshOperand || current.equals("0")) {
            current = d;
            freshOperand = false;
        } else if (current.length() < 15) {
            current += d;
        }
        updateDisplay();
    }

    private void decimal() {
        if (errorState) {
            clearAll();
        }
        if (freshOperand) {
            current = "0.";
            freshOperand = false;
        } else if (!current.contains(".")) {
            current += ".";
        }
        updateDisplay();
    }

    private void operator(String op) {
        if (errorState) {
            return;
        }
        double value = Double.parseDouble(current);

        if (pendingOp != null && !freshOperand) {
            String left = format(stored);
            String right = current;
            Double result = apply(stored, value, pendingOp);
            if (result == null) {
                showError();
                return;
            }
            appendHistory(left + " " + pretty(pendingOp) + " " + right + " = " + format(result));
            stored = result;
            current = format(result);
        } else {
            stored = value;
        }

        pendingOp = op;
        freshOperand = true;
        expressionLabel.setText(format(stored) + " " + pretty(op));
        updateDisplay();
    }

    private void equalsPressed() {
        if (errorState || pendingOp == null) {
            return;
        }
        double value = Double.parseDouble(current);
        String left = format(stored);
        String right = current;

        Double result = apply(stored, value, pendingOp);
        if (result == null) {
            showError();
            return;
        }

        appendHistory(left + " " + pretty(pendingOp) + " " + right + " = " + format(result));
        current = format(result);
        stored = result;
        pendingOp = null;
        freshOperand = true;
        expressionLabel.setText(" ");
        updateDisplay();
    }

    private void percent() {
        if (errorState) {
            return;
        }
        double value = Double.parseDouble(current) / 100.0;
        current = format(value);
        freshOperand = (pendingOp == null);
        updateDisplay();
    }

    private void toggleSign() {
        if (errorState || current.equals("0")) {
            return;
        }
        if (current.startsWith("-")) {
            current = current.substring(1);
        } else {
            current = "-" + current;
        }
        freshOperand = (pendingOp == null);
        updateDisplay();
    }

    private void backspace() {
        if (errorState) {
            clearAll();
            return;
        }
        if (freshOperand) {
            return;
        }
        if (current.length() <= 1) {
            current = "0";
        } else {
            current = current.substring(0, current.length() - 1);
            if (current.equals("-")) {
                current = "0";
            }
        }
        updateDisplay();
    }

    private void clearAll() {
        current = "0";
        stored = 0;
        pendingOp = null;
        freshOperand = true;
        errorState = false;
        expressionLabel.setText(" ");
        updateDisplay();
    }

    private void showError() {
        current = "Error";
        errorState = true;
        pendingOp = null;
        freshOperand = true;
        expressionLabel.setText("Cannot divide by zero");
        updateDisplay();
    }

    private Double apply(double a, double b, String op) {
        double result;
        switch (op) {
            case "+" -> result = a + b;
            case "-" -> result = a - b;
            case "*" -> result = a * b;
            case "/" -> {
                if (b == 0) {
                    return null;
                }
                result = a / b;
            }
            default -> {
                return null;
            }
        }
        if (!Double.isFinite(result)) {
            return null;
        }
        return result;
    }

    private String format(double value) {
        if (!Double.isFinite(value)) {
            return "Error";
        }
        if (value == 0) {
            return "0";
        }
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return BigDecimal.valueOf(value)
                .round(new MathContext(12))
                .stripTrailingZeros()
                .toPlainString();
    }

    private String pretty(String op) {
        return switch (op) {
            case "*" -> "\u00D7";
            case "/" -> "\u00F7";
            case "-" -> "\u2212";
            default -> op;
        };
    }

    private void updateDisplay() {
        display.setText(current);
        display.setForeground(errorState ? ERROR : TEXT);
    }

    private void appendHistory(String entry) {
        historyArea.append(entry + "\n");
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    // ---------- Custom animated button ----------
    private static class ThemeButton extends JButton {
        private final Color base;
        private float glow = 0f;
        private javax.swing.Timer glowTimer;

        ThemeButton(String text, Color base) {
            super(text);
            this.base = base;
            setFont(new Font("SansSerif", Font.BOLD, 20));
            setForeground(TEXT);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    glow = 1f;
                    stopGlow();
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    startGlow();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    repaint();
                }
            });
        }

        void pulse() {
            glow = 1f;
            repaint();
            startGlow();
        }

        private void stopGlow() {
            if (glowTimer != null) {
                glowTimer.stop();
            }
        }

        private void startGlow() {
            if (glowTimer == null) {
                glowTimer = new javax.swing.Timer(16, e -> {
                    glow -= 0.09f;
                    if (glow <= 0f) {
                        glow = 0f;
                        glowTimer.stop();
                    }
                    repaint();
                });
            }
            glowTimer.restart();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fill = base;
            if (getModel().isPressed()) {
                fill = base.darker();
            } else if (getModel().isRollover()) {
                fill = lighten(base, 0.12f);
            }
            if (glow > 0f) {
                fill = lighten(fill, glow * 0.35f);
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

            if (glow > 0f) {
                g2.setColor(new Color(255, 255, 255, (int) (110 * glow)));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
            }
            g2.dispose();

            super.paintComponent(g);
        }

        private static Color lighten(Color c, float amount) {
            int r = Math.min(255, Math.round(c.getRed() + (255 - c.getRed()) * amount));
            int g = Math.min(255, Math.round(c.getGreen() + (255 - c.getGreen()) * amount));
            int b = Math.min(255, Math.round(c.getBlue() + (255 - c.getBlue()) * amount));
            return new Color(r, g, b);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator().setVisible(true));
    }
}
