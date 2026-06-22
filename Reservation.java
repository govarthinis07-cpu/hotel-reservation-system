package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Reservation.java
 * Represents a hotel booking linking a Customer to a Room for specific dates.
 * Demonstrates: Encapsulation, Association (links Customer and Room)
 *
 * @author Hotel Reservation System
 * @version 1.0
 */
public class Reservation {

    // ==================== ENUM ====================

    /**
     * Current status of this reservation.
     */
    public enum ReservationStatus {
        CONFIRMED, CANCELLED, CHECKED_IN, CHECKED_OUT
    }

    // ==================== PRIVATE FIELDS (Encapsulation) ====================

    private String reservationId;
    private Customer customer;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalAmount;
    private ReservationStatus status;
    private String paymentMethod;
    private boolean isPaid;

    // Date formatter for display
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    // ==================== CONSTRUCTOR ====================

    /**
     * Creates a new Reservation linking a customer and room for given dates.
     *
     * @param reservationId  Auto-generated unique reservation ID
     * @param customer       The guest making the booking
     * @param room           The room being reserved
     * @param checkInDate    Date of check-in
     * @param checkOutDate   Date of check-out
     * @param paymentMethod  Mode of payment (Cash / Card / UPI)
     */
    public Reservation(String reservationId, Customer customer, Room room,
                       LocalDate checkInDate, LocalDate checkOutDate, String paymentMethod) {
        this.reservationId = reservationId;
        this.customer      = customer;
        this.room          = room;
        this.checkInDate   = checkInDate;
        this.checkOutDate  = checkOutDate;
        this.paymentMethod = paymentMethod;
        this.status        = ReservationStatus.CONFIRMED;
        this.isPaid        = false;
        this.totalAmount   = calculateTotalAmount();
    }

    // ==================== GETTERS AND SETTERS ====================

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
        this.totalAmount = calculateTotalAmount(); // Recalculate on date change
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
        this.totalAmount = calculateTotalAmount(); // Recalculate on date change
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public void setPaid(boolean paid) {
        isPaid = paid;
    }

    // ==================== BUSINESS LOGIC ====================

    /**
     * Calculates total amount based on number of nights and room rate.
     *
     * @return Total cost for the stay
     */
    public double calculateTotalAmount() {
        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        return nights * room.getPricePerNight();
    }

    /**
     * Returns the number of nights for this reservation.
     */
    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    /**
     * Cancels this reservation and marks the room as available again.
     */
    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
        this.room.setAvailable(true);
    }

    /**
     * Prints a detailed formatted booking confirmation to the console.
     */
    public void printConfirmation() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║         🏨  BOOKING CONFIRMATION  🏨          ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║  Reservation ID  : %-26s║%n", reservationId);
        System.out.printf ("  ║  Status          : %-26s║%n", "✅ " + status);
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║               GUEST INFORMATION              ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║  Guest Name      : %-26s║%n", customer.getName());
        System.out.printf ("  ║  Customer ID     : %-26s║%n", customer.getCustomerId());
        System.out.printf ("  ║  Phone           : %-26s║%n", customer.getPhone());
        System.out.printf ("  ║  No. of Guests   : %-26d║%n", customer.getNumberOfGuests());
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║               ROOM INFORMATION               ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║  Room Number     : %-26d║%n", room.getRoomNumber());
        System.out.printf ("  ║  Category        : %-26s║%n", room.getCategory());
        System.out.printf ("  ║  Price/Night     : ₹%-25.0f║%n", room.getPricePerNight());
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║               STAY DETAILS                   ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║  Check-In        : %-26s║%n", checkInDate.format(DATE_FORMAT));
        System.out.printf ("  ║  Check-Out       : %-26s║%n", checkOutDate.format(DATE_FORMAT));
        System.out.printf ("  ║  Duration        : %-23s   ║%n", getNumberOfNights() + " Night(s)");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║               PAYMENT SUMMARY                ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.printf ("  ║  Payment Method  : %-26s║%n", paymentMethod);
        System.out.printf ("  ║  Payment Status  : %-26s║%n", isPaid ? "✅ PAID" : "⏳ PENDING");
        System.out.printf ("  ║  TOTAL AMOUNT    : ₹%-25.0f║%n", totalAmount);
        System.out.println("  ╚══════════════════════════════════════════════╝");
        System.out.println("  Thank you for choosing our hotel! Enjoy your stay.");
        System.out.println();
    }

    /**
     * Returns a short summary of this reservation for list display.
     */
    public String toSummaryRow() {
        return String.format("| %-14s | %-20s | %-6d | %-12s | %-12s | %-10s | %-14.0f |",
                reservationId,
                customer.getName(),
                room.getRoomNumber(),
                checkInDate.format(DATE_FORMAT),
                checkOutDate.format(DATE_FORMAT),
                status,
                totalAmount);
    }

    @Override
    public String toString() {
        return String.format("Reservation[%s] Customer: %s | Room: %d | %s to %s | ₹%.0f | %s",
                reservationId, customer.getName(), room.getRoomNumber(),
                checkInDate.format(DATE_FORMAT), checkOutDate.format(DATE_FORMAT),
                totalAmount, status);
    }
}
