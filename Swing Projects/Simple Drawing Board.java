import javax.swing.*;
    private Color currentColor = Color.BLACK;
    private int brushSize = 5;

    public DrawPanel() {
        setBackground(Color.WHITE);
        addMouseMotionListener(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (image == null) {
            image = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            g2 = image.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        g.drawImage(image, 0, 0, null);
    }

    public void setCurrentColor(Color color) {
        currentColor = color;
    }

    public void setBrushSize(int size) {
        brushSize = size;
    }

    public void clearCanvas() {
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();

        g2.setColor(currentColor);
        g2.setStroke(new BasicStroke(brushSize));
        g2.drawLine(prevX, prevY, x, y);

        repaint();

        prevX = x;
        prevY = y;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        prevX = e.getX();
        prevY = e.getY();
    }
}
public class Main {

    public static void main(String[] args) {

        new DrawingBoard();
    }
}