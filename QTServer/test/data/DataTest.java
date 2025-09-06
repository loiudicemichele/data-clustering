package data;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

@DisplayName("Test Data class")
class DataTest {
    
    // Object used for testing the Data class.
    private DataObjectTest objTest = new DataObjectTest();
    private Data dataObject = objTest.testData; 

    @Test
    @DisplayName("getNumberOfExamples() test")
    // Testing that the mock object crated has a number of examples corresponding to the ones declared.
    void getNumberOfExamplesTest(){
        assertEquals(3, dataObject.getNumberOfExamples());
    }

    @Test
    @DisplayName("getNumberOfAttributes() test")
    // Testing that the mock object crated has a number of Attributes corresponding to the ones declared.
    void getNumberOfAttributesTest(){
        assertEquals(3, dataObject.getNumberOfAttributes());
    }

    @Nested
    @DisplayName("getValue() test")
    // Verifies the values extracted from the dataset.
    class getValueTest{

        @Test
        @DisplayName("Example and Attribute indexes in range test")
        void ExampleAndAttributeIndexInRangeTest(){
            //The Second Example is defined as: (3.18, "Value2", 1.7)
            assertEquals("Value2", dataObject.getValue(1,1));
            assertEquals(3.18, dataObject.getValue(1,0));
            assertEquals(1.7, dataObject.getValue(1,2));
        }

        @Test
        @DisplayName("Example not in range and Attribute index in range test")
        void WrongExampleIndexAndAttributeIndexInRangeTest(){
            //The First Example is defined as: (0.0, "Value1", 3.3)
            assertThrows(IndexOutOfBoundsException.class, () -> dataObject.getValue(-1,1));
            assertThrows(IndexOutOfBoundsException.class, () -> dataObject.getValue(3,0));
            assertThrows(IndexOutOfBoundsException.class, () -> dataObject.getValue(8,2));
        }

        @Test
        @DisplayName("Example in range and Attribute index not in range test")
        void CorrectExampleIndexAndWrongAttributeIndexInRangeTest(){
            //The First Example is defined as: (0.0, "Value1", 3.3)
            assertThrows(IndexOutOfBoundsException.class, () -> dataObject.getValue(0,-1));
            assertThrows(IndexOutOfBoundsException.class, () -> dataObject.getValue(0,4));
            assertThrows(IndexOutOfBoundsException.class, () -> dataObject.getValue(0,8));
        }

        @Test
        @DisplayName("Calling the method on an empty dataset test")
        void CallOnEmptyDataSetTest(){
            assertThrows(IndexOutOfBoundsException.class, () -> objTest.emptyTestData.getValue(2,0));
        }
    }

    @Nested
    @DisplayName("getAttributeSchema() test")
    // Verifies that the attributes extracted from the dataset are the same put in the initialization process.
    class getAttributeSchemaTest{

        @Test
        @DisplayName("Index in range test")
        void IndexInRangeTest(){
            assertEquals(objTest.att1, dataObject.getAttributeSchema().get(0));
        }

        @Test
        @DisplayName("Index out of range test")
        void IndexOutOfRangeTest(){
            assertThrows(IndexOutOfBoundsException.class, () -> dataObject.getAttributeSchema().get(-1));
        }

        @Test
        @DisplayName("Calling the method on an empty dataset test")
        void CallOnEmptyDataSetTest(){
            assertThrows(IndexOutOfBoundsException.class, () -> objTest.emptyTestData.getAttributeSchema().get(-1));
        }
    }
    
    @Nested
    @DisplayName("getItemSet() test")
    // Verifies that the returned tuple hase the same values and attributes of the respective data tuple.
    class getItemSetTest{

        @Test
        @DisplayName("Calling the method on an existing index test")
        void getItemSetIndexInRangeTest(){
            //The First Example is defined as: (0.0, "Value1", 3.3)
            Tuple t = dataObject.getItemSet(0);
            // First Item
            assertEquals(objTest.att1, t.get(0).getAttribute());
            assertEquals(objTest.row1.get(0), t.get(0).getValue());
            // Second Item
            assertEquals(objTest.att2, t.get(1).getAttribute());
            assertEquals(objTest.row1.get(1), t.get(1).getValue());
            // Third Item
            assertEquals(objTest.att3, t.get(2).getAttribute());
            assertEquals(objTest.row1.get(2), t.get(2).getValue());
        }

        @Test
        @DisplayName("Calling the method on a NON existing index test")
        // When tuple construction is requested on an Example row out of range.
        void getItemSetIndeOutOfRangeTest(){
            assertThrows(IndexOutOfBoundsException.class, () -> dataObject.getItemSet(-1));
        }

        @Test
        @DisplayName("Calling the method on an empty dataset test")
        // Expecting an empty tuple when called on an empty dataset.
        void getItemSetEmptyDataset(){
            assertEquals(0, objTest.emptyTestData.getItemSet(0).getLength());
        }

    }
    
    @Nested
    @DisplayName("toString() test")
    // Verifies that the toString return the correct string representation of the class.
    class toStringTest{
        @Test
        @DisplayName("toString() of non empty dataset test")
        void notEmptyDataTest(){
            String actualValue = dataObject.toString();
            String expectedValue =  "Name1, Name2, Name1, \n" +
                                    "1:0.0, Value1, 2.3\n" + //
                                    "2:3.18, Value2, 1.7\n" + //
                                    "3:0.0, Value1, 0.3\n";
            assertEquals(actualValue, expectedValue);
        }

        @Test
        @DisplayName("toString() of empty dataset test")
        void emptyDataTest(){
            String actualValue = objTest.emptyTestData.toString();
            String expectedValue =  "\n";
            assertEquals(actualValue, expectedValue);
        }

    }
}
