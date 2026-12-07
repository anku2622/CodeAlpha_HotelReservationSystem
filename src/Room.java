/**
 * A physical room in the hotel.
 */
public class Room {

    private final int roomNumber;
    private final RoomCategory category;

    public Room(int roomNumber, RoomCategory category) {
        this.roomNumber = roomNumber;
        this.category = category;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return category.getPricePerNight();
    }

    /** Format used when saving to rooms.txt */
    public String toFileLine() {
        return roomNumber + "|" + category.name();
    }

    public static Room fromFileLine(String line) {
        String[] parts = line.split("\\|");
        return new Room(Integer.parseInt(parts[0].trim()), RoomCategory.valueOf(parts[1].trim()));
    }
}
