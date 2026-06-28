package after;

import java.util.Scanner;
import after.enums.RoomType;
import after.repository.HotelRepository;
import after.service.CustomerInputService;
import after.service.DataPersistenceService;
import after.service.HotelService;

// Application entry point — wires all services and drives the interactive menu loop
public class Main {

    public static void main(String[] args) {
        HotelRepository      repository    = DataPersistenceService.loadOrCreate();
        Scanner              sc            = new Scanner(System.in);
        CustomerInputService inputService  = new CustomerInputService(sc);
        HotelService         hotelService  = new HotelService(repository, sc);

        int  ch, ch2;
        char wish;

        outer:
        do {
            System.out.println(
                "\nEnter your choice:\n" +
                "1.Display room details\n" +
                "2.Display room availability\n" +
                "3.Book\n" +
                "4.Order food\n" +
                "5.Checkout\n" +
                "6.Exit\n");
            ch = sc.nextInt();

            switch (ch) {
                case 1:
                    System.out.println(buildRoomTypeMenu());
                    ch2 = sc.nextInt();
                    hotelService.showFeatures(RoomType.values()[ch2 - 1]);
                    break;
                case 2:
                    System.out.println(buildRoomTypeMenu());
                    ch2 = sc.nextInt();
                    hotelService.showAvailability(RoomType.values()[ch2 - 1]);
                    break;
                case 3:
                    System.out.println(buildRoomTypeMenu());
                    ch2 = sc.nextInt();
                    hotelService.bookRoom(RoomType.values()[ch2 - 1], inputService);
                    break;
                case 4:
                    System.out.print("Room Number - ");
                    ch2 = sc.nextInt();
                    hotelService.orderFood(ch2);
                    break;
                case 5:
                    System.out.print("Room Number - ");
                    ch2 = sc.nextInt();
                    hotelService.checkout(ch2);
                    break;
                case 6:
                    break outer;
                default:
                    System.out.println("Invalid option");
            }

            System.out.println("\nContinue: (y/n)");
            wish = sc.next().charAt(0);
        } while (wish == 'y' || wish == 'Y');

        new Thread(new DataPersistenceService(repository)).start();
    }

    private static String buildRoomTypeMenu() {
        StringBuilder sb    = new StringBuilder("\nChoose room type:\n");
        RoomType[]    types = RoomType.values();
        for (int i = 0; i < types.length; i++) {
            sb.append(i + 1).append(".").append(types[i].getDisplayName()).append("\n");
        }
        return sb.toString();
    }
}
