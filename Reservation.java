import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A booking made by a guest for one room between two dates.
 */
public class Reservation {

    public enum Status { CONFIRMED, CANCELLED }

    private final String reservationId;
    private final String guestName;
    private final String phone;
    private final int roomNumber;
    private final RoomCategory category;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double totalAmount;
    private final String paymentMethod;
    private final String transactionId;
    private Status status;

    public Reservation(String reservationId, String guestName, String phone, int roomNumber,
                       RoomCategory category, LocalDate checkIn, LocalDate checkOut,
                       double totalAmount, String paymentMethod, String transactionId,
                       Status status) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.phone = phone;
        this.roomNumber = roomNumber;
        this.category = category;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
        this.status = status;
    }

    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getPhone() { return phone; }
    public int getRoomNumber() { return roomNumber; }
    public RoomCategory getCategory() { return category; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getTransactionId() { return transactionId; }
    public Status getStatus() { return status; }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean isActive() {
        return status == Status.CONFIRMED;
    }

    public void cancel() {
        status = Status.CANCELLED;
    }

    /** True if this active booking overlaps the requested stay. */
    public boolean overlaps(LocalDate from, LocalDate to) {
        return isActive() && from.isBefore(checkOut) && to.isAfter(checkIn);
    }

    /** Format used when saving to reservations.txt */
    public String toFileLine() {
        return String.join("|",
                reservationId, guestName, phone, String.valueOf(roomNumber), category.name(),
                checkIn.toString(), checkOut.toString(), String.valueOf(totalAmount),
                paymentMethod, transactionId, status.name());
    }

    public static Reservation fromFileLine(String line) {
        String[] p = line.split("\\|");
        return new Reservation(p[0], p[1], p[2], Integer.parseInt(p[3]),
                RoomCategory.valueOf(p[4]), LocalDate.parse(p[5]), LocalDate.parse(p[6]),
                Double.parseDouble(p[7]), p[8], p[9], Status.valueOf(p[10]));
    }
}
