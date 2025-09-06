package data;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.lang.ArrayIndexOutOfBoundsException;

import static org.junit.Assert.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

@DisplayName("Test Tuple class")
class TupleTest {
    
    private Tuple testTuple;
    private Tuple testTupleDiff1;
    private Tuple testTupleDiff2;
    private Item[] tuplePrivateArray;
    private Item itemGetTest;

    @BeforeEach
    void init(){

        // Defining a test Tuple.
        testTuple = new Tuple(4);

        // Defining items for the testTuple & testTupleDiff1
        Item item1 = new ContinuousItem(new ContinuousAttribute("CAttribute 1", 0, 0.0, 3.18),5.0);
        Item item2 = new DiscreteItem(new DiscreteAttribute("Attribute Name", 3, new String[]{"Value 1", "Value 2"}),"value");
        Item item3 = new ContinuousItem(new ContinuousAttribute("CAttribute 2", 0, 2.0, 4.18),3.0);
        itemGetTest = item2;

        testTupleDiff1 = new Tuple(3);
        testTupleDiff2 = new Tuple(3);

        // Defining other items for the testTupleDiff2
        Item item4 = new ContinuousItem(new ContinuousAttribute("CAttribute 1", 0, 0.0, 3.18),3.0);
        Item item5 = new DiscreteItem(new DiscreteAttribute("Attribute Name", 3, new String[]{"Value 1", "Value 2"}),"value2");
        Item item6 = new ContinuousItem(new ContinuousAttribute("CAttribute 2", 0, 2.0, 4.18),3.0);

        Field tupleArrField;
        try {
            tupleArrField = Tuple.class.getDeclaredField("tuple");
            tupleArrField.setAccessible(true);
            Item[] arr = (Item[]) tupleArrField.get(testTuple);
            // Setting the items manually in order to avoid using the methods that will be tested.
            arr[0] = item1;
            arr[1] = item2;
            arr[2] = item3;
            tuplePrivateArray = arr;

            arr = (Item[]) tupleArrField.get(testTupleDiff1);
            arr[0] = item1;
            arr[1] = item2;
            arr[2] = item3;

            arr = (Item[]) tupleArrField.get(testTupleDiff2);
            arr[0] = item4;
            arr[1] = item5;
            arr[2] = item6;
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
            fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
        }
    }

    @Nested
    @DisplayName("add() method test")
    // Verifing the add method by checking the arrays private field after the insertion.
    class addTest{
        
        @Test
        @DisplayName("add() called on an invalid position test")
        // Adding an item in an invalid position.
        void addOutOfBoundTest(){
            Item item4 = new ContinuousItem(new ContinuousAttribute("CAttribute 4", 0, 2.0, 4.18),7.0);
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> testTuple.add(item4, 4));
        }

        @Test
        @DisplayName("add() called on an empty position test")
        // Adding an item in an empty position.
        void addEmptyPositionTest(){
            Item item4 = new ContinuousItem(new ContinuousAttribute("CAttribute 4", 0, 2.0, 4.18),7.0);
            testTuple.add(item4, 3);
            assertEquals(item4,tuplePrivateArray[3]);
        }

        @Test
        @DisplayName("add() called on a filled position test")
        // Adding an item in a position already filled.
        void addNotEmptyPositionTest(){
            Item item4 = new ContinuousItem(new ContinuousAttribute("CAttribute 4", 0, 2.0, 4.18),7.0);
            testTuple.add(item4, 2);
            // Value should be replaced.
            assertEquals(item4,tuplePrivateArray[2]);
        }

    }

    @Nested
    @DisplayName("get() method test")
    // Verifing the get method by checking the actual field and the returned values.
    class getTest{
        
        @Test
        @DisplayName("get() called on an invalid position test")
        void addOutOfBoundTest(){
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> testTuple.get(4));
        }

        @Test
        @DisplayName("get() called on an empty position test")
        // Expecting null when accessing an empty position.
        void addEmptyPositionTest(){
            assertEquals(null,testTuple.get(3));
        }

        @Test
        @DisplayName("get() called on a valid position test")
        void addNotEmptyPositionTest(){
            assertEquals(itemGetTest,tuplePrivateArray[1]);
        }

    }

    @Nested
    @DisplayName("getLength() method test")
    // Verifing that the declared length of the tuple costructed is the one returned by the method.
    class getLengthTest{
        @Test
        // Expecting the declared size.
        @DisplayName("getLength() called on the actual size test")
        void actualArraySizeTest(){
            assertEquals(4,testTuple.getLength());
        }

        @Test
        @DisplayName("getLength() called on different size test")
        // Expecting the declared size, Shouldn't be equal otherwise.
        void numberOfElementsSizeTest(){
            int actualElementsInside = 3;
            assertNotEquals(actualElementsInside,testTuple.getLength());
        }
    }
    
    @Nested
    @DisplayName("getDistance() method test")
    // Verifing distance calculated between two tuples is the correct. The expected value is calculated by hand.
    class getDistanceTest{
        
        @Test
        @DisplayName("Called on different sized tuples test")
        void differentSizedTupleTest(){
            assertEquals(-1, testTuple.getDistance(testTupleDiff1));    
        }

        @Test
        @DisplayName("Called on same sized tuples test")
        void sameDistanceDifferentValuesTest(){
            double actualValue = testTupleDiff1.getDistance(testTupleDiff2);
            double expectedValue = 1.6289308176100628;
            assertEquals(expectedValue, actualValue);    
        }

        @Test
        @DisplayName("Called on same tuple test")
        void sameDistanceSameValuesTest(){
            double actualValue = testTupleDiff1.getDistance(testTupleDiff1);
            double expectedValue = 0.0;
            assertEquals(expectedValue, actualValue);    
        }

    }

    @Test
    @DisplayName("toString() method test.")
    // Verifies that the toString return the correct string representation of the class.
    void toStringTest(){
        String expectedValue = "5.0 value 3.0 null ";
        String actualValue = testTuple.toString();
        assertEquals(expectedValue, actualValue);
    }

    @Nested
    @DisplayName("avgDistance() method test.")
    // Verifing average distance calculated between a tuples and a set of clustered data data. The expected value is calculated by hand.
    class avgDistanceTest{
        
        DataObjectTest data = new DataObjectTest();

        @Test
        @DisplayName("Called on same sized tuples test")
        void calculateAvgDistanceSameSizeTest(){
            Set<Integer> clusteredTuple = new HashSet<Integer>();
            clusteredTuple.add(0);clusteredTuple.add(1);clusteredTuple.add(2);
            // Both Tuples in data and testTupleDiff1 have length = 3;
            Double expectedValue = testTupleDiff1.avgDistance(data.testData, clusteredTuple);
            assertEquals(2.845278751466544, expectedValue);    
        }

        @Test
        @DisplayName("Called on different sized tuples test")
        void calculateAvgDistanceDifferentSizeTest(){
            Set<Integer> clusteredTuple = new HashSet<Integer>();
            clusteredTuple.add(0);clusteredTuple.add(1);clusteredTuple.add(2);
            // Tuples in data have length = 3; testTuple istead has 4.
            Double expectedValue = testTuple.avgDistance(data.testData, clusteredTuple);
            assertEquals(-1, expectedValue);    
        }


    }

}
