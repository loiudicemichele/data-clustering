package com.example.dataclustering.homepage;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.dataclustering.exceptions.ApplicationException;
import com.example.dataclustering.exceptions.UserInputException;
import com.example.dataclustering.menu.MenuActivity;
import com.example.dataclustering.R;
import com.example.dataclustering.networking.ConnectionViewDealer;


/**
 * Main activity serving as the home screen of the application.
 * Provides navigation to settings via a drawer layout and initiates
 * the clustering process through connection to a server.
 *
 * @extends AppCompatActivity to instantiate a user interface.
 */
public class HomeActivity extends AppCompatActivity {

    /**
     * Layout of the frame Settings that appears on setting button click.
     */
    private FrameLayout settingsLayout;

    /**
     *  Layout of the main content in the Home Activity.
     */
    private View homeLayout;

    /**
     * {@link SettingsFragment} instance to initialize the Settings Fragment.
     */
    private SettingsFragment settingsInfo;

    /**
     * {@link ConnectionViewDealer} instance that manages connections and views with the server.
     */
    private ConnectionViewDealer connDealer;


    /**
     * Called when the application is starting. Overrides the {@link android.app.Activity} {@code onCreate()}
     * by calling the super implementation and initializing all the attributes component and the
     * {@code Start Clustering button}, {@code Settings button}, {@code Back pressed arrow}, {@code Activity result} click listeners.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down then this Bundle
     *                           contains the data it most recently supplied in onSaveInstanceState(Bundle) of the superclass.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Defining the main interface elements
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        // Initializing home attributes:

        // Main drawer Layout.
        DrawerLayout drawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        // Settings Frame in main layout.
        this.settingsLayout = (FrameLayout) findViewById(R.id.frame_settings);
        // Home layout.
        this.homeLayout = (View) findViewById(R.id.main_view);

        // Initializing the settings layout without showing it on the screen until the settings card view is pressed.
        this.settingsInfo = initSettingsLayout();

        // Setting up the click listener for the Settings card view.
        CardView cardViewSettings = findViewById(R.id.card_view_settings);
        cardViewSettings.setOnClickListener(
                v -> showSettingsDrawer(drawerLayout)
        );

        // Setting up the click listener for the back action.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed(){
                if(drawerLayout.isDrawerOpen(GravityCompat.START)){
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
            }
        });

        // Setting the up new application launcher & listener for the new application launched result's
        ActivityResultLauncher<Intent> menuLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> manageActivityResult(result)
        );

        // Settings up the click listener for the Clustering button.
        Button btnStartClustering = findViewById(R.id.start_clustering_btn);
        btnStartClustering.setOnClickListener(
                v -> {
                    btnStartClustering.setEnabled(false);
                    try{
                        settingsInfo.loadLastServerSettings();
                        // Upon connection, we initialize the new Activity throughout a callback function.
                        connDealer.connect(settingsInfo.getIpAddress(), settingsInfo.getPort(),
                                () -> callMenuView(menuLauncher), () -> btnStartClustering.setEnabled(true) );
                    } catch (UserInputException e){
                        e.notifyUser(this.homeLayout);
                        btnStartClustering.setEnabled(true);
                    }
                }
        );

    }


    /**
     * Initialize the settings layout View instantiating the {@link SettingsFragment} without showing it
     * on screen until the settings button is pressed.
     *
     * @return settingsInfo the initialized Settings Fragment.
     */
    private SettingsFragment initSettingsLayout() {
        SettingsFragment settingsInfo = new SettingsFragment();
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_settings, settingsInfo)
                .commit();
        return settingsInfo;
    }

    /**
     * Checks if the Settings Layout is shown on the screen, in case it is not, it makes it visible.
     *
     * @param drawer the {@code DrawerLayout} instance of the layout to show on the screen.
     */
    private void showSettingsDrawer(DrawerLayout drawer){
        if (drawer != null) {
            drawer.openDrawer(GravityCompat.START);
        }
        settingsLayout.setVisibility(View.VISIBLE);
    }

    /**
     * Instantiate a new {@link Intent} method and start the menu Activity.
     *
     * @param menuLauncher Launcher for calling {@link MenuActivity} with an expected activity result.
     */
    private void callMenuView(ActivityResultLauncher<Intent> menuLauncher){
        ((Button)findViewById(R.id.start_clustering_btn)).setEnabled(true);
        Intent intent = new Intent(this, MenuActivity.class);
        menuLauncher.launch(intent);
    }

    /**
     * Deals the view reconstruction after the user has pause the application. It reconstruct the connection
     * {@link ConnectionViewDealer} object with the new view.
     */
    @Override
    protected void onResume() {
        // Initializing the Connection Viewer.
        this.connDealer = new ConnectionViewDealer(this.homeLayout);
        super.onResume();
    }

    /**
     * Manages the result returned from the started (Menu) activity. Handles any blocking errors
     * that might have occurred in the application.
     *
     * @param result the {@link ActivityResult} containing data returned from the child activity
     */
    private void manageActivityResult(ActivityResult result){
        if (result.getResultCode() == RESULT_OK) {
            Intent data = result.getData();
            // If an error was thrown.
            if (data != null) {
                // We deal it by showing the alert dialog related to the error.
                ApplicationException error = (ApplicationException)data.getSerializableExtra("error");
                if (error != null) {
                    error.notifyUser(this.homeLayout);
                }
            }
        }
    }

    /**
     * Returns a formatted string with the id of the main view.
     * @return a formatted string with the id of the main view.
     */
    public String toString(){
        return  "ID: " + R.layout.activity_home;
    }

}