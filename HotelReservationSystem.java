import java.io.*;
import java.util.*;

/* -------- ROOM CLASS -------- */
class Room {
    int roomId;
    String category;
    double price;
    boolean isAvailable;

    Room(int roomId, String category, double price) {
        this.roomId = roomId;
        this.category = category;
        this.price = price;
        this.isAvailable = true;
    }
}

/* -------- RESERVATION CLASS -------- */
class Reservation {
    int reservationId;
    String customerName;
    Room room;
    int days;
    double totalAmount;

    Reservation(int reservationId, String customerName, Room room, int days) {
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.room = room;
        this.days = days;
        this.totalAmount = room.price * days;
    }
}

/* -------- MAIN SYSTEM CLASS -------- */
public class HotelReservationSystem {

    static List<Room> rooms = new ArrayList<>();
    static List<Reservation> reservations = new ArrayList<>();
    static int reservationCounter = 1;

    public static void main(String[] args) {
        initializeRooms();
        loadBookings();

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== HOTEL RESERVATION SYSTEM =====");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View Booking Details");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewAvailableRooms();
                    break;
                case 2:
                    bookRoom(sc);
                    break;
                case 3:
                    cancelReservation(sc);
                    break;
                case 4:
                    viewBookings();
                    break;
                case 5:
                    saveBookings();
                    System.out.println("Thank you for using Hotel Reservation System!");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 5);

        sc.close();
    }

    /* -------- INITIALIZE ROOMS -------- */
    static void initializeRooms() {
        rooms.add(new Room(101, "Standard", 2000));
        rooms.add(new Room(102, "Standard", 2000));
        rooms.add(new Room(201, "Deluxe", 3500));
        rooms.add(new Room(202, "Deluxe", 3500));
        rooms.add(new Room(301, "Suite", 5000));
    }

    /* -------- VIEW AVAILABLE ROOMS -------- */
    static void viewAvailableRooms() {
        System.out.println("\nAvailable Rooms:");
        for (Room r : rooms) {
            if (r.isAvailable) {
                System.out.println("Room ID: " + r.roomId +
                        ", Category: " + r.category +
                        ", Price: ₹" + r.price);
            }
        }
    }

    /* -------- BOOK ROOM + PAYMENT SIMULATION -------- */
    static void bookRoom(Scanner sc) {
        System.out.print("Enter your name: ");
        sc.nextLine();
        String name = sc.nextLine();

        System.out.print("Enter Room ID: ");
        int roomId = sc.nextInt();

        Room selectedRoom = null;
        for (Room r : rooms) {
            if (r.roomId == roomId && r.isAvailable) {
                selectedRoom = r;
                break;
            }
        }

        if (selectedRoom == null) {
            System.out.println("Room not available!");
            return;
        }

        System.out.print("Enter number of days: ");
        int days = sc.nextInt();

        Reservation res = new Reservation(reservationCounter++, name, selectedRoom, days);
        reservations.add(res);
        selectedRoom.isAvailable = false;

        System.out.println("Payment Successful!");
        System.out.println("Total Amount: ₹" + res.totalAmount);
        System.out.println("Reservation ID: " + res.reservationId);
    }

    /* -------- CANCEL RESERVATION -------- */
    static void cancelReservation(Scanner sc) {
        System.out.print("Enter Reservation ID to cancel: ");
        int id = sc.nextInt();

        Iterator<Reservation> it = reservations.iterator();
        while (it.hasNext()) {
            Reservation r = it.next();
            if (r.reservationId == id) {
                r.room.isAvailable = true;
                it.remove();
                System.out.println("Reservation cancelled successfully.");
                return;
            }
        }
        System.out.println("Reservation not found.");
    }

    /* -------- VIEW BOOKING DETAILS -------- */
    static void viewBookings() {
        if (reservations.isEmpty()) {
            System.out.println("No bookings available.");
            return;
        }

        for (Reservation r : reservations) {
            System.out.println("\nReservation ID: " + r.reservationId);
            System.out.println("Customer Name: " + r.customerName);
            System.out.println("Room ID: " + r.room.roomId);
            System.out.println("Category: " + r.room.category);
            System.out.println("Days: " + r.days);
            System.out.println("Amount Paid: ₹" + r.totalAmount);
        }
    }

    /* -------- FILE I/O: SAVE BOOKINGS -------- */
    static void saveBookings() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("bookings.txt"))) {
            for (Reservation r : reservations) {
                pw.println(r.reservationId + "," + r.customerName + "," +
                        r.room.roomId + "," + r.days);
            }
        } catch (IOException e) {
            System.out.println("Error saving bookings.");
        }
    }

    /* -------- FILE I/O: LOAD BOOKINGS -------- */
    static void loadBookings() {
        File file = new File("bookings.txt");
        if (!file.exists()) return;

        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String[] data = sc.nextLine().split(",");
                int resId = Integer.parseInt(data[0]);
                String name = data[1];
                int roomId = Integer.parseInt(data[2]);
                int days = Integer.parseInt(data[3]);

                for (Room r : rooms) {
                    if (r.roomId == roomId) {
                        r.isAvailable = false;
                        Reservation res = new Reservation(resId, name, r, days);
                        reservations.add(res);
                        reservationCounter = Math.max(reservationCounter, resId + 1);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading bookings.");
        }
    }
}
