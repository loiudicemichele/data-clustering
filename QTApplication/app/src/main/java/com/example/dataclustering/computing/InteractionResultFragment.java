package com.example.dataclustering.computing;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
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
 * A {@link Fragment} that displays the results of clustering computations.
 * Shows cluster data, centroids, and average distances in tabular format with
 * navigation between different clusters.
 */
public class InteractionResultFragment extends Fragment {

    /**
     * List of tables containing cluster data for each cluster with their table header.
     * Each {@code List<TableRowData>} represent a table, the attribute is the collection of
     * all the tables.
     */
    private List<List<TableRowData>> clusterTables;

    /**
     * List of tables containing centroid data for each cluster with the table header.
     * Each {@code List<TableRowData>} represent a table, the attribute is the collection of
     * all the tables.
     */
    private List<List<TableRowData>> clusterCentroidsTables;

    /**
     * List of average distance values for each cluster.
     */
    private List<Double> averageDistanceList;

    /**
     * Index of the currently displayed cluster between 0 and the number of clusters found
     * during the computation.
     */
    private int currentCluster;

    /**
     * RecyclerView for displaying cluster centroid data table.
     */
    private RecyclerView recyclerExampleTable;

    /**
     * RecyclerView for displaying cluster centroid data table.
     */
    private RecyclerView recyclerCentroidTable;

    /**
     * The main view of this fragment.
     */
    private View mainResultView;

    /**
     * Called to have the fragment instantiate its user interface view.
     *
     * @param inflater the LayoutInflater object that can be used to inflate views
     * @param container the parent view that the fragment's UI should be attached to
     * @param savedInstanceState if non-null, this fragment is being re-constructed from a previous saved state
     * @return the View for the fragment's UI, or null
     */
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        this.mainResultView = inflater.inflate(R.layout.fragment_interaction_result, container, false);

        // Fetching the number of cluster found in the computation.
        int numOfClusters = getActivity().getIntent().getIntExtra("numOfClusters",0);
        setNumOfClusters( numOfClusters );

        // Initializing the bottom navigation layout that allows for different clusters visualization.
        initBottomLayoutManager(numOfClusters);

        // Initializing the layouts used for displaying tables.
        initTablesLayouts();

        // Initializing the List that represents the tables carrying the data of the computed clusters.
        initClusterTables(getActivity().getIntent().getStringExtra("clusters"));

        // Showing the initial cluster.
        showTable(0);

