package mining;

import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;
import java.util.Set;

import data.DataObjectTest;

public class ClusterSetObjectTest {
    
    public ClusterSet testClusterSet;
    public ClusterSet testEmptyClusterSet;
    public Set<Cluster> CSetCluster;
    public Cluster c1;
    public Cluster c2;

    /**
     * Constructs all the object declared in order to test them in other tests.
     */
    public ClusterSetObjectTest(){
        testClusterSet = new ClusterSet();
        testEmptyClusterSet = new ClusterSet();
        DataObjectTest obj = new DataObjectTest();
        // Constructing the cluster of the cluster set.
        c1 = new Cluster(obj.testData.getItemSet(0));
        c2 = new Cluster(obj.testData.getItemSet(2));
        c1.addData(0); c1.addData(1);
        c2.addData(2);

        try{
            Field CPrivateField = ClusterSet.class.getDeclaredField("C");
            CPrivateField.setAccessible(true);
            CSetCluster = (Set<Cluster>)CPrivateField.get(testClusterSet);
            CSetCluster.add(c1); //set.add(c2);
        } catch(Exception e){
            fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
        }

    }

}
