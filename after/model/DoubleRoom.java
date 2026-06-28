package after.model;

import after.enums.RoomType;

// [BLOATER] Long Parameter List: replaces Doubleroom(String x6) with DoubleRoom(RoomType, Customer, Customer)
public class DoubleRoom extends Room {
    private static final long serialVersionUID = 1L;

    private final Customer secondaryGuest;

    public DoubleRoom(RoomType type, Customer primary, Customer secondary) {
        super(type, primary);
        this.secondaryGuest = secondary;
    }

    public Customer getSecondaryGuest() { return secondaryGuest; }
}
