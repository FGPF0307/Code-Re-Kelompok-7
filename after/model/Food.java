package after.model;

import java.io.Serializable;
import after.enums.MenuItem;

// [DISPENSABLE] Data Class: adds meaningful getters and moves price calculation here from a switch block
public class Food implements Serializable {
    private static final long serialVersionUID = 1L;

    private final MenuItem menuItem;
    private final int      quantity;
    private final float    price;

    public Food(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.price    = menuItem.getUnitPrice() * quantity;
    }

    public String  getItemName() { return menuItem.getName(); }
    public float   getPrice()    { return price; }
    public int     getQuantity() { return quantity; }
    public MenuItem getMenuItem(){ return menuItem; }
}
