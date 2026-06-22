package model;

/**
 * Room.java
 * Represents a hotel room with its properties and status.
 * Demonstrates: Encapsulation, Abstraction
 *
 * @author Hotel Reservation System
 * @version 1.0
 */
public class Room {

    // ==================== ENUMS ====================

    /**
     * Room categories available in the hotel.
     */
    public enum RoomCategory {
        STANDARD, DELUXE, SUITE
    }

    // ==================== PRIVATE FIELDS (Encapsulation) ====================

    private int roomNumber;
    private RoomCategory category;
    private double pricePerNight;
    private boolean isAvailable;
    private int maxOccupancy;
    private String description;

    // ==================== CONSTRUCTORS ====================

    /**
     * Parameterized constructor to initialize a Room object.
     *
     * @param roomNumber    Unique room number
     * @param category      Room category (STANDARD, DELUXE, SUITE)
     * @param pricePerNight Nightly rate in INR
     * @param maxOccupancy  Maximum number of guests allowed
     * @param description   Brief description of the room
     */
    public Room(int roomNumber, RoomCategory category, double pricePerNight,
                int maxOccupancy, String description) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.isAvailable = true; // All rooms start as available
        this.maxOccupancy = maxOccupancy;
        this.description = description;
    }

    // ==================== GETTERS AND SETTERS ====================

    public int getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public void setCategory(RoomCategory category) {
        this.category = category;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public int getMaxOccupancy() {
        return maxOccupancy;
    }

    public void setMaxOccupancy(int maxOccupancy) {
        this.maxOccupancy = maxOccupancy;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Returns the category label with emoji for display.
     */
    public String getCategoryLabel() {
        switch (category) {
            case STANDARD: return "🛏  Standard";
            case DELUXE:   return "🌟 Deluxe";
            case SUITE:    return "👑 Suite";
            default:       return category.toString();
        }
    }

    /**
     * Returns a formatted string showing room details in a table row.
     */
    public String toTableRow() {
        String status = isAvailable ? "✅ Available" : "❌ Booked";
        return String.format("| %-6d | %-12s | %-26s | %-14.0f | %-4d | %-13s |",
                roomNumber, getCategoryLabel(), description, pricePerNight, maxOccupancy, status);
    }

    @Override
    public String toString() {
        return String.format("Room #%d [%s] - ₹%.0f/night | Occupancy: %d | %s",
                roomNumber, category, pricePerNight, maxOccupancy,
                isAvailable ? "Available" : "Booked");
    }
}
