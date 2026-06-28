package after.exception;

// [BLOATER] Primitive Obsession: named exception replaces the anonymous NotAvailable + silent catch(Exception)
public class RoomNotAvailableException extends Exception {
    private static final long serialVersionUID = 1L;

    public RoomNotAvailableException(String message) {
        super(message);
    }
}
