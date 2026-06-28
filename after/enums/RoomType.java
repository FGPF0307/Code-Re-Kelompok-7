package after.enums;

// [BLOATER] Primitive Obsession: replaces int rtype (1–4) with a typed enum carrying all room metadata
public enum RoomType {

    LUXURY_DOUBLE(
        "Luxury Double Room", 2, 1, 4000,
        "Number of double beds: 1\nAC: Yes\nFree breakfast: Yes\nCharge per day: 4000",
        true
    ),
    DELUXE_DOUBLE(
        "Deluxe Double Room", 2, 11, 3000,
        "Number of double beds: 1\nAC: No\nFree breakfast: Yes\nCharge per day: 3000",
        true
    ),
    LUXURY_SINGLE(
        "Luxury Single Room", 1, 31, 2200,
        "Number of single beds: 1\nAC: Yes\nFree breakfast: Yes\nCharge per day: 2200",
        false
    ),
    DELUXE_SINGLE(
        "Deluxe Single Room", 1, 41, 1200,
        "Number of single beds: 1\nAC: No\nFree breakfast: Yes\nCharge per day: 1200",
        false
    );

    private final String displayName;
    private final int capacity;
    private final int startRoomNumber;
    private final int pricePerDay;
    private final String description;
    private final boolean isDouble;

    RoomType(String displayName, int capacity, int startRoomNumber,
             int pricePerDay, String description, boolean isDouble) {
        this.displayName     = displayName;
        this.capacity        = capacity;
        this.startRoomNumber = startRoomNumber;
        this.pricePerDay     = pricePerDay;
        this.description     = description;
        this.isDouble        = isDouble;
    }

    public String getDisplayName()    { return displayName; }
    public int    getCapacity()       { return capacity; }
    public int    getStartRoomNumber(){ return startRoomNumber; }
    public int    getPricePerDay()    { return pricePerDay; }
    public String getDescription()    { return description; }
    public boolean isDouble()         { return isDouble; }
}
