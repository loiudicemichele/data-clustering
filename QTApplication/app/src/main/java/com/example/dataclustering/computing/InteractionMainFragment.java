package com.example.dataclustering.computing;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.dataclustering.R;
import com.example.dataclustering.exceptions.ApplicationException;
import com.example.dataclustering.exceptions.ServerException;
import com.example.dataclustering.exceptions.UserInputException;
import com.example.dataclustering.networking.ConnectionViewDealer;
import com.example.dataclustering.utils.Operation;

/**
 * A {@link Fragment} that serves as the main interaction interface for Interaction activity.
 * I holds the field to acquire table name and radius for the operations allowed in the Interaction
 * activity.
 *
 * @see InteractionActivity
 */
public class InteractionMainFragment extends Fragment {

    /**
     * The operation currently being performed.
     * @see Operation
     */
    private Operation chosenOperation;

    /**
     * Reference to the parent InteractionActivity for accessing shared resources.
     */
    private InteractionActivity activity;

    /**
     * The main view of the fragment.
     */
    private View interactionMainView;

    /**
     * Called to have the fragment instantiate its user interface view.
     * Initializes the UI based on the chosen operation. It shows the fields related
     * to the chosen operation and sets up click listeners to the buttons on the view.
     *
     * @param inflater the LayoutInflater object that can be used to inflate views
     * @param container the parent view that the fragment's UI should be attached to
     * @param savedInstanceState if non-null, this fragment is being re-constructed from a previous saved state
     * @return the View for the fragment's UI
     */
    public View onCreateView( LayoutInflater inflater,
                              ViewGroup container,
                              Bundle savedInstanceState) {
        // Inflating the main view.
        this.interactionMainView = inflater.inflate(R.layout.fragment_interaction_main, container, false);

        this.activity = (InteractionActivity) getActivity();
        // Fetching the functionCode from the Menu Activity.
        this.chosenOperation = (Operation) this.activity.getIntent().getExtras().getSerializable("operation");

        // Filtering the requested fields on the screen based on the chosen operation.
        // If the operation is "Data fetching" we hide the radius request.
        if ( this.chosenOperation == Operation.FETCH_DATA ){
            // Making the radius requesting layout initially hidden
            LinearLayout radiusRequestLayout = interactionMainView.findViewById(R.id.l_radius_request);
            radiusRequestLayout.setVisibility(View.GONE);
        // Otherwise if it is "Cluster data" we hide the table name
        } else if ( this.chosenOperation == Operation.CLUSTER_DATA ){
            LinearLayout radiusRequestLayout = interactionMainView.findViewById(R.id.l_table_request);
            radiusRequestLayout.setVisibility(View.GONE);
        }

        // Setting up the button click listener.
        Button buttonNext = (Button)interactionMainView.findViewById(R.id.bt_next);
        buttonNext.setOnClickListener(
                v ->{
                        // Disabling the multiples click on the button.
                        buttonNext.setEnabled(false);
                        // Applying the application logic base on the chosen operation.
                        if(this.chosenOperation == Operation.FETCH_DATA) {
                            dealFetchingFromDb();
                        } else if (this.chosenOperation == Operation.CLUSTER_DATA) {
                            dealDataClustering();
                        } else{
                            dealFetchFromFile();
                        }

                }
        );
        return interactionMainView;
    }

