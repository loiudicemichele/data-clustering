package keyboardinput;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Test Keyboard class")
class KeyboardTest {

    @BeforeEach
    void setUp() {
        // Resetting the static field of keyboard for each test run.
        Keyboard.resetErrorCount();
        Keyboard.setPrintErrors(false);
    }
    
    // Simulates the input stream from the user.
    private void provideInput(String data) {
        System.setIn(new ByteArrayInputStream(data.getBytes()));
        // Using reflection to access the private fields.
        try {
            Field readerField = Keyboard.class.getDeclaredField("reader");
            readerField.setAccessible(true);
            readerField.set(null, null);
            
            // Resetta il current_token
            Field tokenField = Keyboard.class.getDeclaredField("current_token");
            tokenField.setAccessible(true);
            tokenField.set(null, null);
            
            // Resetta il BufferedReader (opzionale ma consigliato)
            Field inField = Keyboard.class.getDeclaredField("in");
            inField.setAccessible(true);
            inField.set(null, new BufferedReader(new InputStreamReader(System.in)));
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to reset Keyboard state", e);
        }
    }

    void setPrintErrorsTrue(){
        Field printErrorsField;
        try {
            printErrorsField = Keyboard.class.getDeclaredField("printErrors");
            printErrorsField.setAccessible(true);
            printErrorsField.set(null, true);
        } catch (NoSuchFieldException|IllegalArgumentException|IllegalAccessException e) { 
            throw new RuntimeException("Field not accessible!", e);
        }
    }

    @Nested
    @DisplayName("readStringTest() test")
    class readStringTest{
        @Test
        @DisplayName("Reading a string test")
        void testReadString() {
            provideInput("Hello World\n");
            assertEquals("Hello World", Keyboard.readString());
        }
        @Test
        @DisplayName("Reading an empty input test")
        void testEmptyReadString() {
            provideInput("\n");
            assertEquals(null, Keyboard.readString());
        }
    }
    
    @Nested
    @DisplayName("readWord() test")
    class readWordTest{
        @Test
        @DisplayName("Reading a string test")
        void testReadWords() {
            provideInput("First Second\n");
            assertEquals("First", Keyboard.readWord());
            assertEquals("Second", Keyboard.readWord());
        }

        @Test
        @DisplayName("Reading an empty input test")
        void testReadEmptyWords() {
            provideInput("\n");
            assertEquals(null, Keyboard.readWord());
        }
    }
    
    @Nested
    @DisplayName("readBoolean() test")
    class readBooleanTest{
        @Test
        @DisplayName("Reading true test")
        void testReadBooleanTrue() {
            provideInput("true\n");
            assertTrue(Keyboard.readBoolean());
        }

        @Test
        @DisplayName("Reading false test")
        void testReadBooleanFalse() {
            provideInput("false\n");
            assertFalse(Keyboard.readBoolean());
        }

        @Test
        @DisplayName("Reading wrong value test")
        void testReadBooleanError() {
            setPrintErrorsTrue();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out, true));

            provideInput("y\n");
            boolean result = Keyboard.readBoolean();
            
            String output = out.toString();

