package after.service;

import java.util.Scanner;
import after.enums.RoomType;
import after.model.Customer;
import after.model.DoubleRoom;
import after.model.Room;
import after.model.SingleRoom;

// [BLOATER] Large Class: customer-input logic extracted from Hotel.CustDetails()
public class CustomerInputService {
    private final Scanner sc;

    public CustomerInputService(Scanner sc) {
        this.sc = sc;
    }

    // [BLOATER] Data Clumps: reads the three always-together fields into one Customer object
    public Customer readCustomerDetails() {
        System.out.print("\nEnter customer name: ");
        String name = sc.next();
        System.out.print("Enter contact number: ");
        String contact = sc.next();
        System.out.print("Enter gender: ");
        String gender = sc.next();
        return new Customer(name, contact, gender);
    }

    // [BLOATER] Long Parameter List: creates the correct Room subtype using typed Customer objects
    public Room createRoomWithGuests(RoomType type) {
        Customer primary = readCustomerDetails();
        if (type.isDouble()) {
            System.out.println("Enter second guest details:");
            Customer secondary = readCustomerDetails();
            return new DoubleRoom(type, primary, secondary);
        }
        return new SingleRoom(type, primary);
    }
}
