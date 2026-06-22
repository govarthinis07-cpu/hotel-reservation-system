package model;

/**
 * Customer.java
 * Represents a hotel guest with personal and contact information.
 * Demonstrates: Encapsulation
 *
 * @author Hotel Reservation System
 * @version 1.0
 */
public class Customer {

    // ==================== PRIVATE FIELDS (Encapsulation) ====================

    private String customerId;
    private String name;
    private String phone;
    private String email;
    private String idProofType;   // Aadhaar / Passport / Driving License
    private String idProofNumber;
    private int numberOfGuests;

    // ==================== CONSTRUCTOR ====================

    /**
     * Parameterized constructor to initialize a Customer object.
     *
     * @param customerId     Auto-generated unique customer ID
     * @param name           Full name of the guest
     * @param phone          Contact phone number
     * @param email          Email address
     * @param idProofType    Type of ID proof (Aadhaar/Passport/etc.)
     * @param idProofNumber  ID proof number
     * @param numberOfGuests Number of guests checking in
     */
    public Customer(String customerId, String name, String phone, String email,
                    String idProofType, String idProofNumber, int numberOfGuests) {
        this.customerId  = customerId;
        this.name        = name;
        this.phone       = phone;
        this.email       = email;
        this.idProofType = idProofType;
        this.idProofNumber = idProofNumber;
        this.numberOfGuests = numberOfGuests;
    }

    // ==================== GETTERS AND SETTERS ====================

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getIdProofType() {
        return idProofType;
    }

    public void setIdProofType(String idProofType) {
        this.idProofType = idProofType;
    }

    public String getIdProofNumber() {
        return idProofNumber;
    }

    public void setIdProofNumber(String idProofNumber) {
        this.idProofNumber = idProofNumber;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Prints a formatted customer detail card to the console.
     */
    public void printDetails() {
        System.out.println("  ┌────────────────────────────────────────┐");
        System.out.println("  │           CUSTOMER DETAILS             │");
        System.out.println("  ├────────────────────────────────────────┤");
        System.out.printf ("  │  Customer ID   : %-22s │%n", customerId);
        System.out.printf ("  │  Name          : %-22s │%n", name);
        System.out.printf ("  │  Phone         : %-22s │%n", phone);
        System.out.printf ("  │  Email         : %-22s │%n", email);
        System.out.printf ("  │  ID Proof      : %-22s │%n", idProofType);
        System.out.printf ("  │  ID Number     : %-22s │%n", idProofNumber);
        System.out.printf ("  │  No. of Guests : %-22d │%n", numberOfGuests);
        System.out.println("  └────────────────────────────────────────┘");
    }

    @Override
    public String toString() {
        return String.format("Customer[%s] %s | Phone: %s | Email: %s | Guests: %d",
                customerId, name, phone, email, numberOfGuests);
    }
}
