package main;

import model.Room.RoomCategory;
import service.HotelManagement;

import java.util.Scanner;

/**
 * Main.java
 * Entry point of the Hotel Reservation System.
 * Provides a menu-driven console interface for all hotel operations.
 * Demonstrates: Exception handling, clean main loop, user interaction.
 *
 * @author Hotel Reservation System
 * @version 1.0
 */
public class Main {

    // ==================== CONSTANTS ====================

    private static final String HOTEL_NAME    = "The Grand Royal Hotel";
    private static final String HOTEL_TAGLINE = "Luxury & Comfort Redefined";
    private static final String VERSION       = "v1.0";

    // ==================== MAIN METHOD ====================

    public static void main(String[] args) {
        Scanner scanner          = new Scanner(System.in);
        HotelManagement hotel    = new HotelManagement();
        boolean running          = true;

        printBanner();

        while (running) {
            printMenu();
            int choice = readMenuChoice(scanner);

            System.out.println();

            switch (choice) {

                // ── 1. View Available Rooms ─────────────────────────────────
                case 1:
                    System.out.println("  Filter by category?");
                    System.out.println("  1. All Available  2. Standard  3. Deluxe  4. Suite");
                    int filterChoice = readMenuChoice(scanner);
                    switch (filterChoice) {
                        case 2: hotel.displayAvailableRooms(RoomCategory.STANDARD); break;
                        case 3: hotel.displayAvailableRooms(RoomCategory.DELUXE);   break;
                        case 4: hotel.displayAvailableRooms(RoomCategory.SUITE);    break;
                        default: hotel.displayAvailableRooms();
                    }
                    break;

                // ── 2. Book a Room ───────────────────────────────────────────
                case 2:
                    try {
                        hotel.bookRoom(scanner);
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        printError("Booking Failed: " + e.getMessage());
                    } catch (Exception e) {
                        printError("Unexpected error during booking: " + e.getMessage());
                    }
                    break;

                // ── 3. Cancel Reservation ────────────────────────────────────
                case 3:
                    try {
                        hotel.cancelReservation(scanner);
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        printError("Cancellation Failed: " + e.getMessage());
                    }
                    break;

                // ── 4. View All Reservations ─────────────────────────────────
                case 4:
                    System.out.println("  1. View All   2. View Specific Reservation");
                    int viewChoice = readMenuChoice(scanner);
                    try {
                        if (viewChoice == 2) {
                            hotel.viewReservationDetails(scanner);
                        } else {
                            hotel.viewAllReservations();
                        }
                    } catch (IllegalArgumentException e) {
                        printError(e.getMessage());
                    }
                    break;

                // ── 5. Search Room ───────────────────────────────────────────
                case 5:
                    try {
                        System.out.print("  Enter Room Number to Search: ");
                        String input = scanner.nextLine().trim();
                        int roomNum  = Integer.parseInt(input);
                        hotel.searchRoomByNumber(roomNum);
                    } catch (NumberFormatException e) {
                        printError("Invalid room number. Please enter a numeric value.");
                    } catch (IllegalArgumentException e) {
                        printError(e.getMessage());
                    }
                    break;

                // ── 6. View All Rooms (Admin) ────────────────────────────────
                case 6:
                    hotel.displayAllRooms();
                    break;

                // ── 7. Hotel Statistics ──────────────────────────────────────
                case 7:
                    hotel.printHotelStats();
                    break;

                // ── 8. Exit ──────────────────────────────────────────────────
                case 8:
                    running = false;
                    printGoodbye();
                    break;

                default:
                    printError("Invalid option. Please select a number between 1 and 8.");
            }

            // Pause before returning to menu
            if (running) {
                System.out.println();
                System.out.print("  Press ENTER to return to menu...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    // ==================== UI HELPERS ====================

    /**
     * Prints the hotel welcome banner at startup.
     */
    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║                                                  ║");
        System.out.println("  ║        🏨  HOTEL RESERVATION SYSTEM  🏨           ║");
        System.out.println("  ║                                                  ║");
        System.out.println("  ║          " + centerText(HOTEL_NAME, 38) + "          ║");
        System.out.println("  ║          " + centerText(HOTEL_TAGLINE, 38) + "          ║");
        System.out.println("  ║                                            " + VERSION + "  ║");
        System.out.println("  ║                                                  ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");
        System.out.println();
    }

    /**
     * Prints the main navigation menu.
     */
    private static void printMenu() {
        System.out.println("  ┌─────────────────────────────────────┐");
        System.out.println("  │         MAIN MENU                   │");
        System.out.println("  ├─────────────────────────────────────┤");
        System.out.println("  │  1.  View Available Rooms           │");
        System.out.println("  │  2.  Book a Room                    │");
        System.out.println("  │  3.  Cancel Reservation             │");
        System.out.println("  │  4.  View Reservations              │");
        System.out.println("  │  5.  Search Room by Number          │");
        System.out.println("  │  6.  View All Rooms                 │");
        System.out.println("  │  7.  Hotel Statistics               │");
        System.out.println("  │  8.  Exit                           │");
        System.out.println("  └─────────────────────────────────────┘");
        System.out.print("  Enter your choice: ");
    }

    /**
     * Safely reads a menu choice integer, defaulting to 0 on invalid input.
     */
    private static int readMenuChoice(Scanner scanner) {
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1; // Will hit the default case
        }
    }

    /**
     * Prints a styled error message.
     *
     * @param message Error description
     */
    private static void printError(String message) {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.printf ("  ║  ❌ ERROR: %-31s║%n", message.length() > 31
                ? message.substring(0, 28) + "..." : message);
        System.out.println("  ╚══════════════════════════════════════════╝");
        // Print full message below if it was truncated
        if (message.length() > 31) {
            System.out.println("  ❌ " + message);
        }
        System.out.println();
    }

    /**
     * Prints the goodbye message on exit.
     */
    private static void printGoodbye() {
        System.out.println();
        System.out.println("  ╔════════════════════════════════════════╗");
        System.out.println("  ║   Thank you for using our system!      ║");
        System.out.println("  ║   Have a wonderful day! 🌟             ║");
        System.out.println("  ╚════════════════════════════════════════╝");
        System.out.println();
    }

    /**
     * Centers text within a given width for banner display.
     *
     * @param text  Text to center
     * @param width Total width to center within
     * @return Padded string
     */
    private static String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text + " ".repeat(width - text.length() - padding);
    }
}
