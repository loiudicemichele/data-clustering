package com.example.dataclustering.homepage;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.dataclustering.R;
import com.example.dataclustering.exceptions.UserInputException;
import com.example.dataclustering.utils.DisplayMessage;

/**
 * A {@link Fragment} that provides user interface for configuring server connection settings.
 * Allows users to input and validate IPv4 address and port number for establishing connections
 * to the clustering server. Implements input validation and error handling for user-provided
 * network configuration.
 *
 * @see Fragment
 * @see UserInputException
 */
public class SettingsFragment extends Fragment {

    /**
     * {@link SharedPreferences} key name associated to settings stored data.
     */
    private static final String PREFS_NAME = "ServerSettings";

    /**
     * {@link SharedPreferences} key name associated with the last saved ip address in the device memory.
     */
    private static final String IP_PREFS_KEY = "last_memorized_ip";

    /**
     * {@link SharedPreferences} key name associated with the last saved port address in the device memory.
     */
    private static final String PORT_PREFS_KEY = "last_memorized_port";

    /**
     * The IPv4 address string for server connection.
     */
    private String ipv4;

    /**
     * The port number for server connection.
     */
    private int port;

    /**
     * Called to have the fragment instantiate its user interface view. Inflates the settings
     * layout and initializes all interactive components including save button and back navigation.
     *
     * @param inflater The {@link LayoutInflater} object that can be used to inflate any views
     *                 in the fragment
     * @param container If non-null, this is the parent view that the fragment's UI should be
     *                  attached to
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a
     *                           previous saved state
     * @return Return the {@link View} for the fragment's UI, or {@code null}
     *
     * @see View
     * @see Bundle
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflating the Main view of the Settings Fragment.
        View settingsView =  inflater.inflate(R.layout.fragment_settings_layout, container, false);

        // Setting up a click listener on the saving button.
        Button saveSettingsButton = (Button)settingsView.findViewById(R.id.btn_save_settings);
        saveSettingsButton.setOnClickListener(
              v ->  {
                  try{
                      updateConnectionSettings();
                  } catch(UserInputException e){
                      e.notifyUser( settingsView );
                  }
              }
        );

        // Setting up a back button click listener to close the settings drawer.
        ImageButton backArrow = (ImageButton)settingsView.findViewById(R.id.btn_back_settings);
        backArrow.setOnClickListener(
            v -> closeDrawerWithBackArrow()
        );
        return settingsView;
    }

    /**
     * Validates whether the provided string represents a valid IPv4 address format.
     * Uses regular expression pattern matching to verify the address structure.
     *
     * @param ip the IP address string to validate
     * @return {@code true} if the input string matches IPv4 format, {@code false} otherwise
     *
     */
    private boolean isValidIpV4(String ip){
        // String regex that defines the ip patterns.
        String ipPattern =
                "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)(\\.|$)){4}$";
        return ip.matches(ipPattern);
    }

    /**
     * Validates whether the provided port number is correct.
     * Valid ports range from 1 to 65534.
     *
     * @param port the port number to validate
     * @return {@code true} if the port is within valid range, {@code false} otherwise
     *
     */
    private boolean isValidPort(int port){
        return port >= 0 && port <= 65535;
    }


    /**
     * Takes the settings from the layouts, validates them and eventually calls {@link #saveSettings()} to
     * save them in the device memory.
     *
     * @throws UserInputException error thrown when the checks on the settings fields fails.
     */
    public void updateConnectionSettings() throws UserInputException{
        EditText ipTextView = (EditText) getView().findViewById(R.id.etIpv4);
        EditText portTextView = (EditText) getView().findViewById(R.id.etPort);

        String ipv4 = ipTextView.getText().toString();
        int port;
        try{
            port = Integer.parseInt(portTextView.getText().toString());
        } catch(NumberFormatException e){
            throw new UserInputException(getContext().getString(R.string.not_valid_port_number));
        }
        if(ipv4.isEmpty()) throw new UserInputException(getContext().getString(R.string.ip_field_not_empty));
        if(!isValidIpV4(ipv4)) throw new UserInputException(getContext().getString(R.string.not_a_valid_ip));
        if(!isValidPort(port)) throw new UserInputException(getContext().getString(R.string.not_valid_port_number));

        this.ipv4 = ipv4;
        this.port = port;
        saveSettings();
        this.notifySettingsChange();
    }

    /**
     * Returns the currently configured IPv4 address for server connection.
     *
     * @return the IPv4 address string
     */
    public String getIpAddress(){
        return this.ipv4;
    }

    /**
     * Returns the currently configured port number for server connection.
     *
     * @return the port number
     */
    public int getPort() {
        return this.port;
    }

    /**
     * Closes the navigation drawer when the back arrow button is pressed.
     */
    private void closeDrawerWithBackArrow(){
        DrawerLayout mainDrawer = getActivity().findViewById(R.id.drawer_layout);
        mainDrawer.closeDrawer(GravityCompat.START);
    }

    /**
     * Notifies the user on the current Fragment interface of the change happened.
     * The notification is dealt throughout a {@link Toast}
     */
    private void notifySettingsChange() {
        // Message upon settings changed
        String message = getActivity().getString(R.string.ip_set) + this.getIpAddress()
                + "\n" + getActivity().getString(R.string.port_set) + this.getPort();
        DisplayMessage.makeToastMessage(getView() ,message);
    }

    /**
     * When invoked it access the {@link SharedPreferences} and tries to load the last saved settings.
     * If not settings are saved, throws an exception.
     *
     * @throws UserInputException error thrown when no settings configuration has been saved before.
     */
    public void loadLastServerSettings() throws UserInputException {
        Activity activity = this.getActivity();
        SharedPreferences prefs = activity.getSharedPreferences(this.PREFS_NAME, activity.MODE_PRIVATE);
        String lastIp = prefs.getString(this.IP_PREFS_KEY, null);
        int lastPort = prefs.getInt(this.PORT_PREFS_KEY, 0);

        if (!(lastIp == null) && lastPort > 0) {
            this.ipv4 = lastIp;
            this.port = lastPort;
        } else throw new UserInputException(getString(R.string.no_settings_saved));

    }

    /**
     * Using {@link SharedPreferences} saves the parameters sets in {@link #IP_PREFS_KEY} e {@link #PORT_PREFS_KEY} in
     * the device memory.
     */
    private void saveSettings(){
        Activity activity = this.getActivity();
        SharedPreferences prefs = activity.getSharedPreferences(this.PREFS_NAME, activity.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(this.IP_PREFS_KEY, this.ipv4);
        editor.putInt(this.PORT_PREFS_KEY, this.port);
        editor.apply();
    }

    /**
     * Returns a formatted string with the connection parameters.
     * @return a formatted string with the connection parameters.
     */
    public String toString(){
        return "Settings Connection Parameters: " + this.ipv4 + ":" + this.port;
    }

}
