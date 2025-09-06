package com.example.dataclustering.menu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.dataclustering.computing.InteractionActivity;
import com.example.dataclustering.R;
import com.example.dataclustering.exceptions.ApplicationException;
import com.example.dataclustering.networking.ConnectionViewDealer;
import com.example.dataclustering.utils.Operation;

/**
 * An {@link AppCompatActivity} that serves as a menu interface for selecting data clustering sources.
 * Provides users with options to cluster data from different sources and manages
 * the communication with the server regarding the selected option.
 *
 * <p>This activity displays multiple selection cards and handles the transition to the
 * {@link InteractionActivity} after a selection is made.</p>
 *
 * @see AppCompatActivity
 * @see InteractionActivity
 * @see ConnectionViewDealer
 */
public class MenuActivity extends AppCompatActivity {

    /**
     * Manages the connection and communication with the clustering server and the view related to it.
     * Handles message sending and connection lifecycle operations.
     */
    private ConnectionViewDealer connDealer;

    /**
     * The main layout view of this activity, used for displaying error messages and notifications.
     */
    private View menuLayout;

    /**
     * The operation currently handling on the application.
     * @see Operation
     */
    private Operation chosenOperation;

    /**
     * Called when the activity is starting. Initializes the user interface and sets up
     * click listeners for the selection cards and the back button. Also initializes the connection dealer
     * for server communication.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down then this Bundle
     *                                 contains the data it most recently supplied in onSaveInstanceState(Bundle) of the superclass.
     *
     * @see Bundle
     * @see #setContentView(int)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Defining the main interface elements
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // Saving the main layout view.
        this.menuLayout = findViewById(R.id.menu_view);

        // Setting up the Activity result listener.
        ActivityResultLauncher<Intent> menuLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> manageActivityResult(result)
        );

        // Fetching the card view on the screen to set up the click event.
        CardView card1 = (CardView) findViewById(R.id.card_view_cluster_from_file);
        CardView card2 = (CardView) findViewById(R.id.card_view_cluster_from_db);

        // Setting up the click event for the card that deals the Deserialization operation.
        card1.setOnClickListener(
            v -> {
                // Locking the card listener to avoid multiple clicks on the card.
                card1.setEnabled(false);
                card2.setEnabled(false);
                // Setting the chosen operation.
                this.chosenOperation = Operation.DESERIALIZE_DATA;
                // Calling the new respected activity.
                sendCalledActivity(menuLauncher, this.chosenOperation);
            }
        );

        card2.setOnClickListener(
                v -> {
                    // Locking the card listener to avoid multiple clicks on the card.
                    card1.setEnabled(false);
                    card2.setEnabled(false);
                    // Setting the chosen operation.
                    this.chosenOperation = Operation.FETCH_DATA;
                    // Calling the new respected activity.
                    sendCalledActivity(menuLauncher, this.chosenOperation);
                }
        );

        // Setting up the click listener for the back arrow action or gesture.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed(){
                manageOnApplicationErrorClosure(null);
            }
        });

    }

    /**
     * Sends a message to the server indicating the selected operation option and calls the new activity
     * that manages the operation.
     *
     * @param menuLauncher launcher to call the activity with
     * @param operation {@link Operation} chosen
     */
    private void sendCalledActivity(ActivityResultLauncher<Intent> menuLauncher, Operation operation){
        /*
         * Upon sending the message, we call the new activity if it is sent correctly.
         * Otherwise we deal with the error.
         */
        try {
            // Sending the chosen operation on the server.
            this.connDealer.sendMessage(operation.getValue());
            // Calling the interaction activity.
            callInteractionActivity(menuLauncher, this.chosenOperation);
        } catch (ApplicationException e){
            manageOnApplicationErrorClosure(e);
        }
    }

    /**
     * Initiates navigation to the {@link InteractionActivity} where the actual
     * clustering interaction takes place. Creates an explicit intent and starts
     * the new activity passing the functionCode.
     *
     * @param menuLauncher launcher to call the activity with
     * @param operation {@link Operation} chosen
     *
     */
    private void callInteractionActivity(ActivityResultLauncher<Intent> menuLauncher, Operation operation){
        Intent intent = new Intent(this, InteractionActivity.class);
        // Saving the chosen operation in the new activity Intent.
        intent.putExtra("operation", operation);
        // Launching the activity.
        menuLauncher.launch(intent);
    }

    /**
     * Called when the activity will start interacting with the user. Re-enables
     * the selection cards and reinitializes the {@link ConnectionViewDealer} with the current view.
     */
    @Override
    protected void onResume() {
        // Enabling back the activity buttons.
        findViewById(R.id.card_view_cluster_from_file).setEnabled(true);
        findViewById(R.id.card_view_cluster_from_db).setEnabled(true);
        // Recreating the ConnectionViewDealer with the current re-created view.
        this.connDealer = new ConnectionViewDealer(this.menuLayout);
        super.onResume();
    }

    /**
     * Handles application error closure by disconnecting from the server and
     * returning an error result to the calling activity (that will be the home activity).
     *
     * @param error the {@link ApplicationException} that occurred, or {@code null} if no error
     */
    private void manageOnApplicationErrorClosure(ApplicationException error){
        // Disconnecting from the server.
        connDealer.disconnect();
        // Saving the result of the activity as the error occurred. It will be used in the caller activity.
        Intent resultIntent = new Intent();
        resultIntent.putExtra("error", error);
        setResult(RESULT_OK, resultIntent);
        // Closing up the activity.
        finish();
    }

    /**
     * Manages the result returned from the started activity. Handles any errors
     * that might have occurred in the child activity.
     *
     * @param result the {@link ActivityResult} containing data returned from the child activity
     */
    private void manageActivityResult(ActivityResult result){
        if (result.getResultCode() == RESULT_OK) {
            // Fetching the intent of the application returned result.
            Intent data = result.getData();
            // If it has been valorized, an error occurred.
            if (data != null) {
                /**
                 * We define the respective Application Error and we throw it as the result of this activity.
                 * The Application error is a condition that makes it impossible to continue the clustering process.
                 * The main activity will deal with this kind of error.
                 */
                ApplicationException error = (ApplicationException)data.getSerializableExtra("error");
                if (error != null) {
                    // Making the error the value returned by the activity.
                    manageOnApplicationErrorClosure(error);
                }
            }
        }
    }

    /**
     * Returns a formatted string with the id of the main view.
     * @return a formatted string with the id of the main view.
     */
    public String toString(){
        return  "ID: " + R.layout.activity_menu;
    }

}
