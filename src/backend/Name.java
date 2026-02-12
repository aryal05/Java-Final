package backend;

/**
 * Name class - Represents a person's name with first and last name
 */
public class Name {
    private String firstName;
    private String lastName;

    /**
     * Constructor with first and last name
     * @param firstName The first name
     * @param lastName The last name
     */
    public Name(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Constructor with full name (splits into first and last)
     * @param fullName The full name to parse
     */
    public Name(String fullName) {
        String[] parts = fullName.trim().split("\\s+", 2);
        this.firstName = parts[0];
        this.lastName = parts.length > 1 ? parts[1] : "";
    }

    /**
     * Gets the first name
     * @return The first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the first name
     * @param firstName The first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the last name
     * @return The last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the last name
     * @param lastName The last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the full name (first + last)
     * @return The full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Gets the initials (first letter of first and last name)
     * @return The initials in uppercase
     */
    public String getInitials() {
        String initials = "";
        if (firstName != null && !firstName.isEmpty()) {
            initials += firstName.charAt(0);
        }
        if (lastName != null && !lastName.isEmpty()) {
            initials += lastName.charAt(0);
        }
        return initials.toUpperCase();
    }

    /**
     * Returns string representation of the name
     * @return The full name
     */
    @Override
    public String toString() {
        return getFullName();
    }
}