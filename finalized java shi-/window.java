import javax.swing.*;
public class window {
    public static void setup() {
        JFrame window = new JFrame("My cool window");
        window.setSize(400, 400);
        window.setDefaultCloseOperation(window.EXIT_ON_CLOSE);
        window.setVisible(true);
    }
    public static void main(String[] args) {
        setup();
    }
}