    /**
     * Handles the data fetching operation from database.
     * Reads table name, communicates with server, and processes the response.
     * In case an error happens during the communication if it doesn't allow further
     * operation, the activity returns with {@link ApplicationException} exception by calling
     * manageOnApplicationErrorClosure() method. Otherwise the user is informed and the server
     * is synced back to the operation.
     */
    private void dealFetchingFromDb(){
        try{
            // Reading the table name field.
            String tableName = readTableNameFromTextField();
            /*
             * Sending a message to the server, and going back to the main activity if the servers
             * does not respond back.
             */
            this.activity.getConnectionDealer().sendMessage(tableName);
            // Reading the server result
            String result = (String) this.activity.getConnectionDealer().receiveMessage();
            if (!result.equals("OK")){
                // A server exception occurred, we notify the user.
                throw new ServerException(result);
            }
            // Passing the computed data string received from the server to the InteractionDataFragment to deal with the results.
            passTableDataToOtherFragments((String) this.activity.getConnectionDealer().receiveMessage());
            this.activity.unlockDataNavigation();
        } catch (UserInputException e) {
            e.notifyUser(this.interactionMainView);
        } catch (ServerException e) {
            e.notifyUser(this.interactionMainView);
            try{
                // Syncing back the server to the Fetch data activity.
                this.activity.getConnectionDealer().sendMessage(Operation.FETCH_DATA.getValue());
            } catch (ApplicationException appError){ this.activity.manageOnApplicationErrorClosure(appError); }
        } catch (ApplicationException e) { this.activity.manageOnApplicationErrorClosure(e); }
        // Making the "next" button clickable again.
        this.interactionMainView.findViewById(R.id.bt_next).setEnabled(true);
    }

    /**
     * Handles the data clustering operation.
     * Reads radius value, communicates with server, and processes clustering results.
     * In case an error happens during the communication if it doesn't allow further
     * operation, the activity returns with {@link ApplicationException} exception by calling
     * manageOnApplicationErrorClosure() method. Otherwise the user is informed and the server
     * is synced back to the operation.
     */
    private void dealDataClustering(){
        try {
            // Reading the radius from the input field.
            Double radius = readRadiusFromTextField();
            /**
             * Sending a message to the server, and going back to the main activity if the servers
             * does not respond back.
             */
            this.activity.getConnectionDealer().sendMessage(radius);
            // Reading the computed results.
            String result = (String) this.activity.getConnectionDealer().receiveMessage();
            if(!result.equals("OK")){
                // A server exception occurred, we notify the user.
                throw new ServerException(result);
            }
            // Fetching the data and sending them to the result activity.
            Integer numOfClusters = (Integer)this.activity.getConnectionDealer().receiveMessage();
            String clusters = (String)this.activity.getConnectionDealer().receiveMessage();
            passClustersToOtherFragments( numOfClusters, clusters );

            // Making the serialization operation with the data acquired from these operations.
            // It shouldn't block the data visualization.
            try {
                this.saveClusteredData();
            } catch (ServerException e) {
                e.notifyUser(this.interactionMainView);
            }
            // Unlocking the new fragment to see the results.
            this.activity.unlockResultNavigation();
        } catch (UserInputException e) {
            e.notifyUser(this.interactionMainView);
        } catch (ServerException e){
            e.notifyUser(this.interactionMainView);
            // Synchronizing the server operation to repeat the data clustering
            try{
                // Syncing back the server to the Fetch data activity.
                this.activity.getConnectionDealer().sendMessage(Operation.CLUSTER_DATA.getValue());
            } catch (ApplicationException appError){ this.activity.manageOnApplicationErrorClosure(appError); }
        } catch (ApplicationException e) { this.activity.manageOnApplicationErrorClosure(e); }
        // Making the "next" button clickable again.
        this.interactionMainView.findViewById(R.id.bt_next).setEnabled(true);
    }

    /**
     * Reads and validates the table name from the text field.
     *
     * @return the validated table name
     * @throws UserInputException if the table name is empty or contains spaces
     */
    private String readTableNameFromTextField() throws UserInputException{
        TextView tableNameTV = (TextView) this.interactionMainView.findViewById(R.id.tv_table_name);
        String tableName = tableNameTV.getText().toString();
        if (tableName.isEmpty() || tableName.contains(" ")){
            throw new UserInputException(getString(R.string.valid_table_name));
        }
        return tableName;
    }

