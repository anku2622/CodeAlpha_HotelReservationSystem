import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles File I/O: rooms and reservations are stored as plain text files in
 * the "data" folder so that bookings survive after the program is closed.
 */
public class FileManager {

    private static final String DATA_DIR = "data";
    private static final String ROOMS_FILE = DATA_DIR + File.separator + "rooms.txt";
    private static final String RESERVATIONS_FILE = DATA_DIR + File.separator + "reservations.txt";

    public FileManager() {
        File dir = new File(DATA_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            System.out.println("Warning: could not create data folder.");
        }
    }

    public List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        for (String line : readLines(ROOMS_FILE)) {
            try {
                rooms.add(Room.fromFileLine(line));
            } catch (RuntimeException e) {
                System.out.println("Skipping invalid room line: " + line);
            }
        }
        return rooms;
    }

    public void saveRooms(List<Room> rooms) {
        List<String> lines = new ArrayList<>();
        lines.add("# roomNumber|category");
        for (Room r : rooms) {
            lines.add(r.toFileLine());
        }
        writeLines(ROOMS_FILE, lines);
    }

    public List<Reservation> loadReservations() {
        List<Reservation> list = new ArrayList<>();
        for (String line : readLines(RESERVATIONS_FILE)) {
            try {
                list.add(Reservation.fromFileLine(line));
            } catch (RuntimeException e) {
                System.out.println("Skipping invalid reservation line: " + line);
            }
        }
        return list;
    }

    public void saveReservations(List<Reservation> reservations) {
        List<String> lines = new ArrayList<>();
        lines.add("# id|guest|phone|room|category|checkIn|checkOut|amount|payment|txnId|status");
        for (Reservation r : reservations) {
            lines.add(r.toFileLine());
        }
        writeLines(RESERVATIONS_FILE, lines);
    }

    private List<String> readLines(String path) {
        List<String> lines = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading " + path + ": " + e.getMessage());
        }
        return lines;
    }

    private void writeLines(String path, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing " + path + ": " + e.getMessage());
        }
    }
}
