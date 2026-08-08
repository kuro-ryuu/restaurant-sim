package view;

import model.*;
import javafx.scene.image.Image;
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

        for (Customer c : model.getCustomers()) {
            if (c.isVisible()) {
                // Scale up the model's internal coordinates to fit your canvas
                double drawX = c.getX() * 15.0;
                double drawY = c.getY() * 15.0;
                
                // Draw the customer image (sized 40x40)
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
