package controller;

import model.*;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class RestaurantCtrl {
    private final RestaurantModel model;
    private long currentTime;
    private long cashierServiceTime = 5;
    private long minTime;
    private long maxTime;
    private long nextArrivalTime;

    // STATISTICS ( for display at the end :) )
    private int totalServed = 0;
    private long totalResponseTime = 0;

    double cashierX = 50;
    double cashierY = 80;

    public RestaurantCtrl() {
        this.model = new RestaurantModel();;
        this.currentTime = 0;
    }

    public void initialize(int cashierCount) {
        Customer.resetCounter();
        model.initialize(cashierCount);
        currentTime = 0;
        nextArrivalTime = 0;
        scheduleNextArrival();
        totalServed = 0;
        totalResponseTime = 0;
    }

    public void setCashierServiceTime(long time) {
        if (time > 0) {
            this.cashierServiceTime = time;
        }
    }

    public void scheduleNextArrival() {
        long interval = (long) (Math.random() * (maxTime - minTime + 1)) + minTime;
        nextArrivalTime = currentTime + interval;
    }

    public void checkArrivals() {
        if (currentTime >= nextArrivalTime) {
            Customer customer = new Customer(currentTime);
            model.addCustomer(customer);
            placeOrder(customer);
            queueCustomer(customer);
            setCustomerTarget(customer);
            scheduleNextArrival();
        }
    }

    public void setArrivalRange(long min, long max) {
        this.minTime = min;
        this.maxTime = max;
    }

    public Order placeOrder(Customer customer) {
        Order order = new Order(customer);
        List<MenuItem> items = model.getMenu().generateRandomOrder();
        items.forEach(order::addItem);
        customer.setOrder(order);
        model.addOrder(order);
        return order;
    }

    public void queueCustomer(Customer customer) {
        Optional<Cashier> cashier = model.getOrderingCounters().stream()
                .min(Comparator.comparingInt(c -> c.getQueue().size()));
        cashier.ifPresent(target -> target.enqueue(customer));
    }

    public void advanceTime(long ticks) {
        if (ticks <= 0) {
            return;
        }
        for (long i = 0; i < ticks; i++) {
            currentTime++;
            stepSimulation();
        }
    }

    private void stepSimulation() {
        checkArrivals();
        completeCashierServices();
        startCashierService();
        assignOrdersToStations();
        completeStationTasks();
        startStationTasks();
    }

    private void startCashierService() {
        for (Cashier cashier : model.getOrderingCounters()) {
            if (!cashier.isBusy() && !cashier.getQueue().isEmpty()) {
                Customer customer = cashier.dequeue();
                if (customer != null) {
                    cashier.startService(customer, currentTime);
                    setCustomerTarget(customer);
                }
            }
        }
    }

    private void completeCashierServices() {
        for (Cashier cashier : model.getOrderingCounters()) {
            if (cashier.isBusy() && cashier.getCurrentCustomer() != null) {
                if (currentTime - cashier.getBusyStartTime() >= cashierServiceTime) {
                    Customer customer = cashier.getCurrentCustomer();
                    cashier.endService(currentTime);
                    customer.setCashierServiceEndTime(currentTime);
                    if (customer.getOrder() != null) {
                        customer.getOrder().setState(OrderState.PREPARING);
                        customer.setState(CustomerState.WAITING_FOR_FOOD);
                        setCustomerTarget(customer);
                    }
                }
            }
        }
    }

    private void assignOrdersToStations() {
        for (Order order : model.getOrders()) {
            if (order.getState() == OrderState.PREPARING && !order.getItemsSent()) {
                for (MenuItem item : order.getMenuItems()) {
                    FoodStation station = model.findStation(item.getStationType());
                    KitchenTask task = new KitchenTask(order, item);
                    station.enqueue(task);
                }
                order.setItemsSent(true);
            }
        }
    }

    private void completeStationTasks() {
        for (FoodStation station : model.getFoodStations()) {
            if (station.isBusy() && station.getCurrentTask() != null) {
                KitchenTask task = station.getCurrentTask();
                MenuItem item = task.getItem();
                if (item != null && currentTime - station.getBusyStartTime() >= item.getPrepTime()) {
                    KitchenTask finished = station.endTask(currentTime);
                    Order order = finished.getOrder();
                    order.markItemPrepared();
                    if (order.isComplete()) {
                        order.setState(OrderState.READY);
                        Customer c = order.getCustomer();
                        c.setState(CustomerState.PICKING_UP_FOOD);
                        c.setFoodReadyTime(currentTime);
                        c.setDepartureTime(currentTime);
                        setCustomerTarget(c);
                        totalServed++;
                        totalResponseTime += c.getDepartureTime() - c.getArrivalTime();
                    }
                }
            }
        }
    }

    public int getTotalServed() {
        return totalServed;
    }

    public double getAvgResponseTime() {
        if (totalServed > 0) {
            double result = (double) totalResponseTime / totalServed;
            return result;
        }
        return 0;
    }

    public RestaurantModel getModel() {
        return model;
    }

    private void startStationTasks() {
        for (FoodStation station : model.getFoodStations()) {
            if (!station.isBusy() && station.hasQueuedTasks()) {
                KitchenTask task = station.dequeue();
                station.startTask(task, currentTime);
            }
        }
    }

    public long getCurrentTime() {
        return currentTime;
    }

    private void setCustomerTarget(Customer customer) {
        switch (customer.getState()) {
            case ARRIVING, WAITING_IN_CASHIER_QUEUE, BEING_SERVED -> {
                int idx = findCashierIndex(customer);
                customer.setTarget(cashierX + (idx * 120), cashierY);
            }
            case WAITING_FOR_FOOD -> {
                customer.setTarget(300, 348);
            }
            case PICKING_UP_FOOD -> {
                customer.setTarget(550, 200);
            }
            case SERVED -> {
                
            }
        }
    }

    private int findCashierIndex(Customer customer) {
        int index = 0;
        for (Cashier cashier : model.getOrderingCounters()) {
            if (cashier.getCurrentCustomer() == customer) {
                return index;
            }
            index++;
        }
        index = 0;
        for (Cashier cashier : model.getOrderingCounters()) {
            if (cashier.getQueue().contains(customer)) {
                return index;
            }
            index++;
        }
        return 0;
    }
}
