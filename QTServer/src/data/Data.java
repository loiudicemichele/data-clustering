package data;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.LinkedList;

import java.sql.SQLException;

import database.*;

/**
 * The Data class represents a dataset with examples and attributes.
 * It provides methods to access the dataset's attributes, values, and metadata.
 * The dataset is initialized with examples extracted from a database table specified in the 
 * {@link #Data(String)} constructor parameter.
 */
public class Data {

	/**
     * Data Set examples.
     */
	private List<Example> data = new ArrayList<Example>();

	/**
     * Number of collected data examples.
     */
	private int numberOfExamples;

	/**
     * Possible attributes value for each Attribute.
     */
	private List<Attribute> attributeSet = new LinkedList<Attribute>();

	/**
	 * Constructs a Data object and initializes the dataset, number of examples,
	 * and the attribute set with predefined values.
	 * @param tableName name of the table of the database to retrieve data from.
	 * 
	 * @throws Exception error occurred during the data fetching. When an error has been found, using polymorphism, 
	 * the specified error message of the class that threw it is called.
	 */
	public Data(String tableName) throws Exception {	
		// Defining a new connection to the database.
		DbAccess databaseAccess = new DbAccess();
		try {
			databaseAccess.initConnection();
			// Defining the object to access the table schema.
			TableSchema tableSchema = new TableSchema(databaseAccess, tableName);
			// Defining the object to access the table data.
			TableData tableData = new TableData(databaseAccess);

			// Fetching the explanatoryAttribute from the database.
			this.fetchExplanatoryAttribute(tableName, tableSchema, tableData);

			// Fetching the table data.
			this.data = tableData.getDistinctTransazioni(tableName);
			this.numberOfExamples = this.data.size();
		} catch(DatabaseConnectionException|NoValueException e){
			/**
			 * In this case the exception is handled with internal classes, we specify the crash cause
			 * when creating the Exception object.
			 */
			throw new Exception(e.getMessage());
		} 
		catch(EmptySetException e){ 
			/**
			 * If not data are found on the database and an EmptySetException is thrown
			 * the dataset will be empty and program-side and EmptyDatasetException will be handled.
			 */
			throw new EmptyDatasetException(e.getMessage());
		} 
		catch(SQLException e){
			// Catching the generic SQL Exception to specify why the program has stopped.
			throw new DatabaseConnectionException(
                "[!] SQLException: " + "Error occurred during data fetching!" + 
				((e.getMessage() != null) ? e.getMessage() : "") + "\n"
            );
		}finally{
			// Closing the connection to the database.
			databaseAccess.closeConnection();
		}
	}

	/**
	 * The method fetch the attribute set of the class {@link #attributeSet}.
	 * It reconstruct the attribute set from the table schema of the specified table.
	 * 
	 * @param tableName: table name of the schema to reconstruct.
	 * @param tableSchema: table schema to reconstruct.
	 * @param tableData: data of the table.
	 * 
	 * @throws SQLException errors occurs during the data fetching if something goes wrong.
	 * @throws NoValueException occurs when the function is not able to retrive a minimum or maximum value for 
	 * {@link ContinuousAttribute}.
	 */
	private void fetchExplanatoryAttribute(String tableName, TableSchema tableSchema, TableData tableData) 
	throws SQLException, NoValueException{
		// Fetching the table schema of the input table.
		for (int i = 0; i < tableSchema.getNumberOfAttributes(); i++){
			// Fetching of attribute name of i-th column.
			String columnName = tableSchema.getColumn(i).getColumnName();
			// In case the column is populated with numeric values.
			if(tableSchema.getColumn(i).isNumber()){
				//We fetch those data creating ContinuousAttributes.
				Float min = (Float)(tableData.getAggregateColumnValue(tableName, 
													tableSchema.getColumn(i), QUERY_TYPE.MIN));
				Float max = (Float)(tableData.getAggregateColumnValue(tableName, 
													tableSchema.getColumn(i), QUERY_TYPE.MAX));
				//Float min = new Float(3.2); Float max = new Float(38.7);
				this.attributeSet.add(new ContinuousAttribute(columnName, i, min, max));
			} 
			// In case the columns contains Non numeric values, we threat them as Strings.
			else{
				Set<Object> distinctValues = tableData.getDistinctColumnValues(tableName,tableSchema.getColumn(i));
				String [] stringArray = new String[distinctValues.size()];
				int j = 0;
				for (Object obj : distinctValues) stringArray[j++] = (String)obj;
				this.attributeSet.add(new DiscreteAttribute(columnName, i, stringArray));
			}
		}
	}
	
	/**
	 * Returns the number of examples in the dataset.
	 *
	 * @return the number of examples of the dataset.
	 */
	public int getNumberOfExamples(){
		return this.numberOfExamples;
	}
	
	/**
	 * Returns the number of attributes in the dataset.
	 *
	 * @return the number of attributes of the dataset schema.
	 */
	public int getNumberOfAttributes(){
		return this.attributeSet.size();
	}

	/**
	 * Returns the value of a specific attribute for a given example.
	 *
	 * @param exampleIndex the row-index of the example.
	 * @param attributeIndex the index of the attribute name of the dataset schema.
	 * @return the value of the attribute for the specified example.
	 */
	public Object getValue(int exampleIndex, int attributeIndex){
		return this.data.get(exampleIndex).get(attributeIndex);
	}
	
	/**
	 * Retrieves the attribute schem at the specified index.
	 *
	 * @return the attribute schema as a {@link List} of {@link Attribute}.
	 */
	public List<Attribute> getAttributeSchema(){
		return this.attributeSet;
	}
	
	/**
	 * Returns a string representation of the dataset formatting the output by including the attribute names
	 * and the values of all examples.
	 *
	 * @return a string representation of the dataset.
	 */
	public String toString(){
		String output = "";
		for(Attribute attribute : this.attributeSet){
			output += attribute.getName();
			output += ", ";
		}
		output += "\n";
		for (int i = 0; i < this.numberOfExamples; i++){
			output += (i+1) + ":";
			for (int j = 0; j < this.data.get(i).size(); j++){
				output += data.get(i).get(j).toString();
				output += (j != this.data.get(i).size()-1)? ", " : "\n";
			}
		}
		return output;
	}

	/**
	 * Retrieves a tuple representing an item set from the data at the specified index.
	 *
	 * @param index The index of the data row to retrieve the item set from.
	 * @return A {@link Tuple} object containing the item set for the specified index.
	 *         Each element in the tuple corresponds to a {@link Item} created
	 *         from the explanatory set and the data at the given index.
	 */
	public Tuple getItemSet(int index){
		Tuple tuple = new Tuple(this.attributeSet.size());
		int i = 0;
		for(Attribute attribute : this.attributeSet){
			Item item;
			// Using RTTI to determinate whether the attribute is discrete or continuous.
			if (attribute instanceof DiscreteAttribute){
				String value = (String)data.get(index).get(i); 
				item = new DiscreteItem((DiscreteAttribute)attribute,value);
			} 
			else {
				Double value = (Double)data.get(index).get(i);
				item = new ContinuousItem((ContinuousAttribute)attribute,value);
			}
			// Adding the corresponding attribute and index to the tuple.
			tuple.add(item,i);
			i++;
		}
		return tuple;
	}
}
