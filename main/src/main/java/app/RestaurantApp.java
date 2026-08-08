package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.ResultWriter;

public class RestaurantApp extends Application {
    private static int simDuration = 50;
    private static int speedMs = 1000;
    private static int simulationSpeed = 13;

    @Override
    public void start(Stage stage) throws Exception {
        ResultWriter.loadLastId("results.csv");
        Parent loader = FXMLLoader.load(getClass().getResource("PRJFX.fxml"));
        Scene scene = new Scene(loader);
        stage.setTitle("Lotteria Restaurant Simulation");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}