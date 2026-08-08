package controller;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.paint.Color;
import javafx.scene.control.Slider;
import model.*;
import view.RestaurantView;

public class SimulationCtrl {
    @FXML
    private Canvas canvas;
    @FXML
    private Button startButton;
    @FXML
    private Button terminateButton;
    @FXML
    private Button pauseButton;
    @FXML
    private Slider simSpeed;
    @FXML
    private label 

    private GraphicsContext gc;
    private RestaurantCtrl simulation;
    private AnimationTimer timer;
    private RestaurantView view;
    private boolean running = false;

    private int simDuration = 50;
    private int speedMs = 1000;
    private int simulationSpeed = 13;
    private long lastUpdate = 0;

    @FXML
    public void handleStart() {
        if (running) {
            return;
        }
        running = true;
        lastUpdate = System.nanoTime();
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long requiredNanos = speedMs * 1000000;
                if (now - lastUpdate <= requiredNanos) {
                    if (simulation.getCurrentTime() < simDuration) {
                        long remaining = simDuration - simulation.getCurrentTime();
                        long step = Math.min(simulationSpeed, remaining);
                        simulation.advanceTime(step);
                        simulation.updateCustomers();

                    }
                    else {
                        stopSimulation();
                        saveData();
                    }
                    lastUpdate = now;
                }
            }
        };
        timer.start();
    }

    private void saveData() {
        ResultWriter.saveResults("results.csv", simulation.getModel().getCustomers(), simDuration,
                simulation.getTotalServed(), simulation.getAvgResponseTime());
    }

    private void stopSimulation() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        running = false;
    }

    @FXML
    public void handleTerminate() {
        stopSimulation();
        saveData();
    }

    private void updateStats() {
        statsLabel.setText(view.render(simulation.getModel(), simulation.getCurrentTime()));
    }

    public void initialize() {
        gc = canvas.getGraphicsContext2D();
        simulation = new RestaurantCtrl();
        view = new RestaurantView();
        simulation.initialize(2);
        simulation.setArrivalRange(2, 7);
        view.render(simulation.getModel(), simulation.getCurrentTime());
        updateStats();
    }
}
