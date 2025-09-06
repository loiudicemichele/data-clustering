package data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Test DiscreteAttribute class")
class DiscreteAttributeTest {
    
    // Attribute values to test.
    private String attributeName = "Attribute Name";
    private int testIndex = 3;
    private String [] attributeValues = {"Value 1", "Value 2", "Value 3"};
    private DiscreteAttribute testAttribute;

    @BeforeEach
    //Initialization of the Attribute used for validating the tests.
    void init(){
        testAttribute = new DiscreteAttribute(attributeName, testIndex, attributeValues);
    }

    @Nested
    @DisplayName("Constructor test")
    // Verifies that the constructors sets the correct values.
    class constructorTest{
        
        @Test 
        @DisplayName("Default Constructor has initialized the Name test")
        void constructorNameSetTest(){
            assertEquals(attributeName, testAttribute.getName());
        }

        @Test
        @DisplayName("Default Constructor has initialized the Index test")
        void constructorIndexSetTest(){
            assertEquals(testIndex, testAttribute.getIndex());
        }   

        @Test
        @DisplayName("Default Constructor has initialized the value's set test")
        // Verifies that the Values have been correctly converted into the attributeSet of the Discrete Attribute.
        void constructorAttributeListSetTest(){
            Field attributeValuesField;
            try {
                attributeValuesField = DiscreteAttribute.class.getDeclaredField("values");
                attributeValuesField.setAccessible(true);
                Set<String> attributeSet = (Set<String>) attributeValuesField.get(testAttribute);
                for(int i = 0; i < attributeValues.length; i++){
                    assertTrue(attributeSet.contains(attributeValues[i]));
                }
            } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
                fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
            }
        }

    }

    @Test
    @DisplayName("toString() test")
    // Verifies that the toString return the correct string representation of the class.
    void toStringTest(){
        String expectedString = " Value 1 Value 2 Value 3";
        assertEquals(expectedString, testAttribute.toString());
    }

    @Nested
    @DisplayName("iterator() test")
    // Verifies that the iterator has all and only the values inserted.
    class iteratorTest{
        
        @Test
        @DisplayName("Returned type test")
        void iteratorTypeTest(){
            assertTrue(testAttribute.iterator() instanceof Iterator);
        }

        boolean contain(String s){
            for(int i = 0; i < attributeValues.length; i++){
                if(s.equals(attributeValues[i])) return true;
            }
            return false;
        }

        @Test
        @DisplayName("iterator contains all values test")
        void iteratorValuesTest(){
            Iterator<String> it = testAttribute.iterator();
            while(it.hasNext()){
                String s = it.next();
                assertTrue(contain(s));       
            }
        }
    }

    @Test
    @DisplayName("getNumberOfDistinctValues() test")
    // Verifies that the number of distinct values inserted correspond to the one declared.
    void getNumberOfDistinctValuesTest() {
        assertEquals(testAttribute.getNumberOfDistinctValues(), attributeValues.length);
    }

}
