import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;

public class Calculator extends JFrame {

    private JTextField display;
    private JTextArea historyArea;
    private String expression = "";
    private ArrayList<String> history = new ArrayList<>();

    // Theme colors
    private final Color BG = new Color(28, 28, 35);
    private final Color DISPLAY_BG = new Color(18, 18, 24);
    private final Color NUM_BTN = new Color(55, 55, 70);
    private final Color OP_BTN = new Color(255, 149, 0);
    private final Color CLEAR_BTN = new Color(210, 65, 65);
    private final Color EQ_BTN = new Color(52, 199, 89);
    private final Color TEXT_COLOR = Color.WHITE;

    public Calculator() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        // --- Display ---
        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("SansSerif", Font.BOLD, 36));
        display.setBackground(DISPLAY_BG);
        display.setForeground(TEXT_COLOR);
        display.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        display.setCaretColor(Color.ORANGE);

        // --- Buttons panel ---
        JPanel btnPanel = new JPanel(new GridLayout(5, 4, 8, 8));
        btnPanel.setBackground(BG);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] buttons = {
            "C", "±", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "0", ".", "⌫", "="
        };

        for (String label : buttons) {
            JButton btn = createButton(label);
            btn.addActionListener(e -> handleButton(label));
            btnPanel.add(btn);
        }

        // --- History panel ---
        historyArea = new JTextArea(8, 15);
        historyArea.setEditable(false);
        historyArea.setBackground(new Color(20, 20, 28));
        historyArea.setForeground(new Color(180, 180, 200));
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        historyArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 90)),
            "History", 0, 0,
            new Font("SansSerif", Font.BOLD, 11), new Color(150, 150, 170)));
        scrollPane.setBackground(BG);
        scrollPane.setPreferredSize(new Dimension(200, 0));

        // Clear history button
        JButton clearHistory = new JButton("Clear History");
        clearHistory.setBackground(new Color(50, 50, 65));
        clearHistory.setForeground(new Color(180, 180, 200));
        clearHistory.setFocusPainted(false);
        clearHistory.setBorderPainted(false);
        clearHistory.setFont(new Font("SansSerif", Font.PLAIN, 11));
        clearHistory.addActionListener(e -> { history.clear(); historyArea.setText(""); });

        JPanel historyPanel = new JPanel(new BorderLayout(5, 5));
        historyPanel.setBackground(BG);
        historyPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 10));
        historyPanel.add(scrollPane, BorderLayout.CENTER);
        historyPanel.add(clearHistory, BorderLayout.SOUTH);

        // --- Main layout ---
        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBackground(BG);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 0));
        centerPanel.add(display, BorderLayout.NORTH);
        centerPanel.add(btnPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);

        pack();
        setSize(520, 520);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createButton(String label) {
        JButton btn = new JButton(label) {
            private float alpha = 0f;
            private Timer fadeTimer;

            {
                addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        alpha = 0.3f;
                        if (fadeTimer != null) fadeTimer.stop();
                        fadeTimer = new Timer(30, ev -> {
                            alpha -= 0.05f;
                            if (alpha <= 0) { alpha = 0; ((Timer)ev.getSource()).stop(); }
                            repaint();
                        });
                        fadeTimer.start();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                if (alpha > 0) {
                    g2.setColor(new Color(1f, 1f, 1f, alpha));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                }
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {}
        };

        btn.setFont(new Font("SansSerif", Font.BOLD, 20));
        btn.setForeground(TEXT_COLOR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(70, 70));

        switch (label) {
            case "C":  btn.setBackground(CLEAR_BTN); break;
            case "=":  btn.setBackground(EQ_BTN); break;
            case "+": case "−": case "×": case "÷":
                btn.setBackground(OP_BTN); break;
            case "±": case "%":
                btn.setBackground(new Color(80, 80, 100)); break;
            default:
                btn.setBackground(NUM_BTN); break;
        }
        return btn;
    }

    private double lastResult = 0;
    private String pendingOp = "";
    private boolean justEvaluated = false;

    private void handleButton(String label) {
        switch (label) {
            case "C":
                expression = "";
                display.setText("0");
                justEvaluated = false;
                break;
            case "⌫":
                if (expression.length() > 0) {
                    expression = expression.substring(0, expression.length() - 1);
                    display.setText(expression.isEmpty() ? "0" : expression);
                }
                break;
            case "±":
                try {
                    double val = Double.parseDouble(display.getText());
                    val = -val;
                    display.setText(formatResult(val));
                    expression = display.getText();
                } catch (NumberFormatException ignored) {}
                break;
            case "%":
                try {
                    double val = Double.parseDouble(display.getText()) / 100;
                    display.setText(formatResult(val));
                    expression = display.getText();
                } catch (NumberFormatException ignored) {}
                break;
            case "=":
                evaluateExpression();
                break;
            default:
                if (justEvaluated && (label.matches("[0-9.]"))) {
                    expression = "";
                    justEvaluated = false;
                }
                String op = label;
                if (op.equals("÷")) op = "/";
                else if (op.equals("×")) op = "*";
                else if (op.equals("−")) op = "-";
                expression += op;
                display.setText(expression);
        }
    }

    private void evaluateExpression() {
        if (expression.isEmpty()) return;
        try {
            String expr = expression.replace("÷", "/").replace("×", "*").replace("−", "-");
            double result = eval(expr);
            String histEntry = expression + " = " + formatResult(result);
            history.add(0, histEntry);
            if (history.size() > 50) history.remove(history.size() - 1);
            StringBuilder sb = new StringBuilder();
            for (String h : history) sb.append(h).append("\n");
            historyArea.setText(sb.toString());
            display.setText(formatResult(result));
            expression = formatResult(result);
            justEvaluated = true;
        } catch (Exception e) {
            display.setText("Error");
            expression = "";
        }
    }

    private String formatResult(double val) {
        if (val == Math.floor(val) && !Double.isInfinite(val)) return String.valueOf((long) val);
        return String.valueOf(val);
    }

    // Simple expression evaluator supporting +, -, *, /
    private double eval(String expr) {
        expr = expr.trim();
        // Find last + or - (not part of a number at start)
        int i = expr.length() - 1;
        int parenDepth = 0;
        for (; i >= 0; i--) {
            char c = expr.charAt(i);
            if (c == ')') parenDepth++;
            else if (c == '(') parenDepth--;
            if (parenDepth == 0 && (c == '+' || c == '-') && i > 0) {
                return eval(expr.substring(0, i)) + (c == '+' ? 1 : -1) * eval(expr.substring(i + 1));
            }
        }
        // Find last * or /
        for (i = expr.length() - 1; i >= 0; i--) {
            char c = expr.charAt(i);
            if (c == ')') parenDepth++;
            else if (c == '(') parenDepth--;
            if (parenDepth == 0 && (c == '*' || c == '/') && i > 0) {
                double left = eval(expr.substring(0, i));
                double right = eval(expr.substring(i + 1));
                return c == '*' ? left * right : left / right;
            }
        }
        // Strip parens
        if (expr.startsWith("(") && expr.endsWith(")")) return eval(expr.substring(1, expr.length() - 1));
        return Double.parseDouble(expr);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculator::new);
    }
}