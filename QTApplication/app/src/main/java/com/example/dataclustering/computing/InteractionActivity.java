package com.example.dataclustering.computing;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.dataclustering.R;
import com.example.dataclustering.exceptions.ApplicationException;
import com.example.dataclustering.networking.ConnectionViewDealer;
import com.example.dataclustering.utils.Operation;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Main activity for handling user interactions.
 * Manages navigation between different fragments, sets up the button for exiting the current activity
 * and synchronizes the server between the operations.
 */
public class InteractionActivity extends AppCompatActivity {

    /**
     * Manages the connection and communication with the server.
     */
    private ConnectionViewDealer connDealer;

    /**
     * {@link InteractionMainFragment} Fragment instance for main interaction and input operations.
     * Attached to the home bottom navigation view.
     */
    private Fragment mainFragment;

    /**
     * {@link InteractionDataFragment} Fragment instance for data displaying fragment.
     * Attached to the data bottom navigation view.
     */
    private Fragment dataFragment;

    /**
     * {@link InteractionResultFragment} Fragment instance for data operation's result fragment.
     * Attached to the result bottom navigation view.
     */
    private Fragment resultFragment;

    /**
     * Bottom navigation view for switching between fragments.
     */
    private BottomNavigationView navView;

    /**
     * Called when the activity is starting. Initializes the UI which will be containing the other fragments.
     * It also manages the top Menu button and the bottom navigation view interactions.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down then this Bundle
     *                           contains the data it most recently supplied in onSaveInstanceState(Bundle) of the superclass.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializing the main view container of the other fragments.
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interaction);
        // Initializing the object to deal with the server interaction.
        this.connDealer = new ConnectionViewDealer(findViewById(R.id.interaction_view));

        // Setting up the initial states of the Main and Data fragment.
        this.mainFragment = new InteractionMainFragment();
        this.dataFragment = new InteractionDataFragment();
        // Fetching the chosen operation.
        Operation chosenOperation = getCurrentOperation();
        /**
         *  The result fragment is decided based on the current operation, if the operation is data clustering
         *  from DB then the resultFragment will be an instance of the InstructionResultFragment, otherwise it
         *  will be an InteractionFileResultFragment.
         */
        if(chosenOperation == Operation.FETCH_DATA) this.resultFragment = new InteractionResultFragment();
        else this.resultFragment = new InteractionFileResultFragment();

        // Setting up the navigation view.
        navView = (BottomNavigationView) findViewById(R.id.bottom_nav);
        // Initializing the navigation listener.
        setUpNavigationView();
        // Loading the main fragment as the first activity that the user will be interacting with.
        loadInitialFragment();

