package database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import database.TableSchema.Column;

/**
 * The {@code TableData} class provides methods to interact with and retrieve data from a database table.
 * 
 * It allows fetching distinct transactions, retrieving unique values from specific columns,
 * and obtaining aggregate values (such as minimum or maximum) for columns. The class relies on a
 * {@link DbAccess} object for database connectivity and query execution.
 * 
 */
public class TableData {

	/**
     * The database access object used for executing queries and retrieving data.
     */
    DbAccess db;
    
    /**
     * Constructs a new TableData object with the specified database access.
     *
     * @param db the {@link DbAccess} object providing the database connection
     */
    public TableData(DbAccess db) {
        this.db = db;
    }

	/**
	 * Retrieves a list of distinct transactions (tuples) from the specified table.
	 * Each transaction is represented as an {@link Example} object containing the attribute values.
	 *
	 * @param table the name of the table which retrieve distinct transactions from.
	 * @return a list of {@link Example} objects, each representing a distinct transaction from the table.
	 * @throws SQLException error occurred when the query execution results in an error.
	 * @throws EmptySetException error occurs when the result set is empty.
	 */
	public List<Example> getDistinctTransazioni(String table) 
	throws SQLException, EmptySetException{

		LinkedList<Example> transSet = new LinkedList<Example>(); // Extracted transaction.
		Statement statement;
		TableSchema tSchema = new TableSchema(this.db, table);

		// Defining the query to retrieve data:
		String query = "select distinct ";
		
		// Appending all the field retrieved to the Database metadata.
		for(int i = 0; i < tSchema.getNumberOfAttributes(); i++){
			Column c=tSchema.getColumn(i);
			query += (i > 0) ? "," : "";
			query += c.getColumnName();
		}

		/**
		 * If the table is empty, we throw an SQLException.
		 */
		if(tSchema.getNumberOfAttributes() == 0)
			throw new SQLException(" The specified table does not exist!");

		// Selecting the table to apply the query to.
		query += (" FROM " + table);
		
		// Creating the statement object to execute the query with.
		statement = this.db.getConnection().createStatement();
		// Executing the query and defining the related Result Set.
		ResultSet rs = statement.executeQuery(query);

		boolean empty = true;
		// For each tuple in the result set we iterate and define the related example.
		while (rs.next()) {
			empty = false;
			Example currentTuple = new Example();
			// For each result set attribute, we map it into the example.
			for(int i = 0; i < tSchema.getNumberOfAttributes(); i++)
				// If it's a number we map it as a double.
				if(tSchema.getColumn(i).isNumber())
					currentTuple.add(rs.getDouble(i + 1));
				else //Otherwise as a string.
					currentTuple.add(rs.getString(i + 1));
			transSet.add(currentTuple);
		}
		// Closing the connections with the ResultSet and the Statement previously opened.
		rs.close();
		statement.close();
		// If the resultset was empty we throw the corresponding EmptySetException Exception.
		if(empty) throw new EmptySetException("The specified table is empty!");
		return transSet;
	}

	/**
     * Retrieves a set of distinct values from a specified column in a table.
     * Executes an SQL query to select all unique values from the given column in the specified table,
     * ordering the results. The returned set contains either {@code Double} values if the column is numeric,
     * or {@code String} values otherwise.
     *
     * @param table the name of the table from which to retrieve distinct column values.
     * @param column the {@link TableSchema.Column} representing the column to extract values from.
     * 
	 * @return a {@link Set} of distinct values from the specified column (as {@code Double} or {@code String})
	 * in ascending order.
     * 
	 * @throws SQLException occurs when the query execution results in an error.
     */
	public Set<Object> getDistinctColumnValues(String table, Column column)
	throws SQLException{
		Set<Object> valueSet = new TreeSet<Object>();
		// TableSchema tSchema = new TableSchema(this.db, table);
		
		// Constructing the query for selecting the values in the column 'column' ordered by their value or String.
		String query="select distinct ";
		query += column.getColumnName();
		query += (" FROM " + table);
		query += (" ORDER BY " + column.getColumnName());
		
		// Defining the statement object.
		Statement statement = this.db.getConnection().createStatement();
		// Executing the query and fetching the data.
		ResultSet rs = statement.executeQuery(query);
		// Adding the data to the output Set based on their types.
		while (rs.next()) {
				if(column.isNumber())
					valueSet.add(rs.getDouble(1));
				else
					valueSet.add(rs.getString(1));
		}
		// Closing the object used for retrieving data.
		rs.close();
		statement.close();
		return valueSet;
	}

	/**
     * Retrieves the aggregate value (minimum or maximum) of a specified column in a table.
     * 
	 * The method executes an SQL query to compute either the minimum or maximum value of the given column,
     * depending on the {@link QUERY_TYPE} provided. The result is returned as a {@code Float} 
	 * if the column is numeric, or as a {@code String} otherwise.
     *
     * @param table the name of the table from which to retrieve the aggregate value from.
     * @param column the {@link TableSchema.Column} representing the column to aggregate.
     * @param aggregate the type of aggregate operation to perform (either {@link QUERY_TYPE#MIN} or {@link QUERY_TYPE#MAX}).
     * 
	 * @return the aggregate value of the specified column (as {@code Float} or {@code String}).
     * 
	 * @throws SQLException occurs when the query execution results in an error.
     * @throws NoValueException occurs if no value is found for the aggregate operation.
     */
    public  Object getAggregateColumnValue(String table, Column column, QUERY_TYPE aggregate) 
	throws SQLException,NoValueException{
		//TableSchema tSchema = new TableSchema(this.db,table);
		Object value = null;
		String aggregateOp = "";
		
		// Constructing the query for selecting the maximum or minimum value of column of the database.
		String query = "select ";
		if(aggregate == QUERY_TYPE.MAX)
			aggregateOp += "max";
		else
			aggregateOp += "min";
		query += aggregateOp + "(" + column.getColumnName() + ") FROM " + table;
		
		// Defining the statement object.
		Statement statement = this.db.getConnection().createStatement();
		// Executing the query and fetching the data.
		ResultSet rs = statement.executeQuery(query);
		// Fetching the data resulting from the query.
		if (rs.next()) {
				if(column.isNumber())
					value = rs.getFloat(1);
				else
					value = rs.getString(1);
		}

		// Closing the connections with ResultSet and Statement Objects.
		rs.close();
		statement.close();
		
		// If no value have been found, we raise an exception.
		if(value == null) throw new NoValueException("No " + aggregateOp + " on "+ column.getColumnName());
		return value;
	}

	/**
	 * Returns state of the connection with the table.
	 * 
	 * @return the string representing the state of connection.
	 */
	@Override
	public String toString(){
		return (this.db == null) ? "Connected" : "Not connected";
	}
}
