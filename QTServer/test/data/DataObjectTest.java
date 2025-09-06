package data;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import database.Example;

public class DataObjectTest {
    
    // Object used in other tests to verify conditions.
    public Data testData;
    public Data emptyTestData;
    public Example row1;
    public ContinuousAttribute att1;
    public DiscreteAttribute att2;
    public ContinuousAttribute att3;

    public Tuple centroidTuple;

    /**
     * Constructs all the object declared in order to test them in other tests.
     */
    public DataObjectTest(){
        try{
            // Creating a mock Data Object without connecting to the database.
            Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
            testData = (Data)unsafe.allocateInstance(Data.class);
            emptyTestData = (Data)unsafe.allocateInstance(Data.class);

            // Accessing the private fields to set data manually, we don't want to interact with
            // input methods that need to be tested.
            Field dataPrivateField = Data.class.getDeclaredField("data");
            Field numberOfExamplesPrivateField = Data.class.getDeclaredField("numberOfExamples");
            Field attributeSetPrivateField = Data.class.getDeclaredField("attributeSet");

            dataPrivateField.setAccessible(true);
            numberOfExamplesPrivateField.setAccessible(true);
            attributeSetPrivateField.setAccessible(true);
        
            numberOfExamplesPrivateField.set(testData, 3);

            List<Example> dataList = new ArrayList<Example>();
            List<Attribute> attributeSetList = new LinkedList<Attribute>();

            // Defining the Attribute Set examples for the Data Object
            att1 = new ContinuousAttribute("Name1", 0, 0.0, 3.18);
            att2 = new DiscreteAttribute("Name2", 1, new String[]{"Value1", "Value2", "Value3"});
            att3 = new ContinuousAttribute("Name1", 2, 2.0, 5.84);
            attributeSetList.add(att1); attributeSetList.add(att2); attributeSetList.add(att3);

            // Defining the example list for the Data Object.
            row1 = new Example(); Example row2 = new Example(); Example row3 = new Example();
            row1.add(Double.valueOf(0.0)); row1.add("Value1");row1.add(Double.valueOf(2.3));
            row2.add(Double.valueOf(3.18)); row2.add("Value2");row2.add(Double.valueOf(1.7));
            row3.add(Double.valueOf(0.0)); row3.add("Value1");row3.add(Double.valueOf(0.3));
            dataList.add(row1); dataList.add(row2); dataList.add(row3);

            // Setting the value manually without creating the object through the contructor.
            dataPrivateField.set(testData, dataList);
            attributeSetPrivateField.set(testData, attributeSetList);

            // Defining an empty dataset to test particular cases.
            dataPrivateField.set(emptyTestData, new ArrayList<Example>());
            attributeSetPrivateField.set(emptyTestData, new LinkedList<Attribute>());

            centroidTuple = testData.getItemSet(0);

        } catch(Exception e){
            fail("Specified method not found, couldn't run the test! \n" + e.getMessage());
        }
    }
}
