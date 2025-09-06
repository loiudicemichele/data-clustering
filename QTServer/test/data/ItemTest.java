package data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Test Item class")
class ItemTest {
    
    // Attribute values to test.
    private ContinuousItem testItemContinuous;
    private DiscreteItem testItemDiscrete;

    private ContinuousAttribute testContinuousAttribute;
    private DiscreteAttribute testDiscreteAttribute;

    @BeforeEach
    void init(){
        // Initializing a testing item.
        testContinuousAttribute = new ContinuousAttribute("Attribute Name", 0, 0.0, 3.18);
        testDiscreteAttribute = new DiscreteAttribute("Attribute Name", 3, new String[]{"Value 1", "Value 2"});
        testItemContinuous = new ContinuousItem(testContinuousAttribute,5.0);
        testItemDiscrete = new DiscreteItem(testDiscreteAttribute,"value");
    }

    @Nested
    @DisplayName("Constructor set test")
    // Verifies that the constructors sets the correct values.
    class constructorTest{

        @Test
        @DisplayName("Attribute set test")
        void constructorAttributeSetTest(){
            assertEquals(testContinuousAttribute, testItemContinuous.getAttribute());
            assertEquals(testDiscreteAttribute, testItemDiscrete.getAttribute());
        }

        @Test
        @DisplayName("Value set test")
        void constructorValueSetTest(){
            assertEquals(5.0, testItemContinuous.getValue());
            assertEquals("value", testItemDiscrete.getValue());
        }
    }

    @Nested
    @DisplayName("toString() method test")
    // Verifies that the toString return the correct string representation of the class.
    class toStringTest{

        @Test
        @DisplayName("toString() on ContinuousItem sub-istance test")
        void toStringContinuousItemTest(){
            String expectedString = "5.0";
            assertEquals(expectedString, testItemContinuous.toString());
        }

        @Test
        @DisplayName("toString() on DiscreteItem sub-istance test")
        void toStringDiscreteItemTest(){
            String expectedString = "value";
            assertEquals(expectedString, testItemDiscrete.toString());
        }

    }

    @Nested
    @DisplayName("distance() method test")
    // Verifies that the calculated distance corresponde with the one calculated by hand.
    class distanceTest{

        @Test
        @DisplayName("distance() called on ContinuousItem sub-istance with same value test")
        // Case where the items have the same value. The distance expected is 0.
        void distanceContinuousItemSameValueTest(){
            // Verifying the distance() method called is the one in ContinuousItem class.
            ContinuousItem item = new ContinuousItem(testContinuousAttribute,5.0);
            double expectedDistance = 0.0;
            double actualValue = testItemContinuous.distance(item);
            assertEquals(expectedDistance, actualValue);
        }

        @Test
        @DisplayName("distance() called on ContinuousItem sub-istance with different value test")
        // Case where the items have different values. The expected distance is calculated by hand.
        void distanceContinuousItemDifferentValueTest(){
            ContinuousItem item = new ContinuousItem(testContinuousAttribute,3.0);
            double expectedDistance = 0.6289308176100629d; // Hand calculated value.
            double actualValue = testItemContinuous.distance(item);
            assertEquals(expectedDistance, actualValue);
        }

        @Test
        @DisplayName("distance() called on DiscreteItem sub-istance with same value test")
        // Case where the items have the same value. The distance expected is 0.
        void distanceDiscreteItemSameValueTest(){
            // Verifying the distance() method called is the one in DiscreteItem class.
            DiscreteItem item = new DiscreteItem(testDiscreteAttribute,"value");
            double expectedDistance = 0.0;
            double actualValue = testItemDiscrete.distance(item);
            assertEquals(expectedDistance, actualValue);
        }

        @Test
        @DisplayName("distance() called on DiscreteItem sub-istance with different value test")
        // Case where the items have different values. The expected distance is calculated by hand.
        void distanceDiscreteItemDifferentValueTest(){
            DiscreteItem item = new DiscreteItem(testDiscreteAttribute,"Differentvalue");
            double expectedDistance = 1.0;
            double actualValue = testItemDiscrete.distance(item);
            assertEquals(expectedDistance, actualValue);
        } 

        @Test
        @DisplayName("distance() called on different items test")
        // If a different item is passed we expect a Runtime ClassCastException.
        void distanceDifferentItemsClassesTest(){
            assertThrows(ClassCastException.class, () -> testItemContinuous.distance(testItemDiscrete));
            assertThrows(ClassCastException.class, () -> testItemDiscrete.distance(testItemContinuous));
        }  

    }

}
