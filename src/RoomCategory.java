/**
 * Room categories offered by the hotel, each with its own nightly price.
 */
public enum RoomCategory {

    STANDARD("Standard", 2000, "1 queen bed, city view, free Wi-Fi"),
    DELUXE("Deluxe", 3500, "1 king bed, balcony, breakfast included"),
    SUITE("Suite", 6000, "Living room + bedroom, sea view, breakfast and lounge access");

    private final String displayName;
    private final double pricePerNight;
    private final String description;

    RoomCategory(String displayName, double pricePerNight, String description) {
        this.displayName = displayName;
        this.pricePerNight = pricePerNight;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public String getDescription() {
        return description;
    }
}
