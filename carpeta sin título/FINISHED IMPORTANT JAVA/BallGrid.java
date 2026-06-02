import javax.swing.*;
import java.awt.*;

public class BallGrid extends JPanel {

    public static int rows = 10;
    public static int cols = 12;
    public static int cellSize = 30;

    public static int y = 5, x = 3;
    public static int y1 = 6, x1 = 4;
    public static int y2 = 7, x2 = 5;
    public static int y3 = 8, x3 = 6;

    public static boolean goingRight = true;
    public static boolean goingUp = true;

    public BallGrid() {
        setPreferredSize(new Dimension(cols * cellSize, rows * cellSize));
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // draw background grid
        g.setColor(Color.LIGHT_GRAY);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                g.fillRect(c * cellSize, r * cellSize, cellSize - 1, cellSize - 1);
            }
        }

        // draw the 4 trail points
        g.setColor(Color.RED);
        g.fillRect(x * cellSize,  y * cellSize,  cellSize - 1, cellSize - 1);
        g.fillRect(x1 * cellSize, y1 * cellSize, cellSize - 1, cellSize - 1);
        g.fillRect(x2 * cellSize, y2 * cellSize, cellSize - 1, cellSize - 1);
        g.fillRect(x3 * cellSize, y3 * cellSize, cellSize - 1, cellSize - 1);
    }

    public static void main(String[] args) throws Exception {

        JFrame frame = new JFrame("Ball Grid");
        BallGrid panel = new BallGrid();

        frame.add(panel);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        while (true) {
            Thread.sleep(150);

            // shift trail
            y3 = y2; x3 = x2;
            y2 = y1; x2 = x1;
            y1 = y;  x1 = x;

            // move
            if (goingRight) x++; else x--;
            if (goingUp)    y--; else y++;

            // bounce
            if (x == 0) goingRight = true;
            if (x == cols - 1) goingRight = false;
            if (y == 0) goingUp = false;
            if (y == rows - 1) goingUp = true;

            panel.repaint();
        }
    }
}
