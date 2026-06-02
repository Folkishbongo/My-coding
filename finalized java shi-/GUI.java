import javax.swing.*;
import java.awt.FlowLayout;
public class GUI {
    public static void main(String[] args) {
        JFrame GUIz = new JFrame("GUI");
        GUIz.setLayout(new FlowLayout());
        GUIz.setSize(500, 500);
        GUIz.add(new JLabel("Message for reading"));
        GUIz.add(new JButton("Button for clicking"));
        GUIz.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        GUIz.setVisible(true);
    }
}
