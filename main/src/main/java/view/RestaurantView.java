package view;

import model.*;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;


public class RestaurantView {
    private Image cashier;
    private Image customer;

    public RestaurantView() {
        cashier = new Image("dog.jpg");
        customer = new Image("customer.jpg");
    }

    public void drawCanvas(RestaurantModel model, GraphicsContext gc, double canvasWidth, double canvasHeight) {
        gc.clearRect(0, 0, canvasWidth, canvasHeight);
        int idx = 0;
        for (Cashier cashier : model.getOrderingCounters()) {
            double textX = 70 + (idx * 120); 
            double textY = 10;
            
            gc.setFill(Color.rgb(255, 255, 255, 0.8));
            gc.fillRect(textX - 5, textY - 15, 80, 35);
            gc.setFill(Color.BLACK);
            gc.fillText(cashier.isBusy() ? "Status: Busy" : "Status: Free", textX, textY);
            gc.fillText("Queue: " + cashier.getQueue().size(), textX, textY + 15);
            idx++;
        }
        int stationIdx = 0;
        for (FoodStation station : model.getFoodStations()) {
            double textX = 560; 
            double textY = 10 + (stationIdx * 130);
            gc.setFill(Color.rgb(255, 255, 255, 0.8));
            gc.fillRect(textX - 5, textY - 15, 100, 35);
            gc.setFill(Color.BLACK);
            String name = station.getStationType().name().charAt(0) + station.getStationType().name().substring(1).toLowerCase();
            gc.fillText(name + ": " + (station.isBusy() ? "Cooking" : "Free"), textX, textY);
            gc.fillText("Tasks: " + station.getQueue().size(), textX, textY + 15);
            stationIdx++;
        }


        for (Customer c : model.getCustomers()) {
            if (c.isVisible()) {
                double drawX = c.getX();
                double drawY = c.getY();
                gc.drawImage(customer, drawX, drawY, 40, 40);
            }
        }
    }






    public void render(RestaurantModel model, long currentTime) {
        System.out.println("\n--- Restaurant Simulation State ---");
        System.out.printf("\n--- Clock: %d ---", currentTime);
        System.out.println("\nCashiers:");
        for (Cashier cashier : model.getOrderingCounters()) {
            System.out.printf("  Cashier %d: busy=%s, queue=%d, current=%s\n",
                    cashier.getId(), cashier.isBusy(), cashier.getQueue().size(),
                    cashier.getCurrentCustomer() == null ? "none" : cashier.getCurrentCustomer());
        }

        System.out.println("Food stations:");
        for (FoodStation station : model.getFoodStations()) {
            System.out.printf("  Station %s: busy=%s, queue=%d, current=%s\n",
                    station.getStationType(), station.isBusy(), station.getQueue().size(),
                    station.getCurrentTask() == null ? "none" : station.getCurrentTask().getItem().getName());
        }

        System.out.println("Customers and orders:");
        for (Customer customer : model.getCustomers()) {
            Order order = customer.getOrder();
            String orderDesc;
            if (order == null) {
                orderDesc = "none";
            } else {
                String items = "";
                for (MenuItem item : order.getMenuItems()) {
                    items += item.getName() + " ";
                }
                orderDesc = order.getState() + " [" + items + "] " + order.getPreparedCount() + "/"
                        + order.getMenuItems().size();
            }
            System.out.printf("  %s: state=%s, arrival=%d, departure=%d, order=[%s]\n",
                    customer, customer.getState(), customer.getArrivalTime(),
                    customer.getDepartureTime(), orderDesc);
        }
        System.out.println("-----------------------------------\n");
    }
}
