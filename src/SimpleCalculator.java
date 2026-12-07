
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SimpleCalculator extends JFrame implements ActionListener {

    // Display field
    JTextField display;

    // Controls whether a new calculation should start
    boolean startNewNumber = true;

    // Constructor
    SimpleCalculator() {

        // Window settings
        setTitle("Advanced Java Calculator");
        setSize(420, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(5, 5));
        mainPanel.setBackground(new Color(30, 30, 30));

        // Display
        display = new JTextField();

        display.setFont(new Font("Arial", Font.BOLD, 35));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);

        display.setBackground(new Color(45, 45, 45));
        display.setForeground(Color.WHITE);

        display.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        mainPanel.add(display, BorderLayout.NORTH);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(0, 4, 5, 5));

        buttonPanel.setBackground(new Color(30, 30, 30));

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        // Button names
        String[] buttons = {
                "(", ")", "C", "⌫",
                "7", "8", "9", "/",
                "4", "5", "6", "*",
                "1", "2", "3", "-",
                "0", ".", "=", "+"
        };

        // Create buttons
        for (String text : buttons) {

            JButton button = new JButton(text);

            button.setFont(new Font("Arial", Font.BOLD, 22));
            button.setFocusPainted(false);

            // Default button color
            button.setBackground(new Color(65, 65, 65));
            button.setForeground(Color.WHITE);

            // Operator buttons
            if (text.equals("+") ||
                    text.equals("-") ||
                    text.equals("*") ||
                    text.equals("/")) {

                button.setBackground(new Color(255, 152, 0));
            }

            // Equals button
            if (text.equals("=")) {

                button.setBackground(new Color(46, 125, 50));
            }

            // Clear button
            if (text.equals("C")) {

                button.setBackground(new Color(198, 40, 40));
            }

            button.addActionListener(this);

            buttonPanel.add(button);
        }

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Enable keyboard support
        addKeyboardSupport();

        // Show window
        setVisible(true);
    }

    // Handle button clicks
    @Override
    public void actionPerformed(ActionEvent e) {

        String command = e.getActionCommand();

        // Number buttons
        if (command.matches("[0-9]")) {

            if (startNewNumber) {

                display.setText(command);
                startNewNumber = false;

            } else {

                display.setText(display.getText() + command);
            }
        }

        // Decimal button
        else if (command.equals(".")) {

            if (canAddDecimal()) {

                String expression = display.getText();

                if (expression.isEmpty() ||
                        expression.endsWith("+") ||
                        expression.endsWith("-") ||
                        expression.endsWith("*") ||
                        expression.endsWith("/") ||
                        expression.endsWith("(")) {

                    display.setText(expression + "0.");

                } else {

                    display.setText(expression + ".");
                }

                startNewNumber = false;
            }
        }

        // Operators and brackets
        else if (command.matches("[+\\-*/()]")) {

            if (startNewNumber &&
                    !display.getText().isEmpty() &&
                    !isOperator(command)) {

                display.setText(command);
                startNewNumber = false;

            } else {

                display.setText(display.getText() + command);
                startNewNumber = false;
            }
        }

        // Equals button
        else if (command.equals("=")) {

            try {

                String expression = display.getText();

                if (expression.isEmpty()) {
                    return;
                }

                ExpressionParser parser =
                        new ExpressionParser(expression);

                double result = parser.calculate();

                if (!Double.isFinite(result)) {
                    throw new ArithmeticException();
                }

                display.setText(formatResult(result));

                startNewNumber = true;

            } catch (ArithmeticException ex) {

                display.setText("Cannot divide by zero");
                startNewNumber = true;

            } catch (Exception ex) {

                display.setText("Invalid Expression");
                startNewNumber = true;
            }
        }

        // Clear button
        else if (command.equals("C")) {

            display.setText("");
            startNewNumber = true;
        }

        // Backspace button
        else if (command.equals("⌫")) {

            String current = display.getText();

            if (!current.isEmpty()) {

                display.setText(
                        current.substring(0, current.length() - 1)
                );

                startNewNumber = false;
            }
        }
    }

    // Check whether a character is an operator
    private boolean isOperator(String value) {

        return value.equals("+") ||
                value.equals("-") ||
                value.equals("*") ||
                value.equals("/");
    }

    // Validate decimal point
    private boolean canAddDecimal() {

        String expression = display.getText();

        int lastOperator = Math.max(
                Math.max(expression.lastIndexOf("+"),
                        expression.lastIndexOf("-")),
                Math.max(expression.lastIndexOf("*"),
                        Math.max(expression.lastIndexOf("/"),
                                expression.lastIndexOf("(")))
        );

        String currentNumber =
                expression.substring(lastOperator + 1);

        return !currentNumber.contains(".");
    }

    // Format calculation result
    private String formatResult(double value) {

        if (Double.isFinite(value) && value == (long) value) {

            return String.valueOf((long) value);
        }

        return String.valueOf(value);
    }

    // Process keyboard input
    private void processInput(String command) {

        actionPerformed(new ActionEvent(
                this,
                ActionEvent.ACTION_PERFORMED,
                command
        ));
    }

    // Keyboard support
    private void addKeyboardSupport() {

        JComponent component = getRootPane();

        InputMap inputMap = component.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actionMap = component.getActionMap();

        // Number keys
        for (int i = 0; i <= 9; i++) {

            String key = String.valueOf(i);

            inputMap.put(
                    KeyStroke.getKeyStroke(key),
                    key
            );

            inputMap.put(
                    KeyStroke.getKeyStroke("NUMPAD" + i),
                    key
            );

            actionMap.put(key, new AbstractAction() {

                @Override
                public void actionPerformed(ActionEvent e) {

                    processInput(key);
                }
            });
        }

        // Other keyboard keys
        String[] keys = {
                "+", "-", "*", "/", ".",
                "(", ")",
                "ENTER", "BACK_SPACE", "ESCAPE"
        };

        for (String key : keys) {

            KeyStroke stroke;

            if (key.equals("ENTER")) {

                stroke = KeyStroke.getKeyStroke("ENTER");

            } else if (key.equals("BACK_SPACE")) {

                stroke = KeyStroke.getKeyStroke("BACK_SPACE");

            } else if (key.equals("ESCAPE")) {

                stroke = KeyStroke.getKeyStroke("ESCAPE");

            } else {

                stroke = KeyStroke.getKeyStroke(key);
            }

            inputMap.put(stroke, key);

            actionMap.put(key, new AbstractAction() {

                @Override
                public void actionPerformed(ActionEvent e) {

                    if (key.equals("ENTER")) {

                        processInput("=");

                    } else if (key.equals("BACK_SPACE")) {

                        processInput("⌫");

                    } else if (key.equals("ESCAPE")) {

                        processInput("C");

                    } else {

                        processInput(key);
                    }
                }
            });
        }
    }

    // Expression parser
    static class ExpressionParser {

        private final String expression;
        private int position = 0;

        ExpressionParser(String expression) {

            this.expression = expression;
        }

        // Addition and subtraction
        double parseExpression() {

            double value = parseTerm();

            while (position < expression.length()) {

                char operator = expression.charAt(position);

                if (operator == '+') {

                    position++;
                    value += parseTerm();

                } else if (operator == '-') {

                    position++;
                    value -= parseTerm();

                } else {

                    break;
                }
            }

            return value;
        }

        // Multiplication and division
        double parseTerm() {

            double value = parseFactor();

            while (position < expression.length()) {

                char operator = expression.charAt(position);

                if (operator == '*') {

                    position++;
                    value *= parseFactor();

                } else if (operator == '/') {

                    position++;

                    double divisor = parseFactor();

                    if (divisor == 0) {

                        throw new ArithmeticException(
                                "Cannot divide by zero"
                        );
                    }

                    value /= divisor;

                } else {

                    break;
                }
            }

            return value;
        }

        // Numbers, brackets and negative numbers
        double parseFactor() {

            if (position >= expression.length()) {

                throw new IllegalArgumentException(
                        "Invalid expression"
                );
            }

            char current = expression.charAt(position);

            // Negative number
            if (current == '-') {

                position++;
                return -parseFactor();
            }

            // Positive number
            if (current == '+') {

                position++;
                return parseFactor();
            }

            // Opening bracket
            if (current == '(') {

                position++;

                double value = parseExpression();

                if (position >= expression.length() ||
                        expression.charAt(position) != ')') {

                    throw new IllegalArgumentException(
                            "Missing closing bracket"
                    );
                }

                position++;

                return value;
            }

            // Read number
            int start = position;

            while (position < expression.length() &&
                    (Character.isDigit(expression.charAt(position)) ||
                            expression.charAt(position) == '.')) {

                position++;
            }

            if (start == position) {

                throw new IllegalArgumentException(
                        "Invalid number"
                );
            }

            String number =
                    expression.substring(start, position);

            return Double.parseDouble(number);
        }

        // Start calculation
        double calculate() {

            double result = parseExpression();

            if (position != expression.length()) {

                throw new IllegalArgumentException(
                        "Invalid expression"
                );
            }

            return result;
        }
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new SimpleCalculator());
    }
}
