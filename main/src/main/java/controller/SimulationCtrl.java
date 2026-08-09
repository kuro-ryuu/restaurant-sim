package controller;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import model.Customer;
import model.CustomerState;
import model.ResultWriter;
import view.RestaurantView;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.File;
import java.io.IOException;

public class SimulationCtrl {
    @FXML
    private Button startButton;
    @FXML
    private Button terminateButton;
    @FXML
    private Button pauseButton;
    @FXML
    private Slider simSpeed;
    @FXML
    private TextField simLengthField;
    @FXML
    private TextField queuesField;
    @FXML
    private TextField orderSpeedField;
    @FXML
    private TextField maxArrivalField;
    @FXML
    private Label runningTimeLabel;
    @FXML
    private Label customersServedLabel;
    @FXML
    private Label avgTimeLabel;
    @FXML
    private AnchorPane centerPane;
    @FXML
    private Canvas canvas;

    private RestaurantCtrl simulation;
    private AnimationTimer timer;
    private RestaurantView view;
    private boolean running = false;

    private int simDuration = 50;
    private int orderSpeed = 1;
    private long lastUpdate = 0;

    private GraphicsContext gc;

    @FXML
    public void initialize() {
        simulation = new RestaurantCtrl();
        view = new RestaurantView();
        simulation.initialize(2);
        simulation.setArrivalRange(3, 7);
        updateStats();
        if (canvas == null && centerPane != null) {
            canvas = new Canvas(650, 410);
            canvas.setLayoutX(0);
            canvas.setLayoutY(0);
            centerPane.getChildren().add(canvas);
        }

        gc = canvas.getGraphicsContext2D();
        view.drawCanvas(simulation.getModel(), gc, canvas.getWidth(), canvas.getHeight());
    }

    @FXML
    public void handleStart() {
        if (running) {
            return;
        }
        int queueCount = 2;
        long orderSpeed = 5;
        try {
            queueCount = Integer.parseInt(queuesField.getText());
            if (queueCount > 4) {
                queueCount = 4;
            }
            if (queueCount < 1) {
                queueCount = 1;
            }
            simDuration = Integer.parseInt(simLengthField.getText());
            orderSpeed = Integer.parseInt(orderSpeedField.getText());
            long maxArrival = Long.parseLong(maxArrivalField.getText());

            simulation.initialize(queueCount);
            simulation.setArrivalRange(3, maxArrival);
            simulation.setCashierServiceTime(orderSpeed);
        } catch (NumberFormatException e) {
            simulation.initialize(2);
            simulation.setArrivalRange(2, 7);
            simulation.setCashierServiceTime(5);
        }
        running = true;
        lastUpdate = System.nanoTime();
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                simulationSpeed();
                view.drawCanvas(simulation.getModel(), gc, canvas.getWidth(), canvas.getHeight());
                double delayMs = 1000 / simSpeed.getValue();
                long requiredNanos = (long) delayMs * 1000000;
                if (now - lastUpdate >= requiredNanos) {
                    if (simulation.getCurrentTime() < simDuration) {
                        long remaining = simDuration - simulation.getCurrentTime();
                        long step = Math.min((long) simSpeed.getValue(), remaining);
                        simulation.advanceTime(step);
                        simulationSpeed();
                        refreshDisplay();
                    } else {
                        stopSimulation();
                        saveData();
                    }
                    lastUpdate = now;
                }
            }
        };
        timer.start();
    }

    @FXML
    public void handlePause() {
        if (running) {
            if (timer != null) {
                timer.stop();
            }
            running = false;
            pauseButton.setText("Continue");
        } else {
            if (simulation.getCurrentTime() < simDuration) {
                if (timer != null) {
                    running = true;
                    pauseButton.setText("Pause");
                    lastUpdate = System.nanoTime();
                    timer.start();
                } else {
                    Alert alert = new Alert(AlertType.ERROR);
                    alert.setTitle("Error Message");
                    alert.setHeaderText("Cannot resume the simulation");
                    alert.setContentText("The simulation was already terminated!");
                    alert.showAndWait();
                }
            }
        }
    }

    @FXML
    public void handleTerminate() {
        stopSimulation();
        saveData();
    }

    private void stopSimulation() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        running = false;
        pauseButton.setText("Pause");
    }

    private void saveData() {
        ResultWriter.saveResults("results.csv", simulation.getModel().getCustomers(), simDuration,
                simulation.getTotalServed(), simulation.getAvgResponseTime());
    }

    private void refreshDisplay() {
        runningTimeLabel.setText(String.valueOf(simulation.getCurrentTime()));
        customersServedLabel.setText(String.valueOf(simulation.getTotalServed()));
        avgTimeLabel.setText(String.format("%.1f", simulation.getAvgResponseTime()));
    }

    private void updateStats() {
        refreshDisplay();
    }

    public void simulationSpeed() {
        int speed = (int) simSpeed.getValue();
        for (Customer c : simulation.getModel().getCustomers()) {
            c.updatePosition(speed);
            if (!c.isMoving() && c.getState() == CustomerState.PICKING_UP_FOOD) {
                c.setState(CustomerState.SERVED);
                c.setTarget(47, 348);
            }
        }
    }

    @FXML
    public void flushLog() {
        ResultWriter.clearResults("results.csv");
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Log Cleared");
        alert.setHeaderText(null);
        alert.setContentText("The results.csv file has been cleared!");
        alert.showAndWait();
    }

    @FXML
    public void logDisplay() {
        TextArea textArea = new TextArea();
        Stage logStage = new Stage();
        textArea.setEditable(false);
        textArea.setPrefSize(600, 400);
        File file = new File("results.csv");
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    textArea.appendText(line + "\n");
                }
            } 
            catch (IOException e) {
                textArea.setText("Error reading the results file:\n" + e.getMessage());
            }
        }
        else {
            textArea.setText("No results file found yet. Run a simulation first!");
        }
        VBox vbox = new VBox(textArea);
        Scene scene = new Scene(vbox);
        logStage.setScene(scene);
        logStage.show();
    }
}
