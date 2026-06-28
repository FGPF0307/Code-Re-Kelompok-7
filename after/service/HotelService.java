package after.service;

import java.util.Scanner;
import after.enums.MenuItem;
import after.enums.RoomType;
import after.exception.RoomNotAvailableException;
import after.model.Food;
import after.model.Room;
import after.repository.HotelRepository;

// [BLOATER] Large Class: business logic extracted from the God-class Hotel into a focused service
public class HotelService {
    private final HotelRepository repository;
    private final Scanner         sc;

    public HotelService(HotelRepository repository, Scanner sc) {
        this.repository = repository;
        this.sc         = sc;
    }

    // [OO ABUSER] Switch Statements: type carries its own description — no switch needed
    public void showFeatures(RoomType type) {
        System.out.println(type.getDescription());
    }

    // [OO ABUSER] Switch Statements: repository.countAvailable() removes the availability switch
    public void showAvailability(RoomType type) {
        System.out.println("Number of rooms available: " + repository.countAvailable(type));
    }

    // [BLOATER] Long Method: splits the 80-line bookroom() into printAvailableRoomNumbers +
    //                         validateRoomIndex + createRoomWithGuests
    public void bookRoom(RoomType type, CustomerInputService inputService) {
        printAvailableRoomNumbers(type);
        System.out.print("\nEnter room number: ");
        try {
            int rawNumber = sc.nextInt();
            int index     = validateRoomIndex(type, rawNumber);
            Room room     = inputService.createRoomWithGuests(type);
            repository.setRoom(type, index, room);
            System.out.println("Room Booked");
        } catch (RoomNotAvailableException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid Option");
        }
    }

    // [BLOATER] Long Method: extracted helper — iterates available slots and prints their room numbers
    private void printAvailableRoomNumbers(RoomType type) {
        System.out.println("\nChoose room number from: ");
        Room[] rooms = repository.getRooms(type);
        for (int j = 0; j < rooms.length; j++) {
            if (rooms[j] == null) {
                System.out.print((j + type.getStartRoomNumber()) + ",");
            }
        }
    }

    // [BLOATER] Long Method: extracted helper — converts display room number to 0-based index, validates
    private int validateRoomIndex(RoomType type, int roomNumber) throws RoomNotAvailableException {
        int index  = roomNumber - type.getStartRoomNumber();
        Room[] rooms = repository.getRooms(type);
        if (index < 0 || index >= rooms.length) {
            throw new RoomNotAvailableException(
                    "Room " + roomNumber + " does not exist for " + type.getDisplayName());
        }
        if (rooms[index] != null) {
            throw new RoomNotAvailableException("Room " + roomNumber + " is already occupied.");
        }
        return index;
    }

    // [COUPLER] Feature Envy: uses repository.getRoom() — no direct array field access
    public void orderFood(int roomNumber) {
        RoomType type = resolveRoomType(roomNumber);
        if (type == null) {
            System.out.println("Room doesn't exist");
            return;
        }
        int  index = roomNumber - type.getStartRoomNumber();
        Room room  = repository.getRoom(type, index);
        if (room == null) {
            System.out.println("Room not booked");
            return;
        }
        System.out.println("\n==========\n   Menu:  \n==========\n");
        for (MenuItem item : MenuItem.values()) {
            System.out.printf("%d.%-10s Rs.%.0f%n",
                    item.getNumber(), item.getName(), item.getUnitPrice());
        }
        char wish;
        do {
            try {
                int itemNo = sc.nextInt();
                System.out.print("Quantity- ");
                int qty = sc.nextInt();
                room.addFoodOrder(new Food(MenuItem.fromNumber(itemNo), qty));
            } catch (Exception e) {
                System.out.println("Invalid food selection");
            }
            System.out.println("Do you want to order anything else? (y/n)");
            wish = sc.next().charAt(0);
        } while (wish == 'y' || wish == 'Y');
    }

    // [DISPENSABLE] Duplicate Code: single checkout path replaces 4 near-identical switch cases
    public void checkout(int roomNumber) {
        RoomType type = resolveRoomType(roomNumber);
        if (type == null) {
            System.out.println("Room doesn't exist");
            return;
        }
        int  index = roomNumber - type.getStartRoomNumber();
        Room room  = repository.getRoom(type, index);
        if (room == null) {
            System.out.println("Empty Already");
            return;
        }
        System.out.println("Room used by " + room.getPrimaryGuest().getName());
        System.out.println("Do you want to checkout? (y/n)");
        char w = sc.next().charAt(0);
        if (w == 'y' || w == 'Y') {
            room.printBill();
            repository.setRoom(type, index, null);
            System.out.println("Deallocated successfully");
        }
    }

    // Resolves a display room number to its RoomType — centralises the magic-number ranges from Main
    public RoomType resolveRoomType(int roomNumber) {
        for (RoomType type : RoomType.values()) {
            int start = type.getStartRoomNumber();
            int size  = repository.getRooms(type).length;
            if (roomNumber >= start && roomNumber < start + size) {
                return type;
            }
        }
        return null;
    }
}
