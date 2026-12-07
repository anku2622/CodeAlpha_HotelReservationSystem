import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;

/**
 * CodeAlpha - Task 4: Hotel Reservation System
 * Console application to search, book, cancel and view hotel reservations.
 * Data is stored with File I/O in the "data" folder.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Hotel hotel = new Hotel("CodeAlpha Grand Hotel", new FileManager());
    private static final PaymentProcessor payments = new PaymentProcessor();
    private static final String LINE =
            "------------------------------------------------------------------";

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   HOTEL RESERVATION SYSTEM - " + hotel.getName());
        System.out.println("==================================================");
        System.out.println("Loaded " + hotel.getRooms().size() + " rooms and "
                + hotel.getReservations().size() + " reservation(s) from file.");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ", 0, 7);
            switch (choice) {
                case 1: showRoomCategories(); break;
                case 2: searchRooms(); break;
                case 3: bookRoom(); break;
                case 4: cancelReservation(); break;
                case 5: viewBookingDetails(); break;
                case 6: viewAllReservations(); break;
                case 7: findByGuest(); break;
                case 0:
                    running = false;
                    System.out.println("All data saved. Thank you for using the system!");
                    break;
                default:
                    break;
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=================== MAIN MENU ===================");
        System.out.println("1. View room categories and prices");
        System.out.println("2. Search available rooms");
        System.out.println("3. Book a room");
        System.out.println("4. Cancel a reservation");
        System.out.println("5. View booking details");
        System.out.println("6. View all reservations");
        System.out.println("7. Find reservations by guest name");
        System.out.println("0. Exit");
        System.out.println("=================================================");
    }

    // ---------------------------------------------------------------- actions

    private static void showRoomCategories() {
        System.out.println(LINE);
        System.out.printf("%-10s %-12s %-14s %s%n", "Category", "Price/Night", "Free today", "Features");
        System.out.println(LINE);
        for (RoomCategory c : RoomCategory.values()) {
            System.out.printf("%-10s Rs.%-9.0f %-14s %s%n", c.getDisplayName(), c.getPricePerNight(),
                    hotel.countAvailableToday(c) + " rooms", c.getDescription());
        }
        System.out.println(LINE);
    }

    private static void searchRooms() {
        RoomCategory category = chooseCategory(true);
        LocalDate checkIn = readDate("Check-in date (YYYY-MM-DD): ", LocalDate.now());
        LocalDate checkOut = readDate("Check-out date (YYYY-MM-DD): ", checkIn.plusDays(1));
        List<Room> available = hotel.searchAvailableRooms(category, checkIn, checkOut);
        printRooms(available, checkIn, checkOut);
    }

    private static void bookRoom() {
        System.out.println("---- NEW BOOKING ----");
        RoomCategory category = chooseCategory(false);
        LocalDate checkIn = readDate("Check-in date (YYYY-MM-DD): ", LocalDate.now());
        LocalDate checkOut = readDate("Check-out date (YYYY-MM-DD): ", checkIn.plusDays(1));

        List<Room> available = hotel.searchAvailableRooms(category, checkIn, checkOut);
        if (available.isEmpty()) {
            System.out.println("Sorry, no " + category.getDisplayName() + " rooms are free for those dates.");
            return;
        }
        printRooms(available, checkIn, checkOut);

        Room room = null;
        while (room == null) {
            int number = readInt("Enter room number to book: ", 0, Integer.MAX_VALUE);
            Room candidate = hotel.findRoom(number);
            if (candidate != null && available.contains(candidate)) {
                room = candidate;
            } else {
                System.out.println("Please pick a room number from the list above.");
            }
        }

        String guest = readText("Guest full name: ");
        String phone = readPhone("Phone number (10 digits): ");
        double amount = hotel.calculateCost(room, checkIn, checkOut);
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        System.out.println(LINE);
        System.out.println("BOOKING SUMMARY");
        System.out.println("Guest     : " + guest);
        System.out.println("Room      : " + room.getRoomNumber() + " (" + category.getDisplayName() + ")");
        System.out.println("Stay      : " + checkIn + " to " + checkOut + " (" + nights + " night(s))");
        System.out.printf("Rate      : Rs. %.2f x %d night(s)%n", room.getPricePerNight(), nights);
        System.out.printf("TOTAL     : Rs. %.2f%n", amount);
        System.out.println(LINE);

        if (!readYesNo("Proceed to payment? (y/n): ")) {
            System.out.println("Booking cancelled before payment.");
            return;
        }

        PaymentProcessor.PaymentResult result = takePayment(amount);
        if (result == null || !result.isSuccess()) {
            System.out.println("Booking was not completed because payment did not go through.");
            return;
        }
        System.out.println(result.getMessage());

        Reservation res = hotel.createReservation(guest, phone, room, checkIn, checkOut,
                result.getMethod(), result.getTransactionId());
        System.out.println("Booking confirmed! Your reservation ID is " + res.getReservationId());
        printReservation(res);
    }

    private static PaymentProcessor.PaymentResult takePayment(double amount) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.println("Choose payment method:");
            System.out.println("  1. Credit / Debit Card");
            System.out.println("  2. UPI");
            int method = readInt("Option: ", 1, 2);
            PaymentProcessor.PaymentResult result;
            if (method == 1) {
                String card = readText("Card number (16 digits): ");
                String expiry = readText("Expiry (MM/YY): ");
                String cvv = readText("CVV: ");
                result = payments.payByCard(amount, card, expiry, cvv);
            } else {
                String upi = readText("UPI ID (e.g. name@okbank): ");
                result = payments.payByUpi(amount, upi);
            }
            if (result.isSuccess()) {
                return result;
            }
            System.out.println(result.getMessage());
            if (attempt < 3 && !readYesNo("Try again? (y/n): ")) {
                return null;
            }
        }
        return null;
    }

    private static void cancelReservation() {
        String id = readText("Enter reservation ID to cancel (e.g. RES1001): ");
        Reservation res = hotel.findReservation(id);
        if (res == null) {
            System.out.println("No reservation found with ID " + id + ".");
            return;
        }
        if (!res.isActive()) {
            System.out.println("This reservation is already cancelled.");
            return;
        }
        printReservation(res);
        if (!readYesNo("Are you sure you want to cancel this reservation? (y/n): ")) {
            System.out.println("Cancellation aborted.");
            return;
        }
        hotel.cancelReservation(res);
        if (res.getCheckIn().isAfter(LocalDate.now())) {
            String refundId = payments.refund(res.getTransactionId(), res.getTotalAmount());
            System.out.printf("Reservation cancelled. Full refund of Rs. %.2f initiated (Refund ID %s).%n",
                    res.getTotalAmount(), refundId);
        } else {
            System.out.println("Reservation cancelled. Check-in date has passed, so no refund applies.");
        }
    }

    private static void viewBookingDetails() {
        String id = readText("Enter reservation ID (e.g. RES1001): ");
        Reservation res = hotel.findReservation(id);
        if (res == null) {
            System.out.println("No reservation found with ID " + id + ".");
        } else {
            printReservation(res);
        }
    }

    private static void viewAllReservations() {
        List<Reservation> all = hotel.getReservations();
        if (all.isEmpty()) {
            System.out.println("No reservations yet.");
            return;
        }
        System.out.println(LINE);
        System.out.printf("%-8s %-16s %-5s %-9s %-11s %-11s %-10s %s%n",
                "ID", "Guest", "Room", "Type", "Check-in", "Check-out", "Amount", "Status");
        System.out.println(LINE);
        for (Reservation r : all) {
            String guest = r.getGuestName().length() > 16
                    ? r.getGuestName().substring(0, 13) + "..." : r.getGuestName();
            System.out.printf("%-8s %-16s %-5d %-9s %-11s %-11s %-10.0f %s%n",
                    r.getReservationId(), guest, r.getRoomNumber(), r.getCategory().getDisplayName(),
                    r.getCheckIn(), r.getCheckOut(), r.getTotalAmount(), r.getStatus());
        }
        System.out.println(LINE);
    }

    private static void findByGuest() {
        String name = readText("Enter guest name (or part of it): ");
        List<Reservation> found = hotel.findReservationsByGuest(name);
        if (found.isEmpty()) {
            System.out.println("No reservations found for \"" + name + "\".");
            return;
        }
        for (Reservation r : found) {
            printReservation(r);
        }
    }

    // ---------------------------------------------------------------- display helpers

    private static void printRooms(List<Room> list, LocalDate checkIn, LocalDate checkOut) {
        if (list.isEmpty()) {
            System.out.println("No rooms available for " + checkIn + " to " + checkOut + ".");
            return;
        }
        System.out.println("Available rooms for " + checkIn + " to " + checkOut + ":");
        System.out.printf("  %-8s %-10s %-12s %s%n", "Room", "Category", "Price/Night", "Total for stay");
        for (Room r : list) {
            System.out.printf("  %-8d %-10s Rs.%-9.0f Rs.%.0f%n", r.getRoomNumber(),
                    r.getCategory().getDisplayName(), r.getPricePerNight(),
                    hotel.calculateCost(r, checkIn, checkOut));
        }
    }

    private static void printReservation(Reservation r) {
        System.out.println(LINE);
        System.out.println("            BOOKING DETAILS - " + r.getReservationId());
        System.out.println(LINE);
        System.out.println("Guest name     : " + r.getGuestName());
        System.out.println("Phone          : " + r.getPhone());
        System.out.println("Room           : " + r.getRoomNumber() + " (" + r.getCategory().getDisplayName() + ")");
        System.out.println("Check-in       : " + r.getCheckIn());
        System.out.println("Check-out      : " + r.getCheckOut());
        System.out.println("Nights         : " + r.getNights());
        System.out.printf("Amount paid    : Rs. %.2f%n", r.getTotalAmount());
        System.out.println("Payment method : " + r.getPaymentMethod());
        System.out.println("Transaction ID : " + r.getTransactionId());
        System.out.println("Status         : " + r.getStatus());
        System.out.println(LINE);
    }

    // ---------------------------------------------------------------- input helpers

    private static RoomCategory chooseCategory(boolean allowAny) {
        System.out.println("Room categories:");
        RoomCategory[] cats = RoomCategory.values();
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("  %d. %-9s Rs.%.0f/night%n", i + 1, cats[i].getDisplayName(),
                    cats[i].getPricePerNight());
        }
        if (allowAny) {
            System.out.println("  0. Any category");
        }
        int choice = readInt("Select category: ", allowAny ? 0 : 1, cats.length);
        return choice == 0 ? null : cats[choice - 1];
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    /** Reads a date that must be on or after {@code earliest}. */
    private static LocalDate readDate(String prompt, LocalDate earliest) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                LocalDate date = LocalDate.parse(input);
                if (date.isBefore(earliest)) {
                    System.out.println("Date must be on or after " + earliest + ".");
                    continue;
                }
                return date;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use the format YYYY-MM-DD, e.g. " + LocalDate.now().plusDays(1));
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("This field cannot be empty.");
            } else if (input.contains("|")) {
                System.out.println("The character '|' is not allowed.");
            } else {
                return input;
            }
        }
    }

    private static String readPhone(String prompt) {
        while (true) {
            String phone = readText(prompt);
            if (phone.matches("\\d{10}")) {
                return phone;
            }
            System.out.println("Phone number must be exactly 10 digits.");
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) return true;
            if (input.equals("n") || input.equals("no")) return false;
            System.out.println("Please type y or n.");
        }
    }
}
