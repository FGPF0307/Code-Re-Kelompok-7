package after.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import after.enums.RoomType;

// [BLOATER] Large Class / [DISPENSABLE] Duplicate Code: abstract base centralises food list and bill printing
public abstract class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    protected final RoomType  type;
    protected final Customer  primaryGuest;
    private final List<Food>  foodOrders = new ArrayList<>();

    protected Room(RoomType type, Customer primaryGuest) {
        this.type         = type;
        this.primaryGuest = primaryGuest;
    }

    public RoomType      getType()         { return type; }
    public Customer      getPrimaryGuest() { return primaryGuest; }
    public List<Food>    getFoodOrders()   { return foodOrders; }

    public void addFoodOrder(Food food) {
        foodOrders.add(food);
    }

    // [DISPENSABLE] Duplicate Code: replaces 4 identical charge-accumulation blocks from Hotel.bill()
    public double calculateTotalBill() {
        double total = type.getPricePerDay();
        for (Food f : foodOrders) {
            total += f.getPrice();
        }
        return total;
    }

    // [DISPENSABLE] Duplicate Code: single print method works for all room types — no switch needed
    public void printBill() {
        System.out.println("\n*******");
        System.out.println(" Bill:-");
        System.out.println("*******");
        System.out.println("\nRoom Charge - " + type.getPricePerDay());
        System.out.println("\n===============");
        System.out.println("Food Charges:- ");
        System.out.println("===============");
        System.out.printf("%-10s%-10s%-10s%n", "Item", "Quantity", "Price");
        System.out.println("-------------------------");
        for (Food f : foodOrders) {
            System.out.printf("%-10s%-10d%-10.2f%n",
                    f.getItemName(), f.getQuantity(), f.getPrice());
        }
        System.out.println("\nTotal Amount- " + calculateTotalBill());
    }
}
