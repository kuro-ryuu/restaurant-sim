package model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ResultWriter {
    private static int simulationId = 0;

    public static void loadLastId(String filename) {
        simulationId = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Simulation ")) {
                    String numStr = line.replace("Simulation ", "").trim();
                    try {
                        int num = Integer.parseInt(numStr);
                        if (num > simulationId) {
                            simulationId = num;
                        }
                    } catch (NumberFormatException e) {}
                }
            }
        } catch (IOException e) {
            simulationId = 0;
        }
    }

    public static void saveResults(String filename, RestaurantModel model, long simDuration, int totalServed, double avgResponseTime) {
        double throughput = simDuration > 0 ? (double) totalServed / simDuration : 0;
        simulationId++;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write("\nSimulation " + simulationId + "\n");
            writer.write("id, arrival, cashierQueueTime, cashierServiceTime, kitchenWaitTime, departure, totalResponseTime, state\n");
            for (Customer c : model.getCustomers()) {
                if (c.getDepartureTime() > 0) {
                    long cashierQueueTime = c.getCashierServiceStartTime() - c.getArrivalTime();
                    long cashierServiceTime = c.getCashierServiceEndTime() - c.getCashierServiceStartTime();
                    long kitchenWaitTime = c.getFoodReadyTime() - c.getCashierServiceEndTime();
                    long totalResponseTime = c.getDepartureTime() - c.getArrivalTime();
                    writer.write(c.getId() + ", " + c.getArrivalTime() + ", " + cashierQueueTime + ", " + cashierServiceTime + ", " + kitchenWaitTime + ", " + c.getDepartureTime() + ", " + totalResponseTime + ", " + c.getState() + "\n");
                }
                else {
                    long cashierQueueTime = c.getCashierServiceStartTime() > 0 ? c.getCashierServiceStartTime() - c.getArrivalTime() : 0;
                    long cashierServiceTime = c.getCashierServiceEndTime() > 0 ? c.getCashierServiceEndTime() - c.getCashierServiceStartTime() : 0;
                    writer.write(c.getId() + ", " + c.getArrivalTime() + ", " + cashierQueueTime + ", " + cashierServiceTime + ", N/A, N/A, N/A, " + c.getState() + "\n");
                }
            }
            writer.write("\nSummary\n");
            writer.write("Duration, " + simDuration + "\n");
            writer.write("Total Served, " + totalServed + "\n");
            writer.write("Avg Response Time, " + String.format("%.2f", avgResponseTime) + "\n");
            writer.write("Throughput (customer/tick), " + String.format("%.2f", throughput) + "\n");
            writer.write("\nCashier Utilization\n");
            for (Cashier cashier : model.getOrderingCounters()) {
                double util = 0;
                if (simDuration > 0) {
                    util = (double) cashier.getTotalBusyTime() / simDuration * 100;
                }
                writer.write("Cashier " + cashier.getId() + ", " + String.format("%.2f%%", util) + "\n");
            }
            writer.write("\nKitchen Station Utilization\n");
            for (FoodStation station : model.getFoodStations()) {
                double util = 0;
                if (simDuration > 0) {
                    util = (double) station.getTotalBusyTime() / simDuration * 100;
                }
                writer.write(station.getStationType() + " Station, " + String.format("%.2f%%", util) + "\n");
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static void clearResults(String filename) {
        simulationId = 0;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
        } catch (IOException e) {
            e.printStackTrace();
        }
    }    
}