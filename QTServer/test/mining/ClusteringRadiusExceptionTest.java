package mining;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test class ClusteringRadiusException")
public class ClusteringRadiusExceptionTest {

    @Test
    @DisplayName("Calling default constructor test")
    // Verifing that the default constructor sets the message to the exception name.
    public void DefaultConstructorTest(){
        ClusteringRadiusException ex = new ClusteringRadiusException();
        String default_message_expected = "ClusteringRadiusException";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling constructor with error message parameter test")
    // Verifing that the paremetrized constructor sets the error message to the exception.
    public void ParametrizedConstructorTest(){
        ClusteringRadiusException ex = new ClusteringRadiusException("Error message");
        String default_message_expected = "Error message";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling toString test")
     // Verifing that the toString returns a formatted string of the error occurred.
    public void toStringTest(){
        ClusteringRadiusException ex = new ClusteringRadiusException("Error message");
        String default_message_expected = "[!]Error message";
        assertEquals(ex.toString(), default_message_expected);
    }

    @Test
    @DisplayName("Is Checked exception test")
    // Verifing that the exception is a sub-class of Exception.
    public void hierarchyTest(){
        ClusteringRadiusException ex = new ClusteringRadiusException("Error message");
        assertTrue(ex instanceof Exception);
    }
}