    /**
     * Reads and validates the radius value from the text field.
     *
     * @return the validated radius value as Double
     * @throws UserInputException if the radius field is empty or contains invalid format
     */
    private Double readRadiusFromTextField() throws UserInputException{
        // Fetching the radius text view on the screen.
        TextView radiusTV = (TextView) this.interactionMainView.findViewById(R.id.tv_radius);
        // Making sure it is not empty.
        if(radiusTV.getText().toString().isEmpty()){
            // If it is we throw a an exception.
            throw new UserInputException(getString(R.string.must_have_value_radius));
        }
        // Trying to cast the value to a double.
        try{
            // Returning the converted value.
            return Double.parseDouble(radiusTV.getText().toString());
        } catch (NumberFormatException e) {
            // If it couldn't be converted we raise an exception.
            throw new UserInputException(getString(R.string.must_be_double));
        }
    }

    /**
     * Handles the fetch from file operation (deserialization).
     * Reads both table name and radius, communicates with server, and processes results.
     */
    private void dealFetchFromFile(){
        try {
            // Reading both radius and table name values.
            Double radius = readRadiusFromTextField();
            String tableName = readTableNameFromTextField();

            // Sending those information to the server.
            this.activity.getConnectionDealer().sendMessage(tableName);
            this.activity.getConnectionDealer().sendMessage(radius);

            // Acquiring the computation results.
            String result = (String) this.activity.getConnectionDealer().receiveMessage();
            if(result.equals("OK")){
                result = (String)this.activity.getConnectionDealer().receiveMessage();
            } else{
                throw new ServerException(result);
            }
            // Passing the computed result to the result activity unlocking it.
            passClusterCentroidToOtherFragments(result);
            this.activity.unlockResultNavigation();
        } catch (UserInputException e) {
            e.notifyUser(this.interactionMainView);
        } catch (ServerException e) {
            e.notifyUser(this.interactionMainView);
            try{
                // Syncing back the server to the Fetch from file activity.
                this.activity.getConnectionDealer().sendMessage(Operation.DESERIALIZE_DATA.getValue());
            } catch (ApplicationException appError){ this.activity.manageOnApplicationErrorClosure(appError); }
        } catch (ApplicationException e) {
            this.activity.manageOnApplicationErrorClosure(e);
        }
        // Making the "next" button clickable again.
        this.interactionMainView.findViewById(R.id.bt_next).setEnabled(true);
    }

    /**
     * Passes table data to other fragments via the activity's intent.
     *
     * @param value the table data to pass
     */
    private void passTableDataToOtherFragments(String value){
        this.activity.getIntent().putExtra("tableName", value);
    }

    /**
     * Passes clustering results to other fragments via the activity's intent.
     *
     * @param numOfClusters the number of clusters generated
     * @param clusters the cluster data as a string
     */
    private void passClustersToOtherFragments(int numOfClusters, String clusters){
        this.activity.getIntent().putExtra("numOfClusters", numOfClusters);
        this.activity.getIntent().putExtra("clusters", clusters);
    }

    /**
     * Passes cluster centroid data to other fragments via the activity's intent.
     *
     * @param value the centroid data to pass
     */
    private void passClusterCentroidToOtherFragments(String value){
        this.activity.getIntent().putExtra("centroids", value);
    }

    /**
     * Saves the clustered data by requesting serialization from the server.
     *
     * @throws ServerException if the server responds with an error
     * @throws ApplicationException if there's a communication error with the server
     */
    private void saveClusteredData() throws ServerException, ApplicationException{
        ConnectionViewDealer connDealer = this.activity.getConnectionDealer();
        connDealer.sendMessage(Operation.SERIALIZE_DATA.getValue());
        String result = (String)connDealer.receiveMessage();
        if(!result.equals("OK")) throw new ServerException(result);
    }

    /**
     * Returns a formatted string with the id of the main view.
     * @return a formatted string with the id of the main view.
     */
    public String toString(){
        return  "ID: " + R.layout.fragment_interaction_main;
    }

}
