package server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test ServerException class")
public class ServerExceptionTest {
    
    @Test
    @DisplayName("Calling default constructor test")
    // Verifing that the default constructor sets the message to the exception name.
    public void DefaultConstructorTest(){
        ServerException ex = new ServerException();
        String default_message_expected = "ServerException";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling constructor with error message parameter test")
    // Verifing that the paremetrized constructor sets the error message to the exception.
    public void ParametrizedConstructorTest(){
        ServerException ex = new ServerException("Error message");
        String default_message_expected = "Error message";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling toString test")
    // Verifing that the toString returns a formatted string of the error occurred.
    public void toStringTest(){
        ServerException ex = new ServerException("Error message");
        String default_message_expected = "Error message";
        assertEquals(ex.toString(), default_message_expected);
    }

    @Test
    @DisplayName("Calling serverErrorString() test")
    // Verifing that the serverErrorString method returns a formatted string of the error occurred.
    public void serverErrorStringTest(){
        ServerException ex = new ServerException("Error message");
        String default_message_expected = "[!]Exception in thread:  <Thread Name>!\nError message";
        assertEquals(ex.serverErrorString("<Thread Name>"), default_message_expected);
    }

    @Test
    @DisplayName("Is Checked exception test")
    // Verifing that the exception is a sub-class of Exception.
    public void hierarchyTest(){
        ServerException ex = new ServerException("Error message");
        assertTrue(ex instanceof Exception);
    }
}
