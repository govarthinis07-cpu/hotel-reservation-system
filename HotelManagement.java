package service;

import model.Customer;
import model.Reservation;
import model.Reservation.ReservationStatus;
import model.Room;
import model.Room.RoomCategory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * HotelManagement.java
 * Core service class containing all hotel operations and business logic.
 * Demonstrates: Encapsulation, Polymorphism (method overloading), ArrayList usage,
 *               Exception handling, OOP service layer pattern.
 *
 * @author Hotel Reservation System
 * @version 1.0
 */
public class HotelManagement {

    // ==================== PRIVATE FIELDS ====================

    private final ArrayList<Room>        rooms;
    private final ArrayList<Customer>    customers;
    private final ArrayList<Reservation> reservations;

    private final AtomicInteger customerCounter    = new AtomicInteger(1000);
    private final AtomicInteger reservationCounter = new AtomicInteger(1);

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // ==================== CONSTRUCTOR ====================

    /**
     * Initializes the hotel management system and seeds default rooms.
     */
    public HotelManagement() {
        this.rooms        = new ArrayList<>();
        this.customers    = new ArrayList<>();
        this.reservations = new ArrayList<>();
        initializeRooms();
    }

    // ==================== INITIALIZER ====================

    /**
     * Seeds the system with pre-defined hotel rooms across three categories.
     */
    private void initializeRooms() {
        // Standard Rooms (101–105)
        rooms.add(new Room(101, RoomCategory.STANDARD, 2500, 2, "Cozy city-view room with AC & TV"));
        rooms.add(new Room(102, RoomCategory.STANDARD, 2500, 2, "Cozy city-view room with AC & TV"));
        rooms.add(new Room(103, RoomCategory.STANDARD, 2800, 3, "Spacious standard room, 3-bed"));
        rooms.add(new Room(104, RoomCategory.STANDARD, 2800, 3, "Spacious standard room, 3-bed"));
        rooms.add(new Room(105, RoomCategory.STANDARD, 3000, 4, "Family standard room, 4-bed"));

        // Deluxe Rooms (201–204)
        rooms.add(new Room(201, RoomCategory.DELUXE, 5000, 2, "Deluxe room, king bed & balcony"));
        rooms.add(new Room(202, RoomCategory.DELUXE, 5000, 2, "Deluxe room, king bed & balcony"));
        rooms.add(new Room(203, RoomCategory.DELUXE, 6000, 4, "Deluxe family room, garden view"));
        rooms.add(new Room(204, RoomCategory.DELUXE, 7000, 4, "Deluxe corner room, panoramic view"));

        // Suite Rooms (301–303)
        rooms.add(new Room(301, RoomCategory.SUITE, 12000, 2, "Luxury suite, jacuzzi & butler"));
        rooms.add(new Room(302, RoomCategory.SUITE, 15000, 4, "Presidential suite, living area"));
        rooms.add(new Room(303, RoomCategory.SUITE, 18000, 6, "Penthouse suite, rooftop terrace"));
    }

    // ==================== ID GENERATORS ====================

    private String generateCustomerId() {
        return "CUST" + customerCounter.incrementAndGet();
    }

    private String generateReservationId() {
        return String.format("RES%04d", reservationCounter.getAndIncrement());
    }

    // ==================== ROOM OPERATIONS ====================

    /**
     * Displays all available rooms in a formatted table.
     * Polymorphism: overloaded with category filter variant below.
     */
    public void displayAvailableRooms() {
        List<Room> available = rooms.stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());

        if (available.isEmpty()) {
            printWarning("No rooms are currently available.");
            return;
        }

