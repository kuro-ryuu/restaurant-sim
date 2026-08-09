package model;

public class Customer {
    private static int idCounter = 1;
    private int id;
    private CustomerState state;
    private final long arrivalTime;
    private long departureTime;
    private Order order;
    private long cashierServiceStartTime;
    private double x = 47;
    private double y = 348;
    private boolean moving;
    private double destinationX;
    private double destinationY;
    private double speed = 3;
    private boolean visible = true;
    private long cashierServiceEndTime;
    private long foodReadyTime;    
    

    public Customer(long arrivalTime) {
        this.id = idCounter++;
        this.state = CustomerState.ARRIVING;
        this.arrivalTime = arrivalTime;
    }

    public boolean isMoving() {
        return moving;
    }

    public static void resetCounter() {
        idCounter = 1;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisibility(boolean visibility) {
        this.visible = visibility;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setTarget(double x, double y) {
        destinationX = x;
        destinationY = y;
        this.moving = true;
        this.visible = true;
    }

    public void updatePosition(int multiplier) {
        if (!moving) {
            return;
        }
        double dx = destinationX - getX();
        double dy = destinationY - getY();
        double distance = Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2));
        double currentSpeed = speed * multiplier;
        if (distance <= currentSpeed) {
            this.moving = false;
            this.visible = false;
            setPosition(destinationX, destinationY);
            if (this.state == CustomerState.SERVED) {
                this.visible = false;
            }
        }
        else {
            double ratio = currentSpeed / distance;
            double newX = getX() + dx * ratio;
            double newY = getY() + dy * ratio;
            setPosition(newX, newY);
        }
    }

    public int getId() {
        return id;
    }

    public CustomerState getState() {
        return state;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    public long getDepartureTime() {
        return departureTime;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }

    public void setState(CustomerState state) {
        this.state = state;
    }

    public void setCashierServiceStartTime(long time) {
        this.cashierServiceStartTime = time;
    }

    public long getCashierServiceStartTime() {
        return cashierServiceStartTime;
    }

    public void setDepartureTime(long departureTime) {
        this.departureTime = departureTime;
    }

    public void setCashierServiceEndTime(long time) {
        this.cashierServiceEndTime = time;
    }

    public long getCashierServiceEndTime() {
        return cashierServiceEndTime;
    }

    public void setFoodReadyTime(long time) {
        this.foodReadyTime = time;
    }

    public long getFoodReadyTime() {
        return foodReadyTime;
    }

    @Override
    public String toString() {
        return "Customer " + id;
    }
}
