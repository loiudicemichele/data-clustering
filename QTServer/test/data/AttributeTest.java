package data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Test Attribute class")
class AttributeTest {

    // Attrivute to test.
    private String attributeName = "Attribute Name";
    private int testIndex = 3;

    // Testing the istantiation with both concrete subclasses.
    private Attribute testAttributeContinuous;
    private Attribute testAttributeDiscrete;


    @BeforeEach
    void init(){
        // Initializing two attribute, one for each possibile subclass.
        testAttributeContinuous = new ContinuousAttribute(attributeName, testIndex, 0.0, 3.18);
        testAttributeDiscrete = new DiscreteAttribute(attributeName, testIndex, new String[]{"Value 1", "Value 2", "Value 3"});
    }

    @Nested
    @DisplayName("Constructor test")
    // Verifies that the contructors sets the correct name.
    class constructorTest{
        
        @Test
        @DisplayName("Default Constructor has set the name test")
        void constructorNameSetTest(){
            assertEquals(attributeName, testAttributeContinuous.getName());
            assertEquals(attributeName, testAttributeDiscrete.getName());
        }

        @Test
        @DisplayName("Default Constructor has set the index test")
        void constructorIndexSetTest(){
            assertEquals(testIndex, testAttributeContinuous.getIndex());
            assertEquals(testIndex, testAttributeDiscrete.getIndex());
        }
    }

    @Nested
    @DisplayName("toString() test")
    // Verifies that the toString return the correct string representation of the class.
    class toStringTest{
        @Test
        @DisplayName("toString() DiscreteAttribute overloading test")
        void toStringDiscreteOverloadTest(){
            String expectedString = " Value 1 Value 2 Value 3";
            assertEquals(expectedString, testAttributeDiscrete.toString());
        }

        @Test
        @DisplayName("toString() ContinuousAttribute overloading test")
        void toStringContinuousOverloadTest(){
            String expectedString = "Attribute Name\nMin: 0.0\nMax: 3.18";
            assertEquals(expectedString, testAttributeContinuous.toString());
        }
    }
}
