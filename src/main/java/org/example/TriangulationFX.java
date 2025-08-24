package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class TriangulationFX extends Application {

    private TextField xAField, yAField, xBField, yBField, alphaField, betaField;
    private CheckBox isMinecraftWinkel;
    private TextArea resultArea;

    public static void main(String[] args) {
        launch(args); // Startet die JavaFX-Anwendung
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Triangulation – Punkt C berechnen");

        // Grid für Eingabefelder
        GridPane inputGrid = new GridPane();
        inputGrid.setPadding(new Insets(15));
        inputGrid.setHgap(10);
        inputGrid.setVgap(10);

        int row = 0;
        xAField = createLabeledTextField(inputGrid, "xA:", row++);
        yAField = createLabeledTextField(inputGrid, "yA:", row++);
        alphaField = createLabeledTextField(inputGrid, "Winkel α (°) – von A nach C:", row++);
        xBField = createLabeledTextField(inputGrid, "xB:", row++);
        yBField = createLabeledTextField(inputGrid, "yB:", row++);
        betaField = createLabeledTextField(inputGrid, "Winkel β (°) – von B nach C:", row++);

        isMinecraftWinkel = new CheckBox("addiere 270 falls α und β Minecraft-Winkel sind");
        isMinecraftWinkel.setSelected(true);
        inputGrid.add(isMinecraftWinkel,1,row++);
        Button calculateButton = new Button("Berechne Punkt C");
        inputGrid.add(calculateButton, 1, row++);

        // Ergebnisanzeige
        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setStyle("-fx-font-family: monospace; -fx-font-size: 14px;");
        resultArea.setPrefRowCount(row++);

        VBox root = new VBox(10, inputGrid, resultArea);
        root.setPadding(new Insets(row++));

        calculateButton.setOnAction(e -> berechnePunktC());

        Scene scene = new Scene(root, 520, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private TextField createLabeledTextField(GridPane grid, String labelText, int rowIndex) {
        Label label = new Label(labelText);
        TextField textField = new TextField();

        // Event-Filter für numerische Eingaben (inkl. negativer Zahlen und Dezimalpunkt)
        textField.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, event -> {
            String character = event.getCharacter();
            String text = textField.getText();

            // Erlaubt: Ziffern, ein Minuszeichen am Anfang, ein Punkt (nur einmal)
            if (!character.matches("[0-9\\-\\.]")) {
                event.consume(); // ungültiges Zeichen blockieren
            }

            // Nur ein "-" und nur am Anfang erlaubt
            if (character.equals("-") && (text.contains("-") || textField.getCaretPosition() != 0)) {
                event.consume();
            }

            // Nur ein "." erlaubt
            if (character.equals(".") && (text.contains(".")|| textField.getCaretPosition()==0)) {
                event.consume();
            }
        });

        grid.add(label, 0, rowIndex);
        grid.add(textField, 1, rowIndex);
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

            if ( isMinecraftWinkel.isSelected() ) {
                alphaDeg += 270;
                betaDeg += 270;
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
