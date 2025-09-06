package com.example.dataclustering.computing.tablemanagement;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.example.dataclustering.R;

import java.util.List;

/**
 * Custom adapter for {@link RecyclerView} that manages the display of tabular data.
 * Each table row is represented by a {@link TableRowData} object and displayed
 * using a {@link TableViewHolder}.
 *
 * @see RecyclerView.Adapter
 */
public class TableAdapter extends RecyclerView.Adapter<TableViewHolder> {

    /**
     * List of {@link TableRowData} objects containing the data of the rows to be displayed.
     */
    private List<TableRowData> dataList;

    /**
     * Counter that tracks the total number of rows processed by this adapter.
     * It is used to manage the rows styling and differentiate between header, odd rows and even rows.
     */
    private int rowCount;

    /**
     * Constructs a new TableAdapter with the specified data.
     *
     * @param dataList the list of {@link TableRowData} objects to be displayed.
     */
    public TableAdapter(List<TableRowData> dataList) {
        this.dataList = dataList;
        rowCount = 0;
    }

    /**
     * Called when the RecyclerView needs a new {@link TableViewHolder} to represent an item.
     *
     * @param parent   the {@link ViewGroup} into which the new View will be added
     * @param viewType the view type of the new View.
     * @return a new {@link TableViewHolder} that holds the inflated view (The part of the table displayed on screen).
     */
    @Override
    public TableViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.table_row_item, parent, false);
        return new TableViewHolder(view);
    }

    /**
     * Called by RecyclerView to display the data at the specified position.
     * This method updates the contents of the {@link TableViewHolder} to reflect
     * the item the must be displayed at certain point on the screen.
     *
     * @param holder   the {@link TableViewHolder} to be updated
     * @param position the position of the item within the adapter's data set
     */
    @Override
    public void onBindViewHolder(TableViewHolder holder, int position) {
        // Getting the current position displayed.
        TableRowData rowData = dataList.get(position);
        // Binding the new data on the screen.
        holder.bind(rowData, getMaxStringSize(), rowCount);
        rowCount++;
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     *
     * @return the total number of items in this adapter's data list
     */
    @Override
    public int getItemCount() {
        return dataList.size();
    }

    /**
     * Calculates the maximum string length among all columns in all rows.
     * This is used to ensure consistent spacing between table columns.
     *
     * @return the length of the longest string found in any column of any row,
     *         or 0 if the data list is empty or contains no columns
     */
    private int getMaxStringSize(){
        int max = 0;
        for(TableRowData row : dataList){
            for(int i = 0; i < row.getColumnCount(); i++){
                if(row.getColumn(i).length() > max) max = row.getColumn(i).length();
            }
        }
        return max;
    }

    /**
     * Returns the values of the table of the TableAdapter.
     * @return a formatted string of the values contained in the table of the TableAdapter
     */
    public String toString(){
        String res = "";
        for(TableRowData s : dataList){
            res += s.toString() + "\n";
        }
        return res;
    }

}
