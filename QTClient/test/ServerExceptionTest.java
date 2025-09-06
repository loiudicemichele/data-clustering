import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test ServerException class")
public class ServerExceptionTest {
    
    @Test
    @DisplayName("Calling default constructor test")
    public void DefaultConstructorTest(){
        ServerException ex = new ServerException();
        String default_message_expected = "[!] The server has encountered an error!\nServerException";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling constructor with error message parameter test")
    public void ParametrizedConstructorTest(){
        ServerException ex = new ServerException("Error message");
        String default_message_expected = "[!] The server has encountered an error!\nError message";
        assertEquals(ex.getMessage(), default_message_expected);
    }

    @Test
    @DisplayName("Calling toString test")
    public void toStringTest(){
        ServerException ex = new ServerException("Error message");
        String default_message_expected = "[!] The server has encountered an error!\nError message";
        assertEquals(ex.toString(), default_message_expected);
        assertEquals(ex.toString(), ex.getMessage());
    }

    @Test
    @DisplayName("Is Checked exception test")
    public void hierarchyTest(){
        ServerException ex = new ServerException("Error message");
        assertTrue(ex instanceof Exception);
    }
}
