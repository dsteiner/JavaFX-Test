package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class TriangulationSwing {

    private JTextField xAField, yAField, xBField, yBField, alphaField, betaField;
    private JCheckBox isMinecraftWinkel;
    private JTextArea resultArea;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TriangulationSwing().createAndShowGUI());
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Triangulation – Punkt C berechnen");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(520, 400);
        frame.setLocationRelativeTo(null);

        int row = 0;
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        xAField = createLabeledTextField(inputPanel, "xA:", row++                , gbc);
        yAField = createLabeledTextField(inputPanel, "yA:", row++, gbc);
        alphaField = createLabeledTextField(inputPanel, "Winkel α (°) – von A nach C:", row++, gbc);

        addSeparator(gbc, row++, inputPanel);

        xBField = createLabeledTextField(inputPanel, "xB:", row++, gbc);
        yBField = createLabeledTextField(inputPanel, "yB:", row++, gbc);
        betaField = createLabeledTextField(inputPanel, "Winkel β (°) – von B nach C:", row++, gbc);

        addSeparator(gbc, row++, inputPanel);

        isMinecraftWinkel = new JCheckBox("addiere 270 falls α und β Minecraft-Winkel sind");
        isMinecraftWinkel.setSelected(true);
        gbc.gridx =0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        inputPanel.add(isMinecraftWinkel, gbc);

        addSeparator(gbc, row++, inputPanel);

        JButton calculateButton = new JButton("Berechne Punkt C");
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        inputPanel.add(calculateButton, gbc);
        inputPanel.add(calculateButton, gbc);

        JPanel result = new JPanel(new BorderLayout());
        resultArea = new JTextArea(7, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(resultArea);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        calculateButton.addActionListener(e -> berechnePunktC());

        frame.setContentPane(mainPanel);
        frame.setVisible(true);
    }

    private static int addSeparator(GridBagConstraints gbc, int row, JPanel inputPanel) {
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setPreferredSize(new Dimension(200, 10)); // z. B. 200 Pixel breit, 1 Pixel hoch
        separator.setMinimumSize(new Dimension(200, 1));

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(separator, gbc);
        return row;
    }

    private JTextField createLabeledTextField(JPanel panel, String labelText, int row, GridBagConstraints gbc) {
        JLabel label = new JLabel(labelText);
        JTextField textField = new JTextField(10);

        // Nur Zahlen und "." und "-" erlauben
        textField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                String text = textField.getText();
                if (!Character.isDigit(c) && c != '-' && c != '.') {
                    e.consume();
                }
                if (c == '-' && (text.contains("-") || textField.getCaretPosition() != 0)) {
                    e.consume();
                }
                if (c == '.' && (text.contains(".") || textField.getCaretPosition() == 0)) {
                    e.consume();
                }
            }
        });

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(label, gbc);

        gbc.gridx = 1;
        panel.add(textField, gbc);

        return textField;
    }

    private void berechnePunktC() {
        try {
            double xA = Double.parseDouble(xAField.getText());
            double yA = Double.parseDouble(yAField.getText());
            double xB = Double.parseDouble(xBField.getText());
            double yB = Double.parseDouble(yBField.getText());
            double alphaDeg = Double.parseDouble(alphaField.getText());
            double betaDeg = Double.parseDouble(betaField.getText());

            if (isMinecraftWinkel.isSelected()) {
                alphaDeg += 270;
                betaDeg += 270; // FIX: hier war ein Fehler im JavaFX-Code: beta wurde multipliziert statt addiert
            }

            double alpha = Math.toRadians(alphaDeg);
            double beta = Math.toRadians(betaDeg);

            double dxA = Math.cos(alpha);
            double dyA = Math.sin(alpha);
            double dxB = Math.cos(beta);
            double dyB = Math.sin(beta);

            double a11 = dxA;
            double a12 = -dxB;
            double a21 = dyA;
            double a22 = -dyB;

            double b1 = xB - xA;
            double b2 = yB - yA;

            double det = a11 * a22 - a12 * a21;

            if (Math.abs(det) < 1e-10) {
                resultArea.setText("Die Geraden sind nahezu parallel – kein eindeutiger Schnittpunkt.");
                return;
            }

            double t = (b1 * a22 - b2 * a12) / det;

            double xC = xA + t * dxA;
            double yC = yA + t * dyA;

            resultArea.setText(String.format("Gesuchter Punkt C:\n x = %.4f\n y = %.4f", xC, yC));

        } catch (NumberFormatException ex) {
            resultArea.setText("Bitte gültige Zahlen eingeben.");
        }
    }
}
