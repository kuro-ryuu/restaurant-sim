package controller;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import model.Customer;
import model.ResultWriter;
import view.RestaurantView;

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
    private TextField queues;
    @FXML
    private TextField simLength;
    @FXML
    private TextField cashierSpeed;
    @FXML 
    private TextField maximumCusArrivalInterval;
    @FXML
    private AnchorPane centerPane;
    @FXML
    private Canvas canvas;

    private RestaurantCtrl simulation;
    private AnimationTimer timer;
    private RestaurantView view;
    private boolean running = false;

    private int simDuration = 50;
    private int speedMs = 1000;
    private int simulationSpeed = 1;
    private long lastUpdate = 0;

    private GraphicsContext gc;

    @FXML
    public void initialize() {
        simulation = new RestaurantCtrl();
        view = new RestaurantView();
        simulation.initialize(2);
        simulation.setArrivalRange(3, 7);
        updateStats();
    }

    @FXML
    public void handleStart() {
        if (running) {
            return;
        }

        try {
            int queueCount = Integer.parseInt(queues.getText());
            if (queueCount > 4) {
                queueCount = 4;
            }
            if (queueCount < 1) {
                queueCount = 1;
            }
            simDuration = Integer.parseInt(simLength.getText());
            simulationSpeed = Integer.parseInt(cashierSpeed.getText());
            long maxArrival = Long.parseLong(maximumCusArrivalInterval.getText());

            simulation.initialize(queueCount);
            simulation.setArrivalRange(3, maxArrival);
        }
        catch (NumberFormatException e) {
            simulation.initialize(2);
            simulation.setArrivalRange(2, 7);
        }
        running = true;
        lastUpdate = System.nanoTime();
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                simulationSpeed();
                view.drawCanvas(simulation.getModel(), gc, canvas.getWidth(), canvas.getHeight());
                long requiredNanos = speedMs * 1000000;
                if (now - lastUpdate >= requiredNanos) {
                    if (simulation.getCurrentTime() < simDuration) {
                        long remaining = simDuration - simulation.getCurrentTime();
                        long step = Math.min(simulationSpeed * (long) simSpeed.getValue(), remaining);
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
        stopSimulation();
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
        double speed = simSpeed.getValue();
        for (Customer c : simulation.getModel().getCustomers()) {
            c.updatePosition(speed);
        }
    }
}
