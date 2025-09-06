package data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Test ContinuousItem class")
public class ContinuousItemTest {
    
    private ContinuousItem testItem;
    private Double valueSet;
    private ContinuousAttribute attributeSet;

    @BeforeEach
    void init(){
        // Initializing a testing item.
        String attributeName = "Attribute Name";
        int testIndex = 3;
        double attributeMin = 0.0;
        double attributeMax = 3.18;
        valueSet = 5.0;
        attributeSet = new ContinuousAttribute(attributeName, testIndex, attributeMin, attributeMax);
        testItem = new ContinuousItem(attributeSet, valueSet);
    }

    @Nested
    @DisplayName("Contructor set test")
    // Verifies that the contructor sets the values proprerly.
    class constructorTest{

        @Test
        @DisplayName("Default Constructor has set the value test.")
        void constructorValueSetTest(){
            Double expectedValue = 5.0;
            assertEquals(expectedValue, testItem.getValue());
        }

        @Test
        @DisplayName("Default Constructor has initialized the Attribute set test.")
        void constructorAttributeSetTest(){
            assertEquals(attributeSet, testItem.getAttribute());
        }   

    }

    @Nested
    @DisplayName("distance() method test")
    // Verifies that the calculated distance corresponde with the one calculated by hand.
    class distanceTest{
        
        @Test
        @DisplayName("distance() called on same value test")
        // Testing the case where the Items are the same. We expect the distance to be 0.
        void distanceSameValueTest(){
            ContinuousItem item = new ContinuousItem(attributeSet,5.0);
            double expectedDistance = 0.0;
            double actualValue = testItem.distance(item);
            assertEquals(expectedDistance, actualValue);
        }

        @Test
        @DisplayName("distance() called on with different value test")
        // Testing the case where the Items are different. The distance is calculate by hand.
        void distanceDifferentValueTest(){
            ContinuousItem item = new ContinuousItem(attributeSet,3.0);
            double expectedDistance = 0.6289308176100629d; // Hand calculated value.
            double actualValue = testItem.distance(item);
            assertEquals(expectedDistance, actualValue, 0.0000001);
        }   

        @Test
        @DisplayName("distance() called on with different items test")
        // If a different item type is passed we expect a Runtime ClassCastException.
        void distanceDifferentItemTest(){
            DiscreteItem item = new DiscreteItem(
                new DiscreteAttribute("Attribute Name", 3, new String[]{"Value 1", "Value 2"}),"value");
            assertThrows(ClassCastException.class, () -> testItem.distance(item));
        }  

    }

    @Test
    @DisplayName("toString() test.")
    // Verifies that the toString return the correct string representation of the class.
    void toStringTest(){
        String expectedString = "5.0";
        assertEquals(expectedString, testItem.toString());
    }
}
