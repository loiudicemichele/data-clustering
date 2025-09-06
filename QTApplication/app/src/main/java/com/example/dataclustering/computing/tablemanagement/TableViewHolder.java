package com.example.dataclustering.computing.tablemanagement;

import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.dataclustering.R;

/**
 * ViewHolder implementation for displaying table rows in a {@link RecyclerView}.
 * Each instance represents a single row in the table and manages the layout
 * and styling of individual cells within that row.
 *
 *
 * @see RecyclerView.ViewHolder
 * @see TableRowData
 * @see TableAdapter
 */
class TableViewHolder extends RecyclerView.ViewHolder {

    /**
     * The main container layout that holds all the text views representing table cells.
     */
    private LinearLayout linearLayout;

    /**
     * Constructs a new TableViewHolder for the provided item view.
     * Initializes the linear layout container that will hold the table cells.
     *
     * @param itemView the root view of the item layout
     */
    TableViewHolder(View itemView) {
        super(itemView);
        linearLayout = itemView.findViewById(R.id.linear_layout);
    }

    /**
     * Binds table row data to this ViewHolder, creating and defining the appropriate
     * text views for each column in the row.
     *
     * @param rowData  the {@link TableRowData} containing the column values for this row
     * @param max      the maximum string length used for consistent column spacing.
     * @param rowCount the index of the current row to be set. Used for layout chooses.
     */
    void bind(TableRowData rowData, int max, int rowCount) {
        // Clearing previous rows
        linearLayout.removeAllViews();
        // Setting a new row on the screen.
        for (int i = 0; i < rowData.getColumnCount(); i++) {
            // Adding columns text view for a row view one by one.
            linearLayout.addView(defineTextView(rowData.getColumn(i), rowCount, max));
        }
    }

    /**
     * Creates and returns a new {@link TextView} to represent a single table cell.
     * Applies appropriate styling based on the row count and ensures consistent
     * spacing across all cells.
     *
     * @param text      the text content to display in the cell
     * @param rowCount  the row number used to determine cell styling:
     *                  <ul>
     *                    <li>Row 0: Header style (@drawable/cell_background1)</li>
     *                    <li>Even rows: @drawable/cell_background1/li>
     *                    <li>Odd rows: @drawable/cell_background2</li>
     *                  </ul>
     * @param max       the maximum string length used to calculate column width
     * @return a fully configured {@link TextView} ready for display as a table cell
     */
    private TextView defineTextView(String text, int rowCount, int max){
        // Defining the text view that will hold the cell text.
        TextView textView = new TextView(linearLayout.getContext());
        textView.setText(text);
        textView.setTextColor(itemView.getContext().getResources().getColor(R.color.text_primary));
        textView.setLayoutParams(new LinearLayout.LayoutParams(max*40, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textView.setPadding(0, 0, 8, 0);

        // Based on the row cound we choose the cell style.
        if (rowCount == 0){
            textView.setTypeface(null, Typeface.BOLD);
            textView.setBackgroundResource(R.drawable.cell_background3);
        }
        else if (rowCount % 2 == 0){
            textView.setBackgroundResource(R.drawable.cell_background1);
        } else textView.setBackgroundResource(R.drawable.cell_background2);

        textView.setTextSize(24);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        return textView;
    }

    /**
     * Returns the ID associated with the row layout created by the View Holder.
     * @return the ID associated with the row layout created by the View Holder.
     */
    public String toString(){
        return "Layout ID: " + this.linearLayout.getId();
    }

}
