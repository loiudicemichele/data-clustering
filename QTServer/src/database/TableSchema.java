package database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Represents the schema of a database table, providing metadata about its columns.
 * <p>
 * The {@code TableSchema} class extracts and stores information about the columns of a specified
 * table from a connected database. It maps SQL data types to simplified Java types that will be either "number" or "string"
 * and provides access to column metadata through the {@link Column} inner class.
 * </p>
 *
 */
public class TableSchema{
	
	/**
	 * Object containing the current Database connection.
	 */
	DbAccess db;

	/**
	 * Schema representation of a Database table. 
	 */
	List<Column> tableSchema = new ArrayList<Column>();

	/**
	 * Represents a column in a table schema, encapsulating the column's name and type.
	 * The {@code Column} class provides methods to retrieve the column's name,
	 * check if the column type is numeric, and obtain a string representation of the column.
	 * 
	 */	 
	public class Column{

		/**
		 * Name of the colum's attribute.
		 */
		private String name;

		/**
		 * Name of the type of the attribute.
		 */
		private String type;

		/**
		 * Constructs a Column with the specified name and type.
		 *
		 * @param name the name of the column
		 * @param type the data type of the column (e.g., "number", "string")
		 */
		Column(String name,String type){
			this.name = name;
			this.type = type;
		}

		/**
		 * Returns the name of the column.
		 *
		 * @return the column name.
		 */
		public String getColumnName(){
			return this.name;
		}

		/**
		 * Checks if the column's type is "number".
		 *
		 * @return true if the column type is "number", false otherwise.
		 */
		public boolean isNumber(){
			return this.type.equals("number");
		}

		/**
		 * Returns a string representation of the column in the format "name:type".
		 *
		 * @return a string describing the column.
		 */
		@Override
		public String toString(){
			return name + " : " + type;
		}
	}
	
	/**
	 * Constructs a TableSchema object by extracting the schema information of the specified table
	 * from the connected database. Maps SQL data types to corresponding Java types and stores
	 * column metadata in the tableSchema list.
	 *
	 * @param db        The database access object used to establish a connection.
	 * @param tableName The name of the table whose schema is to be retrieved.
	 * @throws SQLException If a database access error occurs or the table metadata cannot be retrieved.
	 */
	public TableSchema(DbAccess db, String tableName) throws SQLException{
		
		/**
		 * Database ob
		 */
		this.db = db; 
		
		//Mapping all the SQL Datatypes with JavaTypes.
		HashMap<String,String> mapSQL_JAVATypes = new HashMap<String, String>();
		
		mapSQL_JAVATypes.put("CHAR","string");
		mapSQL_JAVATypes.put("VARCHAR","string");
		mapSQL_JAVATypes.put("LONGVARCHAR","string");
		mapSQL_JAVATypes.put("BIT","string");
		mapSQL_JAVATypes.put("SHORT","number");
		mapSQL_JAVATypes.put("INT","number");
		mapSQL_JAVATypes.put("LONG","number");
		mapSQL_JAVATypes.put("FLOAT","number");
		mapSQL_JAVATypes.put("DOUBLE","number");

		// Getting the established connection.
		Connection conn = this.db.getConnection();
		// Getting the Database meta-data.
		DatabaseMetaData meta = conn.getMetaData();
		// Fetching the metadata of the table name into a set.
		ResultSet res = meta.getColumns(null, null, tableName, null);
		
		// For each SQL data-type of the input table.
		while (res.next()) {
			// Mapping the Database Colum with the Colum inner class.    
			if(mapSQL_JAVATypes.containsKey(res.getString("TYPE_NAME")))
					this.tableSchema.add(new Column( 
							res.getString("COLUMN_NAME"),
							mapSQL_JAVATypes.get(res.getString("TYPE_NAME") 
				)));
		}
		// Closing the result-set connection.
		res.close();
	}
	  
	/**
     * Returns the number of attributes in the table schema.
     *
     * @return the number of attributes (columns) in the schema.
     */
    public int getNumberOfAttributes(){
        return this.tableSchema.size();
    }
    
    /**
     * Returns the {@link Column} object at the specified index in the schema.
     *
     * @param index the index of the column to retrieve.
     * @return the {@link Column} at the specified index.
     */
    public Column getColumn(int index){
        return this.tableSchema.get(index);
    }

	/**
	 * Returns a string representing the schema of the table. The data are formatted this way:
	 * {@code <Column Name> : <Column Type>}.
	 * 
	 * @return a string representing the schema of the input table.
	 */
	@Override
	public String toString(){
		String output = "";
		for (int i = 0; i < this.getNumberOfAttributes(); i++){
			output += this.getColumn(i) + "\n";
		}
		return output;
	}
}




