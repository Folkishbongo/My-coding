import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Calculator extends JFrame implements ActionListener {

    JTextField display;
    double num1 = 0, num2 = 0, result = 0;
    char operator;

    public Calculator() {

        // Window
        setTitle("Calculator");
        setSize(300, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Display
        display = new JTextField();
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.BOLD, 24));
        add(display, BorderLayout.NORTH);

        // Number buttons grid
        JPanel numbers = new JPanel();
        numbers.setLayout(new GridLayout(4, 3, 5, 5));

        String[] numButtons = {"1","2","3","4","5","6","7","8","9","0",".","C"};
        for (String text : numButtons) {
            JButton b = new JButton(text);
            b.addActionListener(this);
            numbers.add(b);
        }

        add(numbers, BorderLayout.CENTER);

        // Operation buttons
        JPanel ops = new JPanel();
        ops.setLayout(new GridLayout(5, 1, 5, 5));

        String[] opButtons = {"+","-","*","/","="};
        for (String text : opButtons) {
            JButton b = new JButton(text);
            b.addActionListener(this);
            ops.add(b);
        }

        add(ops, BorderLayout.EAST);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String input = e.getActionCommand();

        if (input.charAt(0) >= '0' && input.charAt(0) <= '9' || input.equals(".")) {
            display.setText(display.getText() + input);
        }
        else if (input.equals("C")) {
            display.setText("");
        }
        else if (input.equals("=")) {
            num2 = Double.parseDouble(display.getText());

            switch (operator) {
                case '+': result = num1 + num2; break;
                case '-': result = num1 - num2; break;
                case '*': result = num1 * num2; break;
                case '/': result = num1 / num2; break;
            }

            display.setText(String.valueOf(result));
        }
        else {
            num1 = Double.parseDouble(display.getText());
            operator = input.charAt(0);
            display.setText("");
        }
    }

    public static void main(String[] args) {
        new Calculator();
    }
}
