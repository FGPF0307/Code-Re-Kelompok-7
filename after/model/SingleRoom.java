package after.model;

import after.enums.RoomType;

// [BLOATER] Long Parameter List: single-guest room — constructor takes typed RoomType + Customer
public class SingleRoom extends Room {
    private static final long serialVersionUID = 1L;

    public SingleRoom(RoomType type, Customer guest) {
        super(type, guest);
    }
}
