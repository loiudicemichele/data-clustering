package database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test DatabaseConnectionException class")
public class DatabaseConnectionExceptionTest {

    @Test
    @DisplayName("Calling default constructor test.")
    public void DefaultConstructorTest(){
        // Verifing that the default constructor sets the message to the exception name.
        DatabaseConnectionException ex = new DatabaseConnectionException();
        String default_message_expected = "DatabaseConnectionException";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling constructor with error message parameter test")
    public void ParametrizedConstructorTest(){
        // Verifing that the paremetrized constructor sets the error message to the exception.
        DatabaseConnectionException ex = new DatabaseConnectionException("Error message");
        String default_message_expected = "Error message";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling toString test")
    public void toStringTest(){
        // Verifing that the toString returns a formatted string of the error occurred.
        DatabaseConnectionException ex = new DatabaseConnectionException("Error message");
        String default_message_expected = "Error message";
        assertEquals(ex.toString(), default_message_expected);
    }

    @Test
    @DisplayName("Is Checked exception test")
    // Verifing that the exception is a sub-class of Exception.
    public void hierarchyTest(){
        DatabaseConnectionException ex = new DatabaseConnectionException("Error message");
        assertTrue(ex instanceof Exception);
    }
}
