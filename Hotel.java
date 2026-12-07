import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Core business logic: manages rooms, availability and reservations.
 */
public class Hotel {

    private final String name;
    private final List<Room> rooms;
    private final List<Reservation> reservations;
    private final FileManager fileManager;

    public Hotel(String name, FileManager fileManager) {
        this.name = name;
        this.fileManager = fileManager;
        this.rooms = fileManager.loadRooms();
        if (rooms.isEmpty()) {
            createDefaultRooms();
            fileManager.saveRooms(rooms);
        }
        this.reservations = fileManager.loadReservations();
    }

    /** First run: floor 1 = Standard, floor 2 = Deluxe, floor 3 = Suites. */
    private void createDefaultRooms() {
        for (int i = 1; i <= 5; i++) rooms.add(new Room(100 + i, RoomCategory.STANDARD));
        for (int i = 1; i <= 4; i++) rooms.add(new Room(200 + i, RoomCategory.DELUXE));
        for (int i = 1; i <= 3; i++) rooms.add(new Room(300 + i, RoomCategory.SUITE));
    }

    public String getName() {
        return name;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public Room findRoom(int number) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == number) return r;
        }
        return null;
    }

    public boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation res : reservations) {
            if (res.getRoomNumber() == room.getRoomNumber() && res.overlaps(checkIn, checkOut)) {
                return false;
            }
        }
        return true;
    }

    /** Search free rooms for the dates. Pass null category to search all categories. */
    public List<Room> searchAvailableRooms(RoomCategory category, LocalDate checkIn, LocalDate checkOut) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if ((category == null || room.getCategory() == category)
                    && isRoomAvailable(room, checkIn, checkOut)) {
                result.add(room);
            }
        }
        return result;
    }

    /** Number of rooms free today, per category. */
    public int countAvailableToday(RoomCategory category) {
        LocalDate today = LocalDate.now();
        return searchAvailableRooms(category, today, today.plusDays(1)).size();
    }

    public double calculateCost(Room room, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return nights * room.getPricePerNight();
    }

    public Reservation createReservation(String guestName, String phone, Room room,
                                         LocalDate checkIn, LocalDate checkOut,
                                         String paymentMethod, String transactionId) {
        Reservation res = new Reservation(nextReservationId(), guestName, phone,
                room.getRoomNumber(), room.getCategory(), checkIn, checkOut,
                calculateCost(room, checkIn, checkOut), paymentMethod, transactionId,
                Reservation.Status.CONFIRMED);
        reservations.add(res);
        fileManager.saveReservations(reservations);
        return res;
    }

    public Reservation findReservation(String id) {
        for (Reservation r : reservations) {
            if (r.getReservationId().equalsIgnoreCase(id.trim())) return r;
        }
        return null;
    }

    public List<Reservation> findReservationsByGuest(String text) {
        List<Reservation> list = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getGuestName().toLowerCase().contains(text.toLowerCase())) list.add(r);
        }
        return list;
    }

    public void cancelReservation(Reservation res) {
        res.cancel();
        fileManager.saveReservations(reservations);
    }

    private String nextReservationId() {
        int max = 1000;
        for (Reservation r : reservations) {
            try {
                max = Math.max(max, Integer.parseInt(r.getReservationId().substring(3)));
            } catch (NumberFormatException ignored) {
                // ignore malformed IDs
            }
        }
        return "RES" + (max + 1);
    }
}