        // Returning the inflated layout.
        return this.mainResultView;
    }

    /**
     * Initializes cluster tables by parsing cluster data from the intent string.
     * Which is the one provided from the server as a result of computation.
     *
     * @param clustersString the string containing cluster data from the intent
     */
    private void initClusterTables(String clustersString){
        // Settings the header of the table.
        String headerString = getActivity().getIntent().getStringExtra("header");
        //Splitting using the dash symbol that delimitates each cluster.
        String [] clusters = clustersString.split("-");

        // Initializing each table.
        for(int i = 0; i < clusters.length; i++){
            this.clusterTables.add(composeTable(clusters[i], headerString));
        }
    }

    /**
     * Composes a table from cluster data string and header information.
     * It invokes the {@link #composeCentroidTable(String, String)} to initialize the centroid
     * table.
     *
     * @param tableData the string containing table data for a single cluster
     * @param headerString the header string for the table columns
     * @return a list of TableRowData representing the composed table
     */
    private List<TableRowData> composeTable(String tableData, String headerString){
        // Table related to tableData values.
        List<TableRowData> table = new ArrayList<TableRowData>();

        // Getting all the string that represents the rows of the table
        String [] rows = tableData.split("\n");

        // Adding the first data row to the centroid table.
        composeCentroidTable(rows[0], headerString);

        // Memorizing the last row as the average distance value.
        this.averageDistanceList.add(Double.parseDouble(rows[rows.length-1]));

        // Setting up the header of the table.
        headerString += getString(R.string.distance_text);
        TableRowData header = new TableRowData(headerString.split(", "));
        table.add(header);

        // Adding all the rows as TableRowData objects
        for(int i = 1; i < rows.length-1; i++){
            String [] columns = rows[i].split(" ");
            table.add(new TableRowData(columns));
        }
        return table;
    }

    /**
     * Composes a centroid table from centroid data and header information.
     *
     * @param centroidData the string containing centroid data
     * @param header the header string for the centroid table
     */
    private void composeCentroidTable(String centroidData, String header){
        List<TableRowData> centroid = new ArrayList<TableRowData>();
        centroid.add(new TableRowData(header.split(", ")));
        centroid.add(new TableRowData(centroidData.split(" ")));
        this.clusterCentroidsTables.add(centroid);
    }

    /**
     * Displays the table data for the specified cluster index.
     *
     * @param tableIndex the index of the cluster to display
     */
    private void showTable(int tableIndex){
        // Initializing the table adapter related to the two RecyclerViews
        TableAdapter tableAtIndexAdapter = new TableAdapter(this.clusterTables.get(tableIndex));
        TableAdapter centroidAtIndexAdapter = new TableAdapter(this.clusterCentroidsTables.get(tableIndex));

        // Setting the adapters to their recycle views.
        this.recyclerExampleTable.setAdapter(tableAtIndexAdapter);
        this.recyclerCentroidTable.setAdapter(centroidAtIndexAdapter);

        // Setting the average value to the corresponding TextView on the screen.
        setAverageDistanceValue(tableIndex);
    }

    /**
     * Sets the number of clusters in the corresponding TextView.
     *
     * @param numOfClusters the total number of clusters
     */
    private void setNumOfClusters(int numOfClusters){
        TextView numberOfClustersTV = (TextView) mainResultView.findViewById(R.id.tv_numOfClusters);
        numberOfClustersTV.setText(String.valueOf(numOfClusters) );
    }

    /**
     * Sets the average distance value for the specified cluster index.
     *
     * @param index the index of the cluster whose average distance to display
     */
    private void setAverageDistanceValue(int index){
        TextView numberOfClustersTV = (TextView) mainResultView.findViewById(R.id.tv_average_dist);
        numberOfClustersTV.setText(String.valueOf(this.averageDistanceList.get(index)));
    }

    /**
     * Initializes the table layouts and related data structures.
     */
    private void initTablesLayouts(){
        // Initializing all the Recycle Views for the table layouts on the screen.
        recyclerExampleTable = (RecyclerView) mainResultView.findViewById(R.id.recycler_view_examples);
        recyclerCentroidTable = (RecyclerView) mainResultView.findViewById(R.id.recycler_view_centroid);

        recyclerExampleTable.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerCentroidTable.setLayoutManager(new LinearLayoutManager(getActivity()));

        // Initializing the tables related to the clusters computed.
        this.clusterTables = new ArrayList<List<TableRowData>>();
        this.clusterCentroidsTables = new ArrayList<List<TableRowData>>();
        this.averageDistanceList = new ArrayList<Double>();
        this.currentCluster = 0;
    }

    /**
     * Initializes the bottom layout manager with navigation buttons.
     *
     * @param numOfClusters the total number of clusters for navigation bounds
     */
    private void initBottomLayoutManager(int numOfClusters){
        // Initializing the two buttons.
        ImageButton leftArrowButton = (ImageButton)this.mainResultView.findViewById(R.id.btn_left);
        ImageButton rightArrowButton = (ImageButton)this.mainResultView.findViewById(R.id.btn_right);

        // Initializing the two listener for the buttons.
        leftArrowButton.setOnClickListener(
                v -> dealLeftButton()
        );

        rightArrowButton.setOnClickListener(
                v -> dealRightButton(numOfClusters)
        );
    }

    /**
     * Handles left arrow button click for navigating to previous cluster.
     */
    private void dealLeftButton(){
        if(this.currentCluster > 0){
            this.currentCluster--;
            showTable(this.currentCluster);
            updateCurrentVisualizedCluster();
        }
    }

    /**
     * Handles right arrow button click for navigating to next cluster.
     *
     * @param numOfClusters the total number of clusters for navigation bounds
     */
    private void dealRightButton(int numOfClusters){
        if(this.currentCluster < numOfClusters - 1 ){
            this.currentCluster++;
            showTable(this.currentCluster);
            updateCurrentVisualizedCluster();
        }
    }

    /**
     * Updates the TextView showing the currently visualized cluster number.
     */
    private void updateCurrentVisualizedCluster(){
        TextView currentClusterTV = (TextView)this.mainResultView.findViewById(R.id.tv_current_cluster);
        currentClusterTV.setText(String.valueOf(this.currentCluster+1));
    }

    /**
     * Returns a formatted string with the id of the main view.
     * @return a formatted string with the id of the main view.
     */
    public String toString(){
        return  "ID: " + R.layout.fragment_interaction_result;
    }

}