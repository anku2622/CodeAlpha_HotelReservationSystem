# CodeAlpha_HotelReservationSystem
# CodeAlpha_HotelReservationSystem

CodeAlpha Java Programming Internship, **Task 4: Hotel Reservation System**.

A console-based Java application to search, book and manage hotel rooms.

## Features
- **Room categories:** Standard (Rs. 2000), Deluxe (Rs. 3500), Suite (Rs. 6000) per night
- **Search** available rooms by category and check-in/check-out dates (no double booking)
- **Book** a room with guest details and an automatic cost calculation
- **Payment simulation:** card (16-digit number, MM/YY, CVV) or UPI, with a generated transaction ID
- **Cancel** reservations, with a simulated refund if cancelled before check-in
- **Booking details view**, list of all reservations, search by guest name
- **File I/O:** rooms and bookings are saved in `data/rooms.txt` and `data/reservations.txt` and loaded again on the next run

## OOP design
```
src/
  RoomCategory.java      – enum: category, price, description
  Room.java              – a room (number + category)
  Reservation.java       – booking details and status (CONFIRMED / CANCELLED)
  PaymentProcessor.java  – simulated payment gateway and refunds
  FileManager.java       – reads/writes data files
  Hotel.java             – business logic: availability, booking, cancellation
  Main.java              – console menu (entry point)
```

## How to run (JDK 8 or newer)
```
javac -d out src/*.java
java -cp out Main
```
Dates are entered as `YYYY-MM-DD`. The `data/` folder is created automatically.

## Author
[@anamika-y](https://github.com/anamika-y), CodeAlpha Java Programming Intern

Repository: https://github.com/anamika-y/CodeAlpha_HotelReservationSystem