        // Setting up the click listener for the back action.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed(){
                // On back pressed we go back to the previous activity and synchronize the server.
                Operation currentOperation = getCurrentOperation();
                synchronizeServer(currentOperation);
                finish();
            }
        });

        // The home button will have the same behaviour of back arrow action.
        ImageButton backArrow = (ImageButton) findViewById(R.id.btn_menu);
        backArrow.setOnClickListener(
                v -> {
                    backArrow.setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
        );

    }

    /**
     * Retrieves the connection dealer instance for server communication to the other fragments
     * in the same activity.
     *
     * @return the ConnectionViewDealer instance
     */
    ConnectionViewDealer getConnectionDealer(){
        return this.connDealer;
    }

    /**
     * Sets up the bottom navigation view listener.
     * This methods sets up the click listener for each item in the navigation view.
     */
    private void setUpNavigationView(){
        navView.setOnItemSelectedListener(item -> {
                if(item.getItemId() == R.id.nav_main){
                    replaceFragment( this.mainFragment );
                    return true;
                }
                else if (item.getItemId() == R.id.nav_data){
                    replaceFragment( this.dataFragment );
                    return true;
                }
                else if(item.getItemId() == R.id.nav_result){
                    replaceFragment( this.resultFragment );
                    return true;
                }
                else return false;
            }
        );
    }

    /**
     * Replaces the current visible fragment with the specified fragment.
     *
     * @param frag the fragment to display
     */
    void replaceFragment(Fragment frag){
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, frag)
                .commit();
    }

    /**
     * Loads the initial fragment {@link InteractionMainFragment} when the activity starts.
     */
    private void loadInitialFragment(){
        replaceFragment(this.mainFragment);
    }

    /**
     * Adds a navigation item to the bottom navigation view with animation.
     *
     * @param itemId the resource ID of the navigation item to add
     */
    private void addNavigationItem(int itemId) {
        // Getting the menu associated to the navigation view.
        Menu menu = navView.getMenu();
        // Getting the item that we want to add to the navigation view.
        MenuItem menuItem = menu.findItem(itemId);

        if (menuItem != null) {
            menuItem.setVisible(true);

            // Creating a fade animation to the view associated with the item.
            View itemView = navView.findViewById(itemId);
            if (itemView != null) {
                itemView.setScaleX(0.7f);
                itemView.setScaleY(0.7f);
                itemView.setAlpha(0f);
                itemView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(1f)
                        .setDuration(300)
                        .start();
            }
        }
        // Setting the viewed item to the new added item.
        navView.setSelectedItemId(itemId);
    }

    /**
     * Unlocks data navigation by making the data fragment accessible.
     * Synchronizes the server state for data fetching operation.
     */
    void unlockDataNavigation() {
        addNavigationItem(R.id.nav_data);
        this.navView.getMenu().findItem(R.id.nav_result).setVisible(false);
        try{
            // Syncing back the server to the Fetch data activity.
            this.connDealer.sendMessage(Operation.FETCH_DATA.getValue());
        } catch (ApplicationException appError){ this.manageOnApplicationErrorClosure(appError); }
    }

    /**
     * Unlocks result navigation by making the result fragment accessible.
     * Handles server synchronization based on the current operation type.
     * The server must be synchronized in order to make the user repeat the same action
     * just performed.
     */
    void unlockResultNavigation() {
        // Unlocking the Result item.
        addNavigationItem(R.id.nav_result);
        try{
            /**
             * Sending to the server the operation we want to repeat based on the one that has been completed
             */
            if(this.getCurrentOperation() == Operation.DESERIALIZE_DATA){
                this.connDealer.sendMessage(Operation.DESERIALIZE_DATA.getValue());
            } else if(this.getCurrentOperation() == Operation.CLUSTER_DATA){
                /**
                 * If a clustering computation was completed we set back the main user UI
                 * to perform a new Data fetching operation
                 */
                restartDataFetchingActivity();
                this.setCurrentOperation(Operation.FETCH_DATA);
                this.connDealer.sendMessage(Operation.FETCH_DATA.getValue());
            }
            // Catching all the blocking error situations.
        } catch (ApplicationException e) {
            this.manageOnApplicationErrorClosure(e);
        }
    }

    /**
     * Unlocks radius input functionality and switches to clustering operation.
     * Synchronizes the server for clustering operation.
     */
    void unlockRadiusInput(){
        try {
            this.connDealer.sendMessage(Operation.CLUSTER_DATA.getValue() );
        } catch (ApplicationException e) {
            manageOnApplicationErrorClosure(e);
        }
        this.navView.setSelectedItemId(R.id.nav_main);
        this.setCurrentOperation(Operation.CLUSTER_DATA);
    }

    /**
     * Synchronizes the server state based on the current operation.
     * Ensures the server is in the correct state when navigating or exiting an activity.
     *
     * @param currentOperation the current operation being performed
     */
    void synchronizeServer(Operation currentOperation){
        if (currentOperation == Operation.SHOWING_RESULT) return;
        /*
         * In case the user exits on Deserialize data operation the server must acquire that data.
         * Therefore two synchronize messages must be sent.
         */
        try{
            if(currentOperation == Operation.DESERIALIZE_DATA){
                this.connDealer.sendMessage("SYNCHRONIZE MESSAGE");
            }
            this.connDealer.sendMessage("SYNCHRONIZE MESSAGE");
            // Clearing the buffer from error messages.
            String serverSyncError = (String)this.connDealer.receiveMessage();
            Log.d("ServerSyncError", serverSyncError);
        } catch (ApplicationException e) {
            manageOnApplicationErrorClosure(e);
        }
    }

    /**
     * Sets the current operation in the activity's intent.
     *
     * @param operation the operation to set as current
     */
    void setCurrentOperation(Operation operation){
        getIntent().putExtra("operation", operation);
    }

    /**
     * Retrieves the current operation from the activity's intent.
     *
     * @return the current operation
     */
    Operation getCurrentOperation(){
        return (Operation)getIntent().getSerializableExtra("operation");
    }

    /**
     * Handles application error closure by returning error information to the calling activity.
     * <p>This method is invoked when the activity results in a blocking error. The activity should
     * return to the calling one with the error occurred.</p>
     *
     * @param error the ApplicationException that occurred
     */
    void manageOnApplicationErrorClosure(ApplicationException error){
        Intent resultIntent = new Intent();
        resultIntent.putExtra("error", error);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    /**
     * Restores the data fetching activity UI state by showing table layout and hiding radius layout.
     */
    private void restartDataFetchingActivity(){
        View tableLayout = this.mainFragment.getView().findViewById(R.id.l_table_request);
        View radiusLayout = this.mainFragment.getView().findViewById(R.id.l_radius_request);
        tableLayout.setVisibility(View.VISIBLE);
        radiusLayout.setVisibility(View.GONE);

    }

    /**
     * Called when the activity will start interacting with the user.
     * Re-enables the back arrow button.
     */
    @Override
    protected void onResume() {
        findViewById(R.id.btn_menu).setEnabled(true);
        super.onResume();
    }

    /**
     * Returns a formatted string with the id of the main view.
     * @return a formatted string with the id of the main view.
     */
    public String toString(){
        return  "ID: " + R.layout.activity_interaction;
    }

}