            // Check the printed error message.
            assertTrue(output.contains("Error reading boolean data"));
            // Check if false is returned.
            assertFalse(result);
        }

    }

    @Nested
    @DisplayName("readChar() test")
    class readCharTest{

        @Test
        @DisplayName("Reading a correct value test")
         void testReadChar() {
            provideInput("A\n");
            assertEquals('A', Keyboard.readChar());
        }

        @Test
        @DisplayName("Reading the first value of a string test")
         void testReadCharString() {
            provideInput("ABCD\n");
            assertEquals('A', Keyboard.readChar());
        }

        @Test
        @DisplayName("Reading empty input test")
        void testReadCharError() {
            setPrintErrorsTrue();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out, true));
            
            provideInput("\n");

            // Check if MIN_VALUE is returned.
            assertEquals(Character.MIN_VALUE, Keyboard.readChar());

            // Check the printed error message.
            String output = out.toString();
            assertTrue(output.contains("Error reading char data, MIN_VALUE value returned."));
        }

    }
    
    @Nested
    @DisplayName("readInt() test")
    class readIntTest{

        @Test
        @DisplayName("Reading a positive number test")
         void testReadIntPositive() {
            provideInput("42\n");
            assertEquals(42, Keyboard.readInt());
        }

        @Test
        @DisplayName("Reading a negative number test")
         void testReadIntNegative() {
            provideInput("-42\n");
            assertEquals(-42, Keyboard.readInt());
        }

        @Test
        @DisplayName("Reading character test")
         void testReadIntError() {
            setPrintErrorsTrue();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out, true));

            provideInput("a\n");
            int returned_value = Keyboard.readInt();

            // Check the printed error message.
            assertTrue(out.toString().contains("Error reading int data, MIN_VALUE value returned."));
            // Check if MIN_VALUE is returned.
            assertEquals(Integer.MIN_VALUE, returned_value);
        }

    }
    
    @Nested
    @DisplayName("readLong() test")
    class readLongTest{

        @Test
        @DisplayName("Reading a positive long number test")
         void testReadLongPositive() {
            provideInput("123456789012\n");
            assertEquals(123456789012l, Keyboard.readLong());
        }

        @Test
        @DisplayName("Reading a negative long number test")
         void testReadLongNegative() {
            provideInput("-123456789012\n");
            assertEquals(-123456789012l, Keyboard.readLong());
        }

        @Test
        @DisplayName("Reading character test")
         void testReadLongError() {
            setPrintErrorsTrue();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out, true));

            provideInput("a\n");
            float returned_value = Keyboard.readFloat();

            // Check the printed error message.
            assertTrue(out.toString().contains("Error reading float data, NaN value returned."));
            // Check if NaN value is returned.
            assertEquals(Float.NaN, returned_value);
        }

    }

    @Nested
    @DisplayName("readDouble() test")
    class readDoubleTest{
        @Test
        @DisplayName("Reading a positive double number test")
        void testReadDoublePositive() {
            provideInput("2.71828\n");
            assertEquals(2.71828, Keyboard.readDouble(), 0.00001);
        }

        @Test
        @DisplayName("Reading a negative double number test")
        void testReadDoubleNegative() {
            provideInput("-2.71828\n");
            assertEquals(-2.71828, Keyboard.readDouble(), 0.00001);
        }

        @Test
        @DisplayName("Reading character test")
        void testReadDoubleError() {
            setPrintErrorsTrue();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out, true));

            provideInput("a\n");
            double returned_value = Keyboard.readDouble();

            // Check the printed error message.
            assertTrue(out.toString().contains("Error reading double data, NaN value returned."));
            // Check if NaN value is returned.
            assertEquals(Double.NaN, returned_value);
        }

    }
    
    @Test
    @DisplayName("endOfLine() test")
    void testEndOfLine() {
        provideInput("First Second\nThird");
        Keyboard.readWord(); // Reading "First".
        assertFalse(Keyboard.endOfLine());
        Keyboard.readWord(); // Reading "Second"
        assertTrue(Keyboard.endOfLine()); // Reading the end of a line.
    }
    
    @Test
    @DisplayName("errorCount() test")
    void testErrorCount() {
        Keyboard.setPrintErrors(true);
        provideInput("invalid\n");
        Keyboard.readInt();
        // Testing the incrementation of the error count after an error.
        assertEquals(1, Keyboard.getErrorCount());
        
        // Testing the reset of the error count method.
        Keyboard.resetErrorCount();
        assertEquals(0, Keyboard.getErrorCount());
    }


    @Nested
    @DisplayName("getNextToken() And NextInputToken() test")
    class getNextTokenAndNextInputTokenTest{

        private static Method getNextTokenMethod;
        private static Method getNextInputTokenMethod;
        private static Field currentTokenField;

        @BeforeAll
        // Using reflection to get the access to the private methods.
        static void getPrivateMethods() throws Exception {
            
            getNextTokenMethod = Keyboard.class.getDeclaredMethod("getNextToken", boolean.class);
            getNextInputTokenMethod = Keyboard.class.getDeclaredMethod("getNextInputToken", boolean.class);
            getNextTokenMethod.setAccessible(true);
            getNextInputTokenMethod.setAccessible(true);

            // Saving the current_token field. 
            currentTokenField = Keyboard.class.getDeclaredField("current_token");
            currentTokenField.setAccessible(true);
        }

        @Nested
        @DisplayName("getNextToken() test")
        class getNextTokenTest{
            
            @Test
            @DisplayName("Called on a string (skip = true & false) test")
            void testGetNextToken_WithCurrentTokenSkipTrueFalse() throws Exception {
                provideInput("Testing Next Token");
                assertAll(
                    () -> assertEquals("Testing", (String) getNextTokenMethod.invoke(null, true) ),
                    () -> assertEquals("Next", (String) getNextTokenMethod.invoke(null, true) ),
                    () -> assertEquals(" ", (String) getNextTokenMethod.invoke(null, false) ),
                    () -> assertEquals("Token", (String) getNextTokenMethod.invoke(null, true) )
                );
                
                assertNull(currentTokenField.get(null)); // Verifica che sia stato resettato
            }
            
            @Test
            @DisplayName("Called on a empty input test")
            void testGetNextToken_NullInput() throws Exception {
                provideInput("");

                String value = (String) getNextTokenMethod.invoke(null, true);

                // Verifying the 
                assertEquals(null, value);
                // Verifying the token has been set to null;
                assertNull(currentTokenField.get(null)); 
            }

        }
        
        @Nested
        @DisplayName("getNextInputToken() test")
        class getNextInputTokenTest{
            @Test
            @DisplayName("Called on a string (skip = true & false) test")
            void testGetNextInputToken_WithCurrentTokenSkipTrueFalse() throws Exception {
                provideInput("Testing Next Input_Token");
                assertAll(
                    () -> assertEquals("Testing", (String) getNextTokenMethod.invoke(null, true) ),
                    () -> assertEquals("Next", (String) getNextTokenMethod.invoke(null, true) ),
                    () -> assertEquals(" ", (String) getNextTokenMethod.invoke(null, false) ),
                    () -> assertEquals("Input_Token", (String) getNextTokenMethod.invoke(null, true) )
                );
                
                assertNull(currentTokenField.get(null)); // Verifica che sia stato resettato
            }

            @Test
            @DisplayName("Called on a empty input test")
            void testGetNextInputToken_NullInput() throws Exception {
                provideInput("");

                String value = (String) getNextTokenMethod.invoke(null, true);

                // Verifying the 
                assertEquals(null, value);
                // Verifying the token has been set to null;
                assertNull(currentTokenField.get(null)); 
            }
        }

    }
}