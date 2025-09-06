package database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test NoValueException class")
public class NoValueExceptionTest {

    @Test
    @DisplayName("Calling default constructor test.")
    // Verifing that the default constructor sets the message to the exception name.
    public void DefaultConstructorTest(){
        NoValueException ex = new NoValueException();
        String default_message_expected = "NoValueException";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling constructor with error message parameter test")
    // Verifing that the paremetrized constructor sets the error message to the exception.
    public void ParametrizedConstructorTest(){
        NoValueException ex = new NoValueException("Error message");
        String default_message_expected = "Error message";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling toString test")
    // Verifing that the toString returns a formatted string of the error occurred.
    public void toStringTest(){
        NoValueException ex = new NoValueException("Error message");
        String default_message_expected = "[!]Error message";
        assertEquals(ex.toString(), default_message_expected);
    }

    @Test
    @DisplayName("Is Checked exception test")
    // Verifing that the exception is a sub-class of Exception.
    public void hierarchyTest(){
        NoValueException ex = new NoValueException("Error message");
        assertTrue(ex instanceof Exception);
    }
}
