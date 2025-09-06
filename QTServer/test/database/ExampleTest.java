package database;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

@DisplayName("Test Example class")
class ExampleTest {
    
    // Attribute values to test.
    private Example testExample;
    private Example testExampleDifferent;
    private List<Object> listExamplePrivate;

    @BeforeEach
    void init(){
        //Initialization of the Attribute used for validating the tests.
        testExample = new Example();
        testExampleDifferent = new Example();
        try {
            Field exampleField = Example.class.getDeclaredField("example");
            exampleField.setAccessible(true);

            listExamplePrivate = (List<Object>)exampleField.get(testExampleDifferent);
            listExamplePrivate.add(Double.valueOf(8.3));
            listExamplePrivate.add("Diff Value");

            listExamplePrivate = (List<Object>)exampleField.get(testExample);

            // Setting the items manually in order to avoid using the methods that will be tested.
            listExamplePrivate.add(Double.valueOf(7.3));
            listExamplePrivate.add("value");
            listExamplePrivate.add(Double.valueOf(3.4));
            listExamplePrivate.add(Double.valueOf(1.2));

            
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
            fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
        }
    }

    @Test
    @DisplayName("add() method test")
    // Verifying that the adding method add the elements by accessing the private field.
    void addTest(){
        testExample.add(8.2);
        //Should find the value at the last position in the List
        assertEquals(listExamplePrivate.getLast(), 8.2);

        // The same should be true for String values and all the other types.
        testExample.add("ValueTest");
        //Should find the value at the last position in the List
        assertEquals(listExamplePrivate.getLast(), "ValueTest");
    }

    @Nested
    @DisplayName("get() method test")
    // Verifying that the get methos returns the actual value in the private fiels at the specified index.
    class getTest{

        @Test
        @DisplayName("get() called in an in range value test")
        void getInValuesRangeTest(){
            Object actualValue = testExample.get(2);
            double expectedValue = 3.4;
            assertEquals(actualValue, expectedValue);   
        }

        @Test
        @DisplayName("get() called in an out of range value test")
        void getOutOfValuesRangeTest(){
            assertThrows(IndexOutOfBoundsException.class ,() -> testExample.get(4));
            
        }

    }

    @Nested
    @DisplayName("compareTo() method test")
    // Verifying the compare method by comparing two equal and different Examples.
    class compareToTest{

        @Test
        @DisplayName("compareTo() Example1 greater than Example2 test")
        void compareToEqualExamplesTest(){
            assertEquals(0, testExample.compareTo(testExample));  
        }

        @Test
        @DisplayName("compareTo() Example2 greater than Example1 test")
        void compareTo_TestGrater_Test(){
            assertEquals(1, testExample.compareTo(testExampleDifferent));  
        }

        @Test
        @DisplayName("compareTo() Example1 equal to Example2 test")
        void compareTo_TestLess_Test(){
            assertEquals(-1, testExampleDifferent.compareTo(testExample));  
        }

    }

    @Test
    @DisplayName("toString() method test")
    // Verifies that the toString return the correct string representation of the class.
    void toStringTest(){
        String expectedValue = "7.3 value 3.4 1.2 ";
        assertEquals(expectedValue, testExample.toString());
    }

}
