package mining;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import data.Data;
import data.DataObjectTest;
import data.Tuple;

@DisplayName("Test QTMiner class")
class QTMinerTest {

    private QTMiner testQT;
    private QTMiner testNegRadiusQT;
    private DataObjectTest dataTestObj;
    private Set<Cluster> CList;


    @BeforeEach
    // Default initializazion before each test.
    void init(){
        // Initializing QTMiner object to test.
        testQT = new QTMiner(1.0);
        testNegRadiusQT = new QTMiner(-1);
        dataTestObj = new DataObjectTest();
        // Getting the cluster fild to verify the QTMiner add method.
        try {
            Field clusterSetField = QTMiner.class.getDeclaredField("C");
            clusterSetField.setAccessible(true);
            ClusterSet C = (ClusterSet) clusterSetField.get(testQT);

            Field clusterListField = ClusterSet.class.getDeclaredField("C");
            clusterListField.setAccessible(true);
            CList = (Set<Cluster>)clusterListField.get(C);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
            fail("Specified method not found, couldn't run the test!" + e.getMessage());
        }
    }

    @Nested
    @DisplayName("Default Constructor test")
    // Testing the constructor initialization.
    class constructorTest{
        
        @Test
        @DisplayName("Default Constructor has set the radius test")
        void constructorSetRadius(){
            Field radiusField;
            try {
                radiusField = QTMiner.class.getDeclaredField("radius");
            
                radiusField.setAccessible(true);
                double radius = (double) radiusField.get(testQT);
                assertEquals(radius, 1.0);
            } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
                fail("Specified method not found, couldn't run the test!");
            }
        }

