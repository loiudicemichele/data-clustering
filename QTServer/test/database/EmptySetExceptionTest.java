package database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test EmptySetException class")
public class EmptySetExceptionTest {

    @Test
    @DisplayName("Calling default constructor test.")
    // Verifing that the default constructor sets the message to the exception name.
    public void DefaultConstructorTest(){
        EmptySetException ex = new EmptySetException();
        String default_message_expected = "EmptySetException";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling constructor with error message parameter test")
    // Verifing that the paremetrized constructor sets the error message to the exception.
    public void ParametrizedConstructorTest(){
        EmptySetException ex = new EmptySetException("Error message");
        String default_message_expected = "Error message";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling toString test")
    // Verifing that the toString returns a formatted string of the error occurred.
    public void toStringTest(){
        EmptySetException ex = new EmptySetException("Error message");
        String default_message_expected = "[!]Error message";
        assertEquals(ex.toString(), default_message_expected);
    }

    @Test
    @DisplayName("Is Checked exception test")
    // Verifing that the exception is a sub-class of Exception.
    public void hierarchyTest(){
        EmptySetException ex = new EmptySetException("Error message");
        assertTrue(ex instanceof Exception);
    }
}