        printRoomTable(available, "AVAILABLE ROOMS");
    }

    /**
     * Overloaded: Displays available rooms filtered by category (Polymorphism).
     *
     * @param category Room category to filter
     */
    public void displayAvailableRooms(RoomCategory category) {
        List<Room> filtered = rooms.stream()
                .filter(r -> r.isAvailable() && r.getCategory() == category)
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            printWarning("No " + category + " rooms are currently available.");
            return;
        }

        printRoomTable(filtered, "AVAILABLE " + category + " ROOMS");
    }

    /**
     * Displays all rooms (both available and booked).
     */
    public void displayAllRooms() {
        printRoomTable(rooms, "ALL ROOMS");
    }

    /**
     * Searches for a room by its room number.
     *
     * @param roomNumber The room number to search
     * @throws IllegalArgumentException if room number is not found
     */
    public void searchRoomByNumber(int roomNumber) {
        Optional<Room> found = rooms.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .findFirst();

        if (found.isPresent()) {
            Room r = found.get();
            System.out.println();
            System.out.println("  ┌─────────────────────────────────────────┐");
            System.out.println("  │            ROOM SEARCH RESULT            │");
            System.out.println("  ├─────────────────────────────────────────┤");
            System.out.printf ("  │  Room Number   : %-23d│%n", r.getRoomNumber());
            System.out.printf ("  │  Category      : %-23s│%n", r.getCategory());
            System.out.printf ("  │  Description   : %-23s│%n", r.getDescription());
            System.out.printf ("  │  Price/Night   : ₹%-22.0f│%n", r.getPricePerNight());
            System.out.printf ("  │  Max Occupancy : %-23d│%n", r.getMaxOccupancy());
            System.out.printf ("  │  Status        : %-23s│%n",
                    r.isAvailable() ? "✅ Available" : "❌ Booked");
            System.out.println("  └─────────────────────────────────────────┘");
        } else {
            throw new IllegalArgumentException("Room #" + roomNumber + " does not exist in this hotel.");
        }
    }

    /**
     * Checks if a specific room is available.
     *
     * @param roomNumber Room number to check
     * @return true if available, false if booked
     */
    public boolean isRoomAvailable(int roomNumber) {
        return rooms.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .map(Room::isAvailable)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Room #" + roomNumber + " not found."));
    }

    // ==================== BOOKING OPERATIONS ====================

    /**
     * Interactively books a room for a new or returning customer.
     * Demonstrates: Input validation, exception handling, OOP composition.
     *
     * @param scanner Scanner for reading console input
     */
    public void bookRoom(Scanner scanner) {
        System.out.println();
        System.out.println("  ════════════════════════════════════");
        System.out.println("          📋  BOOK A ROOM");
        System.out.println("  ════════════════════════════════════");

        displayAvailableRooms();

        // Step 1: Select Room
        int roomNumber = readInt(scanner, "  Enter Room Number to Book: ");

        Room selectedRoom = rooms.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Room #" + roomNumber + " does not exist."));

        if (!selectedRoom.isAvailable()) {
            throw new IllegalStateException(
                    "Room #" + roomNumber + " is already booked. Please choose another room.");
        }

        // Step 2: Collect Guest Details
        System.out.println();
        System.out.println("  ── Guest Information ──────────────");
        System.out.print("  Enter Guest Name          : ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) throw new IllegalArgumentException("Guest name cannot be empty.");

        System.out.print("  Enter Phone Number        : ");
        String phone = scanner.nextLine().trim();
        if (!phone.matches("\\d{10}"))
            throw new IllegalArgumentException("Invalid phone number. Must be 10 digits.");

        System.out.print("  Enter Email Address       : ");
        String email = scanner.nextLine().trim();
        if (!email.contains("@") || !email.contains("."))
            throw new IllegalArgumentException("Invalid email address.");

        System.out.print("  ID Proof Type (Aadhaar/Passport/DL): ");
        String idType = scanner.nextLine().trim();
        if (idType.isEmpty()) throw new IllegalArgumentException("ID proof type cannot be empty.");

        System.out.print("  ID Proof Number           : ");
        String idNumber = scanner.nextLine().trim();
        if (idNumber.isEmpty()) throw new IllegalArgumentException("ID proof number cannot be empty.");

        int guests = readInt(scanner, "  Number of Guests          : ");
        if (guests < 1)
            throw new IllegalArgumentException("Number of guests must be at least 1.");
        if (guests > selectedRoom.getMaxOccupancy())
            throw new IllegalArgumentException("Room #" + roomNumber + " allows max "
                    + selectedRoom.getMaxOccupancy() + " guest(s). You entered: " + guests);

        // Step 3: Collect Stay Dates
        System.out.println();
        System.out.println("  ── Stay Details (Format: dd-MM-yyyy) ──");
        LocalDate checkIn  = readDate(scanner, "  Check-In Date             : ");
        LocalDate checkOut = readDate(scanner, "  Check-Out Date            : ");

        if (!checkOut.isAfter(checkIn))
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        if (checkIn.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Check-in date cannot be in the past.");

        // Step 4: Payment Method
        System.out.println();
        System.out.println("  ── Payment ─────────────────────────");
        System.out.println("  1. Cash   2. Credit/Debit Card   3. UPI");
        int payChoice = readInt(scanner, "  Select Payment Method     : ");
        String payMethod;
        switch (payChoice) {
            case 1:  payMethod = "Cash";  break;
            case 2:  payMethod = "Card";  break;
            case 3:  payMethod = "UPI";   break;
            default: payMethod = "Cash";
        }

        // Step 5: Create Customer and Reservation objects
        String customerId = generateCustomerId();
        Customer customer = new Customer(customerId, name, phone, email, idType, idNumber, guests);
        customers.add(customer);

        String reservationId = generateReservationId();
        Reservation reservation = new Reservation(reservationId, customer, selectedRoom,
                checkIn, checkOut, payMethod);

        // Step 6: Payment Simulation
        System.out.println();
        System.out.printf("  💳 Processing %s payment of ₹%.0f ...%n",
                payMethod, reservation.getTotalAmount());
        simulatePaymentDelay();
        System.out.println("  ✅ Payment successful!");
        reservation.setPaid(true);

        // Step 7: Confirm Booking
        selectedRoom.setAvailable(false);
        reservations.add(reservation);

        // Print confirmation slip
        reservation.printConfirmation();
    }

    /**
     * Simulates a payment processing delay for realism.
     */
    private void simulatePaymentDelay() {
        try {
            Thread.sleep(1200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ==================== CANCELLATION ====================

    /**
     * Cancels an existing reservation by reservation ID.
     *
     * @param scanner Scanner for reading confirmation
     */
    public void cancelReservation(Scanner scanner) {
        System.out.println();
        System.out.println("  ════════════════════════════════════");
        System.out.println("        ❌  CANCEL RESERVATION");
        System.out.println("  ════════════════════════════════════");

        if (reservations.isEmpty()) {
            printWarning("No reservations found to cancel.");
            return;
        }

        System.out.print("  Enter Reservation ID (e.g. RES0001): ");
        String resId = scanner.nextLine().trim().toUpperCase();

        Reservation reservation = reservations.stream()
                .filter(r -> r.getReservationId().equals(resId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reservation ID '" + resId + "' not found."));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Reservation " + resId + " is already cancelled.");
        }

        // Confirmation prompt
        System.out.printf("%n  ⚠️  Cancel reservation %s for %s (Room #%d)?%n",
                resId, reservation.getCustomer().getName(), reservation.getRoom().getRoomNumber());
        System.out.print("  Confirm cancellation? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            reservation.cancel(); // Sets status and frees the room
            System.out.println();
            System.out.println("  ✅ Reservation " + resId + " has been successfully cancelled.");
            System.out.println("  Room #" + reservation.getRoom().getRoomNumber()
                    + " is now available for booking.");
        } else {
            System.out.println("  ℹ️  Cancellation aborted. Reservation remains active.");
        }
    }

    // ==================== VIEW RESERVATIONS ====================

    /**
     * Displays all reservations in a formatted table.
     */
    public void viewAllReservations() {
        System.out.println();
        System.out.println("  ════════════════════════════════════════════════════════════════════════════════════");
        System.out.println("                                   ALL RESERVATIONS");
        System.out.println("  ════════════════════════════════════════════════════════════════════════════════════");

        if (reservations.isEmpty()) {
            System.out.println("  No reservations found.");
            System.out.println("  ════════════════════════════════════════════════════════════════════════════════════");
            return;
        }

        System.out.println("  ┌────────────────┬──────────────────────┬────────┬──────────────┬──────────────┬────────────┬────────────────┐");
        System.out.println("  │ Reservation ID │ Guest Name           │ Room   │ Check-In     │ Check-Out    │ Status     │ Total (₹)      │");
        System.out.println("  ├────────────────┼──────────────────────┼────────┼──────────────┼──────────────┼────────────┼────────────────┤");

        for (Reservation r : reservations) {
            System.out.println("  " + r.toSummaryRow());
        }

        System.out.println("  └────────────────┴──────────────────────┴────────┴──────────────┴──────────────┴────────────┴────────────────┘");
        System.out.printf("  Total Reservations: %d%n%n", reservations.size());
    }

    /**
     * Displays detailed info for a specific reservation by ID.
     *
     * @param scanner Scanner for reading reservation ID
     */
    public void viewReservationDetails(Scanner scanner) {
        System.out.println();
        System.out.print("  Enter Reservation ID: ");
        String resId = scanner.nextLine().trim().toUpperCase();

        Reservation reservation = reservations.stream()
                .filter(r -> r.getReservationId().equals(resId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reservation '" + resId + "' not found."));

        reservation.printConfirmation();
        reservation.getCustomer().printDetails();
    }

    // ==================== STATS ====================

    /**
     * Prints a quick summary of hotel occupancy stats.
     */
    public void printHotelStats() {
        long totalRooms     = rooms.size();
        long bookedRooms    = rooms.stream().filter(r -> !r.isAvailable()).count();
        long availableRooms = totalRooms - bookedRooms;
        long confirmedRes   = reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED).count();
        double totalRevenue = reservations.stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                .mapToDouble(Reservation::getTotalAmount)
                .sum();

        System.out.println();
        System.out.println("  ╔══════════════════════════════════════╗");
        System.out.println("  ║        🏨  HOTEL STATISTICS           ║");
        System.out.println("  ╠══════════════════════════════════════╣");
        System.out.printf ("  ║  Total Rooms       : %-16d║%n", totalRooms);
        System.out.printf ("  ║  Available Rooms   : %-16d║%n", availableRooms);
        System.out.printf ("  ║  Booked Rooms      : %-16d║%n", bookedRooms);
        System.out.printf ("  ║  Active Bookings   : %-16d║%n", confirmedRes);
        System.out.printf ("  ║  Total Customers   : %-16d║%n", customers.size());
        System.out.printf ("  ║  Total Revenue     : ₹%-15.0f║%n", totalRevenue);
        System.out.println("  ╚══════════════════════════════════════╝");
    }

    // ==================== HELPERS ====================

    /**
     * Prints a formatted room table with given title.
     *
     * @param roomList List of rooms to display
     * @param title    Table header title
     */
    private void printRoomTable(List<Room> roomList, String title) {
        System.out.println();
        System.out.println("  ══════════════════════════════════════════════════════════════════════════════════════");
        System.out.println("                                 " + title);
        System.out.println("  ══════════════════════════════════════════════════════════════════════════════════════");
        System.out.println("  ┌────────┬──────────────┬────────────────────────────┬────────────────┬──────┬───────────────┐");
        System.out.println("  │ Room # │ Category     │ Description                │ Price/Night(₹) │ Max  │ Status        │");
        System.out.println("  ├────────┼──────────────┼────────────────────────────┼────────────────┼──────┼───────────────┤");

        for (Room r : roomList) {
            System.out.println("  " + r.toTableRow());
        }

        System.out.println("  └────────┴──────────────┴────────────────────────────┴────────────────┴──────┴───────────────┘");
        System.out.printf ("  Showing %d room(s)%n%n", roomList.size());
    }

    /**
     * Reads a valid integer from the console with a prompt.
     * Demonstrates exception handling for invalid input.
     *
     * @param scanner Scanner instance
     * @param prompt  Message shown to the user
     * @return Parsed integer value
     * @throws IllegalArgumentException if input is not a valid integer
     */
    private int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid input '" + input + "'. Please enter a number.");
        }
    }

    /**
     * Reads and parses a date from the console in dd-MM-yyyy format.
     *
     * @param scanner Scanner instance
     * @param prompt  Message shown to the user
     * @return Parsed LocalDate
     * @throws IllegalArgumentException if date format is invalid
     */
    private LocalDate readDate(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return LocalDate.parse(input, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date '" + input + "'. Use format dd-MM-yyyy (e.g. 25-12-2025).");
        }
    }

    /**
     * Prints a styled warning message.
     *
     * @param message Warning text to display
     */
    private void printWarning(String message) {
        System.out.println();
        System.out.println("  ⚠️  " + message);
        System.out.println();
    }

    // ==================== GETTERS (for potential extension) ====================

    public ArrayList<Room> getRooms() {
        return rooms;
    }

    public ArrayList<Customer> getCustomers() {
        return customers;
    }

    public ArrayList<Reservation> getReservations() {
        return reservations;
    }
}
