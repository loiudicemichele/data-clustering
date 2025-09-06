package data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test EmptyDatasetException class")
public class EmptyDatasetExceptionTest {
    
    @Test
    @DisplayName("Calling default constructor test.")
    // Verifing that the default constructor sets the message to the exception name.
    public void DefaultConstructorTest(){
        EmptyDatasetException ex = new EmptyDatasetException();
        String default_message_expected = "EmptyDatasetException";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling constructor with error message parameter test")
    // Verifing that the paremetrized constructor sets the error message to the exception.
    public void ParametrizedConstructorTest(){
        EmptyDatasetException ex = new EmptyDatasetException("Error message");
        String default_message_expected = "Error message";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling toString test")
    // Verifing that the toString returns a formatted string of the error occurred.
    public void toStringTest(){
        EmptyDatasetException ex = new EmptyDatasetException("Error message");
        String default_message_expected = "[!]Error message";
        assertEquals(ex.toString(), default_message_expected);
    }

    @Test
    @DisplayName("Is Checked exception test")
    // Verifing that the exception is a sub-class of Exception.
    public void hierarchyTest(){
        EmptyDatasetException ex = new EmptyDatasetException("Error message");
        assertTrue(ex instanceof Exception);
    }
}
