package database;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test QUERY_TYPE enum")
public class QUERY_TYPETest {

    @Test
    @DisplayName("Contains Min And Max Constants test")
    void containsMinAndMaxConstantsTest() {
        assertNotNull(QUERY_TYPE.valueOf("MIN"));
        assertNotNull(QUERY_TYPE.valueOf("MAX"));
    }
}
