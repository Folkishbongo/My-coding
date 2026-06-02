import javax.swing.*; // This imports the window tools
import java.awt.*;    // This imports layout tools
import java.awt.event.*; // This imports the "listener" for clicks

public class PlackBenis {
    
    // We create these as "static" so our main method can use them easily
    private static int count = 0;

    public static void main(String[] args) {
        // 1. Create the Window (JFrame)
        JFrame frame = new JFrame("My Cool Counter");
        frame.setSize(300, 200); // Width and Height
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Stop program when closed
        frame.setLayout(new FlowLayout()); // Arranges items in a simple row

        // 2. Create the Label (To show the number)
        JLabel label = new JLabel("Clicks: 0");
        label.setFont(new Font("Arial", Font.BOLD, 24)); // Make the text look nice

        // 3. Create the Button
        JButton button = new JButton("Click Me!");

        // 4. Tell the button what to do when clicked
        // This is called an "ActionListener"
        button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                count++; // Increase the count by 1
                label.setText("Clicks: " + count); // Update the text on the screen
            }
        });

        // 5. Add the label and button to the window
        frame.add(label);
        frame.add(button);

        // 6. Make it visible
        frame.setVisible(true);
    }
}