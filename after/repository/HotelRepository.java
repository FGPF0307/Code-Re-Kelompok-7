package after.repository;

import java.io.Serializable;
import after.enums.RoomType;
import after.model.Room;

// [COUPLER] Feature Envy + Inappropriate Intimacy: owns all room arrays and exposes them only via typed accessors
public class HotelRepository implements Serializable {
    private static final long serialVersionUID = 1L;

    // [COUPLER] Inappropriate Intimacy: arrays are private — no direct field access from outside classes
    private final Room[] luxuryDouble = new Room[10];
    private final Room[] deluxeDouble = new Room[20];
    private final Room[] luxurySingle = new Room[10];
    private final Room[] deluxeSingle = new Room[20];

    private Room[] arrayFor(RoomType type) {
        switch (type) {
            case LUXURY_DOUBLE: return luxuryDouble;
            case DELUXE_DOUBLE: return deluxeDouble;
            case LUXURY_SINGLE: return luxurySingle;
            case DELUXE_SINGLE: return deluxeSingle;
            default: throw new IllegalArgumentException("Unknown RoomType: " + type);
        }
    }

    public Room getRoom(RoomType type, int index) {
        return arrayFor(type)[index];
    }

    public void setRoom(RoomType type, int index, Room room) {
        arrayFor(type)[index] = room;
    }

    // Returns a snapshot copy so callers cannot mutate internal state
    public Room[] getRooms(RoomType type) {
        return arrayFor(type).clone();
    }

    // [BLOATER] Long Method: extracted from the repeated availability-count blocks in Hotel.availability()
    public int countAvailable(RoomType type) {
        int count = 0;
        for (Room r : arrayFor(type)) {
            if (r == null) count++;
        }
        return count;
    }
}
