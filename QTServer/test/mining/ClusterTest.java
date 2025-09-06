package mining;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.Assert.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import data.DataObjectTest;
import data.Tuple;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Test Cluster class")
class ClusterTest {
    
    // Object used to test verify.
    private DataObjectTest obj = new DataObjectTest();
    private Cluster testCluster;
    private Set<Integer> clusteredData;
    private Cluster testEmptyCluster;

    @BeforeEach
    // Initializing the Centroid passing the tuple test object.
    void init(){
        testCluster = new Cluster(obj.centroidTuple);
        testEmptyCluster = new Cluster(obj.centroidTuple);
        // Using reflection to access the clusteredData set to test the value in it.
        Field clusteredDataField;
        try {
            clusteredDataField = Cluster.class.getDeclaredField("clusteredData");
            clusteredDataField.setAccessible(true);
            this.clusteredData = (Set<Integer>)clusteredDataField.get(testCluster);
            // Adding testing values.
            this.clusteredData.add(0); this.clusteredData.add(1); this.clusteredData.add(2);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
            fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
        }

    }

    @Test
    @DisplayName("Constructor sets the centroid test")
    // Verifies that the constructor correctly assign data.
    void constructorSetTupleTest(){
        // Using reflection to access the private field and reading it.
        Field centroidField;
        try {
            centroidField = Cluster.class.getDeclaredField("centroid");
            centroidField.setAccessible(true);
            Tuple t = (Tuple)centroidField.get(testCluster);
            assertEquals(obj.centroidTuple, t);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
            fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
        }
    }

    @Test
    @DisplayName("get() method test")
    void getCentroidTest(){
        assertEquals(obj.centroidTuple, testCluster.getCentroid());
    }

    @Nested
    @DisplayName("add() method test")
    // Verifies that the data are correctly added to the clusteredData set.
    class addDataTest{

        @Test
        @DisplayName("Adding a data test")
        void verifyAfterAddingDataTest(){
            Integer value = 7;
            testCluster.addData(value);
            assertTrue(clusteredData.contains(value));
            
        }

        @Test
        @DisplayName("Data mustn't be present before test")
        void verifyBeforeAddingDataTest(){
            Integer value = 7;
            assertFalse(clusteredData.contains(value));
        }

    }

    @Nested
    @DisplayName("contain() method test")
    // Testing the contain method.
    class containTest{

        @Test
        @DisplayName("Calling contain() on existing data test")
        // Verifies that if the data exists contain() will return true.
        void containCalledOnExistingDataTest(){
            assertTrue(testCluster.contain(0));
        }

        @Test
        @DisplayName("Calling contain() on NON existing data test")
        // Verifies that if the data does not exists contain() will return false.
        void containCalledOnNonExistingDataTest(){
            assertFalse(testCluster.contain(4));
        }

    }

    @Test
    @DisplayName("getSize() method test")
    // Verifies that the clusteredData size corresponts to the number of tuple inserted.
    void getSizeTest(){
        assertEquals(3,testCluster.getSize());
    }

    @Nested
    @DisplayName("remove() method test")
    // Verifies that a value can be correctly removed from the clusteredData set.
    class removeTupleTest{
        
        @Test
        @DisplayName("Calling remove() on an existing data test")
        void removingAnExistingDataTest(){
            Set<Integer> beforeDeletion = new HashSet<Integer>(clusteredData);
            testCluster.removeTuple(1);
            // We expect the data to be removed and the clusteredData set to be changed.
            assertFalse(clusteredData.contains(1));
            assertNotEquals(beforeDeletion, clusteredData);
        }

        @Test
        @DisplayName("Calling remove() on a NON existing data test")
        void removingANotExistingDataTest(){
            Set<Integer> beforeDeletion = new HashSet<Integer>(clusteredData);
            testCluster.removeTuple(5);
            // We expect the clusteredData to remain the same.
            assertEquals(beforeDeletion, clusteredData);
        }

    }

    @Nested
    @DisplayName("toString() method test.")
    // Verifies that the toString return the correct string representation of the class.
    class toStringTest{

        @Test
        @DisplayName("Calling native toString test")
        void toStringWithoutParameterTest(){
            String actualValue = testCluster.toString();
            // Expecting the centroid to be printed.
            String expectedValue = "Centroid = ( 0.0 Value1 2.3 )" ;
            assertEquals(actualValue, expectedValue);
        }

        @Test
        @DisplayName("Calling overloaded toString with Data input test.")
        void toStringWithParameterTest(){
            String actualValue = testCluster.toString(obj.testData);
            // Expecting the centroid and the examples with their respective distance from the centroid to be printed.
            String expectedValue = "0.0 Value1 2.3 \n" + 
                                    "0.0 Value1 2.3 0.0\n" + "3.18 Value2 1.7 2.15625\n" +
                                    "0.0 Value1 0.3 0.5208333333333333\n" + "0.892361111111111";
            assertEquals(actualValue, expectedValue);
        }

    }

    @Nested
    @DisplayName("iterator() method test")
    // Verifies that the elements of the iterator correspod to the clustered elements.
    class iteratorTest{
    
        @Test
        @DisplayName("Calling iterator() on a populated cluster test")
        // The iterator of Cluster and clusteredData must iterate the same way.
        void iteratorClusterWithDataTest(){
            Iterator<Integer> testIter = testCluster.iterator();
            Iterator<Integer> testIter2 = clusteredData.iterator();
            while(testIter.hasNext()){
                assertEquals(testIter.next(), testIter2.next());
            }
        }

        @Test
        @DisplayName("Calling iterator() on an empty cluster test")
        // The iterator souldn't have elements to iterate on.
        void iteratorClusterWithOutDataTest(){
            Iterator<Integer> testIter = testEmptyCluster.iterator();
            assertFalse(testIter.hasNext());
        }

    }

    @Nested
    @DisplayName("compareTo() method test")
    // Verifies that the compare to work as intended by the specification.
    class testCompareTo{

        @Test
        @DisplayName("compareTo() Cluster1 greater than Cluster2 test")
        void firstGreaterThatSecondTest(){
            assertEquals(1, testCluster.compareTo(testEmptyCluster));
        }

        @Test
        @DisplayName("compareTo() Cluster2 greater than Cluster1 test")
        void secondGreaterThatFirstTest(){
            assertEquals(-1, testEmptyCluster.compareTo(testCluster));
        }

        @Test
        /**
         * The specification says that the first must be greater even if they are equal!
         */
        @DisplayName("compareTo() Cluster1 equal to Cluster2 test")
        void EqualSizedClusterTest(){
            assertEquals(1, testCluster.compareTo(testCluster));
        }

    }



}
