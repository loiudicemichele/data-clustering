package data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.ClassCastException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Test DiscreteItem class")
class DiscreteItemTest {

    // Attribute values to test.
    private DiscreteItem testItem;
    private String valueSet;
    private DiscreteAttribute attributeSet;

    @BeforeEach
    void init(){
        // Initializing a testing item.
        String attributeName = "Attribute Name";
        int testIndex = 3;
        String [] attributeValues = {"Value 1", "Value 2", "Value 3"};
        valueSet = "value";
        attributeSet = new DiscreteAttribute(attributeName, testIndex, attributeValues);
        testItem = new DiscreteItem(attributeSet, valueSet);
    }

    @Nested
    @DisplayName("Constructor test")
    // Verifies that the constructors sets the correct values.
    class constructorTest{
        
        @Test
        @DisplayName("Default Constructor has set the value test")
        void constructorValueSetTest(){
            String expectedValue = "value";
            assertEquals(expectedValue, testItem.getValue());
        }

        @Test
        @DisplayName("Default Constructor has initialized the Attribute set test")
        void constructorAttributeSetTest(){
            assertEquals(attributeSet, testItem.getAttribute());
        }   

    }

    @Nested
    @DisplayName("distance() method test")
    // Verifies that the calculated distance between Continuous items is correct. Compares the distance with the one calculate by hand.
    class distanceTest{
        
        @Test
        @DisplayName("distance() called on same value test")
        void distanceSameValueTest(){
            DiscreteItem item = new DiscreteItem(attributeSet,"value");
            double expectedDistance = 0.0;
            double actualValue = testItem.distance(item);
            assertEquals(expectedDistance, actualValue);
        }

        @Test
        @DisplayName("distance() called on with different value test")
        void distanceDifferentValueTest(){
            DiscreteItem item = new DiscreteItem(attributeSet,"Differentvalue");
            double expectedDistance = 1.0;
            double actualValue = testItem.distance(item);
            assertEquals(expectedDistance, actualValue);
        }   

        @Test
        @DisplayName("distance() called on with different items test")
        // If a different item is passed we expect a Runtime ClassCastException.
        void distanceDifferentItemTest(){
            ContinuousItem item = new ContinuousItem(new ContinuousAttribute("AttributeName", 0, 0.0, 3.18),3.0);
            assertThrows(ClassCastException.class, () -> testItem.distance(item));
        }  

    }

    @Test
    @DisplayName("toString() test")
    // Verifies that the toString return the correct string representation of the class.
    void toStringTest(){
        String expectedString = "value";
        assertEquals(expectedString, testItem.toString());
    }
}
