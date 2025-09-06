package data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Test ContinuousAttribute class")
class ContinuousAttributeTest {

    // Attribute values to test.
    private String attributeName = "Attribute Name";
    private int testIndex = 3;
    private double min;
    private double max;
    private ContinuousAttribute testAttribute;

    @BeforeEach
    void init(){
        // Initializing values by hand.
        min = 0.0;
        max = 3.18;
        testAttribute = new ContinuousAttribute(attributeName, testIndex, min, max);
    }

    @Nested
    @DisplayName("Constructor test")
    // Verifies that the contructor sets the values proprerly.
    class constructorTest{
        
        @Test
        @DisplayName("Default Constructor has set the name test")
        void constructorNameSetTest(){
            assertEquals(attributeName, testAttribute.getName());
        }

        @Test
        @DisplayName("Default Constructor has set the index test")
        void constructorIndexSetTest(){
            assertEquals(testIndex, testAttribute.getIndex());
        }   

        @Test
        @DisplayName("Default Constructor has set the min value test")
        // Verifies that the contructor sets the values proprerly.
        void constructorMinSetTest(){
            Field minField;
            try {
                minField = ContinuousAttribute.class.getDeclaredField("min");
                minField.setAccessible(true);
                double minTest = (double) minField.get(testAttribute);
                assertEquals(min,minTest);
            } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
                fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
            }
            assertEquals(testIndex, testAttribute.getIndex());
        } 

        @Test
        @DisplayName("Default Constructor has set the max value test")
        void constructorMaxSetTest(){
            Field maxField;
            try {
                maxField = ContinuousAttribute.class.getDeclaredField("max");
                maxField.setAccessible(true);
                double maxTest = (double) maxField.get(testAttribute);
                assertEquals(max, maxTest);
            } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
                fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
            }
            assertEquals(testIndex, testAttribute.getIndex());
        } 

    }

    @Test
    @DisplayName("toString() test")
    // Verifies that the toString return the correct string representation of the class.
    void toStringTest(){
        String expectedString = "Attribute Name\nMin: 0.0\nMax: 3.18";
        assertEquals(expectedString, testAttribute.toString());
    }

    @Nested
    @DisplayName("getScaledValue() test")
    // Verifies that the calculated Scaled Value corresponde with the one calculated by hand.
    class getScaledValueTest{

        @Test
        @DisplayName("Calculated on test value test")
        void getScaledValueNotZero(){
            double valueTest = 4;
            double expectedValue = 1.2578616352201257861635d;
            assertEquals(expectedValue, testAttribute.getScaledValue(valueTest));
        }
        
        @Test
        @DisplayName("Calculated on 0 value test")
        void getScaledValueZero(){
            double valueTest = 0;
            double expectedValue = 0d;
            assertEquals(expectedValue, testAttribute.getScaledValue(valueTest));
        }

    }
    
}
