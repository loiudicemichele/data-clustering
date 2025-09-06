package com.example.dataclustering.computing.tablemanagement;

import java.util.Arrays;
import java.util.List;

/**
 * Represents a single row of data in a tabular structure.
 * This class encapsulates the column values for one row in a table
 * and provides methods to access individual columns values.
 */
public class TableRowData {

    /**
     * List containing the column values for this table row.
     * Each element in the list represents a single column value.
     */
    private List<String> columns;

    /**
     * Constructs a new TableRowData with the specified column values.
     *
     * @param columns an array of strings representing the column values for this row.
     */
    public TableRowData(String[] columns) {
        this.columns = Arrays.asList(columns);
    }

    /**
     * Retrieves the column value at the specified index.
     *
     * @param index the index of the column to retrieve
     * @return the string value at the specified column index
     */
    public String getColumn(int index) {
        return columns.get(index);
    }

    /**
     * Returns the number of columns in this table row.
     *
     * @return the total number of columns in this row
     */
    public int getColumnCount() {
        return columns.size();
    }

    /**
     * Returns the value held the row.
     * @return a formatted string with the value held in the row.
     */
    public String toString(){
        return columns.toString();
    }

}