package mining;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import data.DataObjectTest;

import org.junit.jupiter.api.Nested;

@DisplayName("Test ClusterSet class")
class ClusterSetTest {
    
    private ClusterSet testClusterSet;
    private ClusterSetObjectTest obj;

    @BeforeEach
    void init(){
        obj = new ClusterSetObjectTest();
        testClusterSet = obj.testClusterSet;
    }

    @Test
    @DisplayName("add() test")
    // Verifies that the cluster is correctly added to the ClusterSet.
    void addTest(){
        testClusterSet.add(obj.c2);
        // Accessing the C attribute to check the correct insertion.
        boolean found = false;
        for(Cluster c : obj.CSetCluster){
            if (c.equals(obj.c2)) found = true;
        }
        assertTrue(found);
    }

    @Nested
    @DisplayName("toString() test")
    // Verifies that the toString return the correct string representation of the class.
    class toStringTest{

        @BeforeEach
        void init(){
            obj.CSetCluster.add(obj.c2);
        }

        @Test
        @DisplayName("Calling native toString test")
        void toStringWithoutParameterTest(){
            String actualValue = testClusterSet.toString();
            // Expecting the centroid to be printed.
            String expectedValue =  "0.0 Value1 0.3 \n" + "0.0 Value1 2.3 \n";
            assertEquals(actualValue, expectedValue);
        }

        @Test
        @DisplayName("Calling overloaded toString with Data input test.")
        void toStringWithParameterTest(){
            DataObjectTest testObj = new DataObjectTest();
            String actualValue = testClusterSet.toString(testObj.testData);
            // Expecting the right format for the clustered used for testing.
            String expectedValue = "0.0 Value1 0.3 \n" +
                                    "0.0 Value1 0.3 0.0\n" +
                                    "0.0-0.0 Value1 2.3 \n" +
                                    "0.0 Value1 2.3 0.0\n" +
                                    "3.18 Value2 1.7 2.15625\n" + "1.078125-";
            assertEquals(actualValue, expectedValue);
        }

        @Test
        @DisplayName("Calling native toString on an empty dataset test")
        void toStringEmptyClusterSetWithoutParamsTest(){
            String actualValue = obj.testEmptyClusterSet.toString();
            // Expecting the right format for the clustered used for testing.
            String expectedValue = "";
            assertEquals(actualValue, expectedValue);
        }

        @Test
        @DisplayName("Calling overloaded toString on an empty dataset test")
        void toStringEmptyClusterWithParamsSetTest(){
            DataObjectTest testObj = new DataObjectTest();
            String actualValue = obj.testEmptyClusterSet.toString(testObj.testData);
            // Expecting the right format for the clustered used for testing.
            String expectedValue = "";
            assertEquals(actualValue, expectedValue);
        }
        
    }

    @Nested
    @DisplayName("iterator() method test")
    class iteratorTest{

        @Test
        @DisplayName("Calling iterator() on a populated cluster test")
        // The iterator of Cluster and clusteredData must iterate the same way.
        void iteratorClusterSetWithDataTest(){
            Iterator<Cluster> testIter = testClusterSet.iterator();
            Iterator<Cluster> testIter2 = obj.CSetCluster.iterator();
            while(testIter.hasNext()){
                assertEquals(testIter.next(), testIter2.next());
            }
        }

        @Test
        @DisplayName("Calling iterator() on an empty cluster test")
        // The iterator souldn't have elements to iterate on.
        void iteratorClusterSetWithEmptyDataTest(){
            Iterator<Cluster> testIter = obj.testEmptyClusterSet.iterator();
            assertFalse(testIter.hasNext());
        }

    }
    
}