        @Test
        @DisplayName("Default Constructor has initialized cluster set test")
        void constructorSetClusterSetRadius(){
            assertEquals(0,CList.size());
        }

    }

    @Nested
    @DisplayName("get() method test.")
    // Verifying that the get method return a consistent cluster set. 
    class getTest{
        
        boolean isEmptyClusterSet(ClusterSet c){
            try {
                Field clusterListField = ClusterSet.class.getDeclaredField("C");
                clusterListField.setAccessible(true);
                CList = (Set<Cluster>)clusterListField.get(c);
                return CList.size() == 0;
            } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
                fail("Specified method not found, couldn't run the test!" + e.getMessage());
                return false;
            }
        }

        @Test
        @DisplayName("Calling get() before clustering test.")
        void getBeforeClustering(){
            assertTrue(isEmptyClusterSet(testQT.getC()));
        }

        @Test
        @DisplayName("Calling after clustering test.")
        void getAfterClustering(){
            try {
                testQT.compute(dataTestObj.testData);
                assertFalse(isEmptyClusterSet(testQT.getC()));
            } catch (ClusteringRadiusException e) {
                fail("Failed Test: " + e.getMessage());
            }
            
        }

    }

    @Nested
    @DisplayName("compute() method test.")
    // Verifying all the possibile cases when computing the QTMiner.
    class computeTest{

        @Test
        @DisplayName("Calling compute on an empty dataset test.")
        void computeEmptyDatasetTest(){
            try {
                int tupleClustered = testQT.compute(dataTestObj.emptyTestData);
                assertEquals(0, tupleClustered);
            } catch (ClusteringRadiusException e) {
                fail("ClusteringRadiusException thrown, couldn't run the test!" + e.getMessage());
            }
            
        }

        @Test
        @DisplayName("Calling compute with radius test.")
        void computeNegativeRadiusTest(){
            assertThrows(ClusteringRadiusException.class, () -> testNegRadiusQT.compute(dataTestObj.testData) );
        }

        @Test
        @DisplayName("Calling compute with a large radius test.")
        void computeAllTuplesInOneClusterTest(){
            assertThrows(ClusteringRadiusException.class, () -> new QTMiner(3.0).compute(dataTestObj.testData) );
        }

    }

    @Nested
    @DisplayName("buildCandidateCluster() method test.")
    class buildCandidateClusterTest{

        Method buildCandidateCluster;

        @BeforeEach
        void init(){
            try{
                buildCandidateCluster = QTMiner.class.getDeclaredMethod("buildCanditateCluster", Data.class, boolean[].class);
                buildCandidateCluster.setAccessible(true);
            } catch (NoSuchMethodException | IllegalArgumentException e) {
                fail("Specified method not found, couldn't run the test!");
            }
            
        }
        
        @Test
        @DisplayName("All the tuples in one cluster test.")
        // Testing the algorithm when only 1 tuple can be clustered
        void oneTupleToCluster(){
            // Only one tuples can be clustered.
            boolean [] isClustered = {false,true,true};
            
            Cluster c = null;
            try {
                c = (Cluster)buildCandidateCluster.invoke(testQT, dataTestObj.testData, isClustered);
            } catch (IllegalAccessException | InvocationTargetException e) {
                fail("Specified method not found, couldn't run the test!\n" + e.getMessage());
            }

            // We expect to get the only tuple that is not clustered.

            // These tuple should be the same, so their distance shoulde be 0!
            for(int i = 0; i < dataTestObj.centroidTuple.getLength(); i++){
                assertEquals(0.0,dataTestObj.centroidTuple.getDistance(c.getCentroid()));
            }
            

        }

        @Test
        @DisplayName("Getting the bigger cluster test.")
        // Testing the algorithm when no tuple has been clustered.
        void biggerClusterTest(){
            boolean [] isClustered = {false,false,false};
            
            Cluster c = null;
            try {
                c = (Cluster)buildCandidateCluster.invoke(testQT, dataTestObj.testData, isClustered);
            } catch (IllegalAccessException | InvocationTargetException e) {
                fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
            }

            // We expect to get the bigger cluster. In this case the size must be 2.
            assertEquals(2, c.getSize());

            // We expect the first and third tuple to be clustered.
            assertTrue(c.contain(0));
            assertTrue(c.contain(2));

            // The second tuple has a distance greater that the radius. Therefore is not in the calculated cluster.
            assertTrue(dataTestObj.centroidTuple.getDistance(dataTestObj.testData.getItemSet(1)) > 1.0);

        }

        @Test
        @DisplayName("Calling the method with a negative radius test.")
        // Verifying that the invocation on a negative tuple result in a null cluster from buildCandidateCluster.
        void negativeRadiusTest(){
            // Only one tuples can be clustered.
            boolean [] isClustered = {false,true,true};
            
            try {
                Cluster c = (Cluster)buildCandidateCluster.invoke(testNegRadiusQT, dataTestObj.testData, isClustered);
                assertNull(c);
            } catch (IllegalAccessException | InvocationTargetException e) {
                fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
            }
        }

    }

    @Nested
    @DisplayName("createClusterOfATuple() method test.")
    // Verifies that the method creates a clustered centered in the specified tuple.
    class createClusterOfATupleTest{

        Method createClusterOfATuple;

        @BeforeEach
        void init(){
            try{
                createClusterOfATuple = QTMiner.class.getDeclaredMethod("createClusterOfATuple", Tuple.class, Data.class, boolean[].class);
                createClusterOfATuple.setAccessible(true);
            } catch (NoSuchMethodException | IllegalArgumentException e) {
                fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
            }
            
        }
        
        @Test
        @DisplayName("Clustering a single tuple test.")
        // Testing the algorithm when only the centroid belong to the cluster.
        void oneTupleCluster(){
            // Only one tuples can be clustered, which is the centroid itself.
            boolean [] isClustered = {false,true,true};
            
            Cluster c = null;
            try {
                c = (Cluster)createClusterOfATuple.invoke(testQT, dataTestObj.centroidTuple, dataTestObj.testData, isClustered);
            } catch (IllegalAccessException | InvocationTargetException e) {
                fail("Specified method not found, couldn't run the test!\n" + e.getMessage());
            }

            // We expect to have 1 tuple in the cluster.
            assertEquals(1, c.getSize());
            // These tuple should be the same, so their distance shoulde be 0!
            for(int i = 0; i < dataTestObj.centroidTuple.getLength(); i++){
                assertEquals(0.0,dataTestObj.centroidTuple.getDistance(c.getCentroid()));
            }
            

        }

        @Test
        @DisplayName("Clustering a tuple test.")
        void clusterOfATupleTest(){
            boolean [] isClustered = {false,false,false};
            
            Cluster c = null;
            Tuple centroidTest = null;
            try {
                centroidTest = dataTestObj.testData.getItemSet(1);
                c = (Cluster)createClusterOfATuple.invoke(testQT, centroidTest, dataTestObj.testData, isClustered);
            } catch (IllegalAccessException | InvocationTargetException e) {
                fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
            }

            // We expect to get a cluster with 1 tuple only, which is the centroid.
            // The reason is that the other tuples aren't within the radius.
            assertEquals(1, c.getSize());

            // We expect the first and third tuple to have a distance greater than the radius compared with the centroid.
            assertTrue(centroidTest.getDistance(dataTestObj.testData.getItemSet(0)) > 1.0);
            assertTrue(centroidTest.getDistance(dataTestObj.testData.getItemSet(2)) > 1.0);
        }

        @Test
        @DisplayName("Clustering with negative radius test.")
        // Verifying that the invocation on a negative tuple result in a null cluster from createClusterOfATuple.
        void negativeRadiusTest(){
            // Only one tuples can be clustered.
            boolean [] isClustered = {false,false,false};
            Tuple centroidTest = null;
            try {
                centroidTest = dataTestObj.testData.getItemSet(1);
                Cluster c = (Cluster)createClusterOfATuple.invoke(testNegRadiusQT, centroidTest, dataTestObj.testData, isClustered);
                // Since the radius is negative, even the centroid itself won't be clustered.
                assertNull(c);
            } catch (IllegalAccessException | InvocationTargetException e) {
                fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
            }
        }

    }

    @Nested
    @DisplayName("Calling toString() test.")
    class toStringTest{
        
        @Test
        @DisplayName("toString() before computing test.")
        void toStringBeforeComputing(){
            String actualValue = testQT.toString();
            // Expecting the right format for the clustered used for testing.
            String expectedValue = "\nRadius: 1.0";
            assertEquals(actualValue, expectedValue);
        }

        @Test
        @DisplayName("toString() after computing test.")
        void toStringAfterComputing(){
            try {
                testQT.compute(dataTestObj.testData);
                String actualValue = testQT.toString();
                // Expecting the right format for the clustered used for testing.
                String expectedValue =  "3.18 Value2 1.7 \n" + 
                                        "0.0 Value1 2.3 \n" + 
                                        "\nRadius: 1.0";
                assertEquals(actualValue, expectedValue);
            } catch (ClusteringRadiusException e) {
                fail("Error during the computation, couldn't run the test! \n" + e.getMessage());
            }
            
        }

    }
   

}
