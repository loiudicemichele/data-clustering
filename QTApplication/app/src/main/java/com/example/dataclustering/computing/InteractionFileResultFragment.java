package com.example.dataclustering.computing;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dataclustering.R;
import com.example.dataclustering.computing.tablemanagement.TableAdapter;
import com.example.dataclustering.computing.tablemanagement.TableRowData;

import java.util.ArrayList;
import java.util.List;

/**
 * A {@link Fragment} that displays the results of clustering from file operations.
 * Shows centroid data retrieved from the server in a tabular format.
 *
 * <p>This fragment is specifically designed to display clustering from file operation results.</p>
 *
 */
public class InteractionFileResultFragment extends Fragment {

    /**
     * The main view of this fragment.
     */
    private View mainResultView;

    /**
     * Called to have the fragment instantiate its user interface view.
     * Initializes the UI with centroid data from file operations.
     * Furthermore it initializes the table used to show the computed centroids in a tabular
     * format.
     *
     * @param inflater the LayoutInflater object that can be used to inflate views
     * @param container the parent view that the fragment's UI should be attached to
     * @param savedInstanceState if non-null, this fragment is being re-constructed from a previous saved state
     * @return the View for the fragment's UI
     */
    public View onCreateView( LayoutInflater inflater,
                              ViewGroup container,
                              Bundle savedInstanceState) {
        // Inflating the main layout.
        this.mainResultView = inflater.inflate(R.layout.fragment_interaction_file_result, container, false);

        // Data retrieved from the server.
        String centroids = getActivity().getIntent().getStringExtra("centroids");

        // Initializing the table to display on the screen.
        List<TableRowData> tableData = initTableView(centroids);
        setNumberOfClusters(tableData.size()-1);
        initTableLayout(tableData);

        return this.mainResultView;
    }

    /**
     * Initializes the table view by parsing centroid data from the provided string.
     *
     * @param data the string containing centroid data
     * @return a list of TableRowData representing the table Layout.
     */
    private List<TableRowData> initTableView(String data){
        List<TableRowData> tableData = new ArrayList<TableRowData>();
        // Skipping the header row.
        tableData.add(new TableRowData(new String[]{}));

        // For each centroid (row) of the table, we construct a TableRowData object.
        for(String row : data.split("\n")){
            tableData.add(new TableRowData(row.split(" ")));
        }
        return tableData;
    }

    /**
     * Initializes the table layout with the provided data using a RecyclerView and TableAdapter.
     *
     * @param tableData the list of TableRowData to display in the table
     */
    private void initTableLayout(List<TableRowData> tableData){
        TableAdapter tableAdapter = new TableAdapter(tableData);
        RecyclerView recyclerView = this.mainResultView.findViewById(R.id.recycler_view_centroid_file);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.setAdapter(tableAdapter);
    }

    /**
     * Sets the number of clusters in the corresponding TextView.
     * The count is derived from the table data size .
     *
     * @param numberOfClusters the number of clusters to display
     */
    private void setNumberOfClusters(int numberOfClusters){
        TextView numOfClustersView = this.mainResultView.findViewById(R.id.tv_numOfClusters_file);
        numOfClustersView.setText(String.valueOf(numberOfClusters) );
    }

    /**
     * Returns a formatted string with the id of the main view.
     * @return a formatted string with the id of the main.
     */
    public String toString(){
        return  "ID: " + R.layout.fragment_interaction_file_result;
    }

}
