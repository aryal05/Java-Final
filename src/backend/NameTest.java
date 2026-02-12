package backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the Name class
 */
@DisplayName("Name Class Tests")
public class NameTest {

    // ===== Constructor Tests =====

    @Test
    @DisplayName("Two-argument constructor sets first and last name")
    void testTwoArgConstructor() {
        Name name = new Name("John", "Doe");
        assertEquals("John", name.getFirstName());
        assertEquals("Doe", name.getLastName());
    }

    @Test
    @DisplayName("Single-argument constructor parses full name")
    void testSingleArgConstructor() {
        Name name = new Name("John Doe");
        assertEquals("John", name.getFirstName());
        assertEquals("Doe", name.getLastName());
    }

    @Test
    @DisplayName("Single-argument constructor with only first name")
    void testSingleArgConstructorFirstNameOnly() {
        Name name = new Name("John");
        assertEquals("John", name.getFirstName());
        assertEquals("", name.getLastName());
    }

    @Test
    @DisplayName("Single-argument constructor with extra spaces")
    void testSingleArgConstructorExtraSpaces() {
        Name name = new Name("  John   Doe  ");
        assertEquals("John", name.getFirstName());
        assertEquals("Doe", name.getLastName());
    }

    @Test
    @DisplayName("Single-argument constructor with multiple name parts")
    void testSingleArgConstructorMultipleParts() {
        Name name = new Name("John Michael Doe");
        assertEquals("John", name.getFirstName());
        assertEquals("Michael Doe", name.getLastName());
    }

    // ===== Getter and Setter Tests =====

    @Test
    @DisplayName("setFirstName updates first name")
    void testSetFirstName() {
        Name name = new Name("John", "Doe");
        name.setFirstName("Jane");
        assertEquals("Jane", name.getFirstName());
    }

    @Test
    @DisplayName("setLastName updates last name")
    void testSetLastName() {
        Name name = new Name("John", "Doe");
        name.setLastName("Smith");
        assertEquals("Smith", name.getLastName());
    }

    // ===== getFullName Tests =====

    @Test
    @DisplayName("getFullName returns first and last name concatenated")
    void testGetFullName() {
        Name name = new Name("John", "Doe");
        assertEquals("John Doe", name.getFullName());
    }

    @Test
    @DisplayName("getFullName with empty last name")
    void testGetFullNameEmptyLastName() {
        Name name = new Name("John");
        assertEquals("John ", name.getFullName());
    }

    // ===== getInitials Tests =====

    @Test
    @DisplayName("getInitials returns uppercase initials")
    void testGetInitials() {
        Name name = new Name("John", "Doe");
        assertEquals("JD", name.getInitials());
    }

    @Test
    @DisplayName("getInitials with lowercase names")
    void testGetInitialsLowercase() {
        Name name = new Name("john", "doe");
        assertEquals("JD", name.getInitials());
    }

    @Test
    @DisplayName("getInitials with only first name")
    void testGetInitialsFirstNameOnly() {
        Name name = new Name("John", "");
        assertEquals("J", name.getInitials());
    }

    @Test
    @DisplayName("getInitials with null first name")
    void testGetInitialsNullFirstName() {
        Name name = new Name("John", "Doe");
        name.setFirstName(null);
        assertEquals("D", name.getInitials());
    }

    @Test
    @DisplayName("getInitials with null last name")
    void testGetInitialsNullLastName() {
        Name name = new Name("John", "Doe");
        name.setLastName(null);
        assertEquals("J", name.getInitials());
    }

    // ===== toString Tests =====

    @Test
    @DisplayName("toString returns full name")
    void testToString() {
        Name name = new Name("John", "Doe");
        assertEquals("John Doe", name.toString());
    }
}
