package com.example.dataclustering.computing;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dataclustering.R;
import com.example.dataclustering.computing.tablemanagement.TableAdapter;
import com.example.dataclustering.computing.tablemanagement.TableRowData;

import java.util.ArrayList;
import java.util.List;

/**
 * A {@link Fragment} that displays tabular data retrieved from the server.
 * Shows the dataset that will be used for clustering operations in a structured format.
 *
 * <p>This fragment presents the data in a RecyclerView with table formatting
 * and provides navigation to proceed with clustering operations.</p>
 *
 */
public class InteractionDataFragment extends Fragment {

    /**
     * RecyclerView component for displaying the data.
     */
    private RecyclerView recyclerViewData;

    /**
     * Adapter for managing the table data in the RecyclerView.
     */
    private TableAdapter tableAdapter;

    /**
     * List of table row data to be displayed.
     */
    private List<TableRowData> tableData;

    /**
     * Called to have the fragment instantiate its user interface view.
     * Initializes the table view with data retrieved from the fetching operation called on the server
     * and sets up navigation.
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
        View dataView = inflater.inflate(R.layout.fragment_interaction_data, container, false);

        // Setting up the recycler view for the table layout.
        recyclerViewData = dataView.findViewById(R.id.recycler_view);
        recyclerViewData.setLayoutManager(new LinearLayoutManager(getActivity()));

        tableData = constructData(getActivity().getIntent().getStringExtra("tableName"));

        tableAdapter = new TableAdapter(tableData);
        recyclerViewData.setAdapter(tableAdapter);

        InteractionActivity activity = ((InteractionActivity)getActivity());
        ((Button)(dataView.findViewById(R.id.bt_next_data))).setOnClickListener(
               v -> {
                   activity.synchronizeServer(activity.getCurrentOperation());
                   activity.unlockRadiusInput();
               }
        );

        return dataView;
    }

    /**
     * Constructs table data from the server response string.
     * Parses the server data into a structured format for display.
     * <p>The displayed format is composed by the header, which is composed by the
     * table columns name, and the data of each tuple in the specified table.</p>
     *
     * @param serverData the raw string data received from the server
     * @return an ArrayList of TableRowData containing the parsed table information
     */
    private List<TableRowData> constructData(String serverData){
        ArrayList<TableRowData> resultList = new ArrayList<>();
        String[] rows = serverData.split("\n");
        // Saving the table header.
        saveTableHeader(rows[0]);
        // Inserting the table header without the further split.
        resultList.add(new TableRowData(rows[0].split(", ")));
        // Clearing the other strings
        for (int i = 1; i < rows.length; i++) {
            String clearedRow = rows[i].split(":")[1];
            resultList.add(new TableRowData(clearedRow.split(", ")));
        }
        return resultList;
    }

    /**
     * Saves the table header information to the activity's intent for the result activity
     * usage.
     *
     * @param header the header string to be saved
     */
    private void saveTableHeader(String header) {
        getActivity().getIntent().putExtra("header", header);
    }

    /**
     * Returns a formatted string with the id of the main view.
     * @return a formatted string with the id of the main view.
     */
    public String toString(){
        return  "ID: " + R.layout.fragment_interaction_data;
    }

}
