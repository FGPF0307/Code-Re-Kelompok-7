package after.enums;

// [OO ABUSER] Switch Statements: replaces switch(itemno) in Food constructor with enum-carried pricing
public enum MenuItem {

    SANDWICH(1, "Sandwich", 50),
    PASTA   (2, "Pasta",    60),
    NOODLES (3, "Noodles",  70),
    COKE    (4, "Coke",     30);

    private final int   number;
    private final String name;
    private final float  unitPrice;

    MenuItem(int number, String name, float unitPrice) {
        this.number    = number;
        this.name      = name;
        this.unitPrice = unitPrice;
    }

    public int    getNumber()    { return number; }
    public String getName()      { return name; }
    public float  getUnitPrice() { return unitPrice; }

    public static MenuItem fromNumber(int number) {
        for (MenuItem item : values()) {
            if (item.number == number) return item;
        }
        throw new IllegalArgumentException("Invalid menu item number: " + number);
    }
}
