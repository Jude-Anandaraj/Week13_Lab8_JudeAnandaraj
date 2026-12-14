package lotto.application;

import lotto.dao.LottoDAO;
import lotto.service.LottoService;
import java.sql.SQLException;
import lotto.model.RunHistory;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {
    private static final int MAX_RUNS = 5;
    private RunHistory history = new RunHistory();
    private LottoService lottoService = new LottoService();
    private LottoDAO lottoDAO = new LottoDAO();

    private TextField minField, maxField, quantityField;
    private TextArea latestResult, runHistory;
    private Label status;
    private Button generateButton;

    @Override
    public void start(Stage stage) {
        Label title = new Label("Lotto Number Generator");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #18334b;");
        Label subtitle = new Label("Choose a range from 0 to 100. Up to five successful draws per session.");
        subtitle.setWrapText(true);

        minField = new TextField("1");
        maxField = new TextField("42");
        quantityField = new TextField("6");
        GridPane inputs = new GridPane();
        inputs.setHgap(12);
        inputs.setVgap(10);
        inputs.addRow(0, new Label("Minimum Number"), minField);
        inputs.addRow(1, new Label("Maximum Number"), maxField);
        inputs.addRow(2, new Label("Quantity of Balls"), quantityField);
        GridPane.setHgrow(minField, Priority.ALWAYS);
        GridPane.setHgrow(maxField, Priority.ALWAYS);
        GridPane.setHgrow(quantityField, Priority.ALWAYS);

        generateButton = new Button("Generate Lotto Numbers");
        generateButton.setMaxWidth(Double.MAX_VALUE);
        generateButton.setStyle("-fx-background-color: #24577a; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 10px;");
        generateButton.setOnAction(event -> generateDraw());

        latestResult = new TextArea();
        latestResult.setEditable(false);
        latestResult.setWrapText(true);
        latestResult.setPrefRowCount(3);
        latestResult.setPromptText("Your latest draw will appear here.");

        runHistory = new TextArea();
        runHistory.setEditable(false);
        runHistory.setWrapText(true);
        runHistory.setPrefRowCount(6);
        runHistory.setPromptText("Completed draws will appear here.");

        status = new Label("Ready. Completed runs: 0/5.");
        status.setWrapText(true);
        status.setMaxWidth(Double.MAX_VALUE);
        status.setMinHeight(60); // room for two lines of text
        status.setStyle("-fx-background-color: #e8eef3; -fx-padding: 10px;");

        VBox root = new VBox(10, title, subtitle, inputs, generateButton,
                new Label("Latest Result"), latestResult,
                new Label("Run History"), runHistory,
                new Label("Status Message"), status);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(22));
        root.setStyle("-fx-background-color: #f7f9fb; -fx-font-size: 14px;");
        VBox.setVgrow(runHistory, Priority.ALWAYS);

        stage.setTitle("JavaFX Lotto Number Generator");
        stage.setScene(new Scene(root, 620, 590));
        stage.setMinWidth(480);
        stage.setMinHeight(560);
        stage.show();
    }

    // Runs when the Generate button is clicked
    private void generateDraw() {
        // only 5 runs are allowed
        if (history.getCompletedRuns() >= MAX_RUNS) {
            status.setText("Five-run limit reached. Restart the application for a new session.");
            return;
        }

        // read the numbers from the text fields
        int min, max, quantity;
        try {
            min = Integer.parseInt(minField.getText().trim());
            max = Integer.parseInt(maxField.getText().trim());
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            status.setText("Please enter whole numbers in all three fields.");
            return;
        }

        // check the range and the quantity
        String error = LottoService.validate(min, max, quantity);
        if (error != null) {
            status.setText(error);
            return;
        }

        generateButton.setDisable(true);
        status.setText("Generating numbers and saving the draw...");

        // background thread to make the numbers and save them in the database
        Runnable task = () -> {
            try {
                String result = lottoService.generateNumbers(min, max, quantity);
                lottoDAO.saveDraw(min, max, quantity, result);

                // update the screen on the JavaFX thread
                Platform.runLater(() -> completeDraw(result));
            } catch (SQLException e) {
                // database problem, e.g. MySQL is not running or the password is wrong
                System.out.println("Database error: " + e.getMessage());
                Platform.runLater(() -> showFailure("Database error: the draw could not be saved. "
                        + "Check that MySQL is running and lotto_db exists."));
            } catch (Exception e) {
                Platform.runLater(() -> showFailure("Draw failed: " + e.getMessage()));
            }
        };
        Thread worker = new Thread(task);
        worker.start();
    }

    // Runs after the draw was saved in the database
    private void completeDraw(String result) {
        history.addResult(result);
        latestResult.setText(result);
        runHistory.setText(history.getFormattedHistory());
        generateButton.setDisable(false);

        int runs = history.getCompletedRuns();
        if (runs == MAX_RUNS) {
            status.setText("Draw saved successfully. Completed runs: 5/5. Five-run limit reached.");
        } else {
            status.setText("Draw saved successfully. Completed runs: " + runs + "/5.");
        }
    }

    // Runs when the draw could not be saved
    private void showFailure(String message) {
        generateButton.setDisable(false);
        status.setText(message + " Run not counted.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
