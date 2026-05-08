import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class DrawingBoard extends JFrame {

    private DrawingPanel drawingPanel;
    private Color currentColor = Color.BLACK;
    private int brushSize = 5;

    public DrawingBoard() {
        setTitle("Drawing Board");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        drawingPanel = new DrawingPanel();

        // --- Toolbar ---
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        toolbar.setBackground(new Color(45, 45, 48));

        // Color chooser button
        JButton colorBtn = new JButton("🎨 Color");
        colorBtn.setFocusPainted(false);
        colorBtn.setBackground(new Color(70, 130, 180));
        colorBtn.setForeground(Color.WHITE);
        colorBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        colorBtn.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "Pick a Color", currentColor);
            if (chosen != null) currentColor = chosen;
        });

        // Brush size spinner
        JLabel sizeLabel = new JLabel("  Brush Size: ");
        sizeLabel.setForeground(Color.WHITE);
        sizeLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(5, 1, 50, 1);
        JSpinner sizeSpinner = new JSpinner(spinnerModel);
        sizeSpinner.setMaximumSize(new Dimension(60, 30));
        sizeSpinner.addChangeListener(e -> brushSize = (int) sizeSpinner.getValue());

        // Clear button
        JButton clearBtn = new JButton("🗑 Clear");
        clearBtn.setFocusPainted(false);
        clearBtn.setBackground(new Color(200, 70, 70));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        clearBtn.addActionListener(e -> drawingPanel.clearCanvas());

        // Undo button
        JButton undoBtn = new JButton("↩ Undo");
        undoBtn.setFocusPainted(false);
        undoBtn.setBackground(new Color(100, 100, 100));
        undoBtn.setForeground(Color.WHITE);
        undoBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        undoBtn.addActionListener(e -> drawingPanel.undo());

        // Save button
        JButton saveBtn = new JButton("💾 Save");
        saveBtn.setFocusPainted(false);
        saveBtn.setBackground(new Color(60, 160, 90));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        saveBtn.addActionListener(e -> saveDrawing());

        toolbar.add(colorBtn);
        toolbar.addSeparator(new Dimension(10, 0));
        toolbar.add(sizeLabel);
        toolbar.add(sizeSpinner);
        toolbar.addSeparator(new Dimension(10, 0));
        toolbar.add(undoBtn);
        toolbar.addSeparator(new Dimension(10, 0));
        toolbar.add(clearBtn);
        toolbar.addSeparator(new Dimension(10, 0));
        toolbar.add(saveBtn);

        add(toolbar, BorderLayout.NORTH);
        add(drawingPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private void saveDrawing() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("drawing.png"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fc.getSelectedFile();
                if (!file.getName().endsWith(".png")) file = new File(file.getAbsolutePath() + ".png");
                ImageIO.write(drawingPanel.getImage(), "png", file);
                JOptionPane.showMessageDialog(this, "Saved to: " + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving: " + ex.getMessage());
            }
        }
    }

    // ---- Inner Drawing Panel ----
    class DrawingPanel extends JPanel {

        private BufferedImage canvas;
        private Graphics2D g2d;
        private int lastX, lastY;
        private ArrayList<BufferedImage> history = new ArrayList<>();

        public DrawingPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(900, 650));

            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    saveState();
                    lastX = e.getX();
                    lastY = e.getY();
                    drawDot(e.getX(), e.getY());
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) {
                    drawLine(lastX, lastY, e.getX(), e.getY());
                    lastX = e.getX();
                    lastY = e.getY();
                }
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            canvas = new BufferedImage(getWidth() > 0 ? getWidth() : 900,
                    getHeight() > 0 ? getHeight() : 650,
                    BufferedImage.TYPE_INT_ARGB);
            g2d = canvas.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        }

        private void ensureCanvas() {
            if (canvas == null) {
                canvas = new BufferedImage(Math.max(getWidth(), 900), Math.max(getHeight(), 650),
                        BufferedImage.TYPE_INT_ARGB);
                g2d = canvas.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            }
        }

        private void drawDot(int x, int y) {
            ensureCanvas();
            g2d.setColor(currentColor);
            g2d.fillOval(x - brushSize / 2, y - brushSize / 2, brushSize, brushSize);
            repaint();
        }

        private void drawLine(int x1, int y1, int x2, int y2) {
            ensureCanvas();
            g2d.setColor(currentColor);
            g2d.setStroke(new BasicStroke(brushSize, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(x1, y1, x2, y2);
            repaint();
        }

        public void clearCanvas() {
            ensureCanvas();
            saveState();
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            repaint();
        }

        public void saveState() {
            ensureCanvas();
            BufferedImage copy = new BufferedImage(canvas.getWidth(), canvas.getHeight(), canvas.getType());
            Graphics2D cg = copy.createGraphics();
            cg.drawImage(canvas, 0, 0, null);
            cg.dispose();
            history.add(copy);
            if (history.size() > 30) history.remove(0);
        }

        public void undo() {
            if (!history.isEmpty()) {
                canvas = history.remove(history.size() - 1);
                g2d = canvas.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                repaint();
            }
        }

        public BufferedImage getImage() {
            return canvas;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (canvas != null) g.drawImage(canvas, 0, 0, null);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DrawingBoard::new);
    }
}