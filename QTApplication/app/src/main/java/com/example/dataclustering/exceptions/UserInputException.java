package com.example.dataclustering.exceptions;

import android.view.View;
import android.widget.Toast;

import com.example.dataclustering.utils.DisplayMessage;

/**
 * A custom exception class that represents errors related to invalid user input operations.
 * Extends {@link Exception} to provide specialized error handling for user input validation
 * failures and includes user notification capabilities through Android toast displays.
 *
 * <p>This exception is typically thrown when:
 * <ul>
 *   <li>Invalid IP address format is provided</li>
 *   <li>Port numbers are outside valid ranges</li>
 *   <li>Required input fields are empty or malformed</li>
 *   <li>Input validation rules are violated</li>
 * </ul>
 * </p>
 *
 * <p>Includes built-in user interface components for displaying error information
 * to the end-user in a non-intrusive toast notification format.</p>
 *
 * @see Exception
 * @see Toast
 * @see View
 */
public class UserInputException extends Exception {

    /**
     * Constructs a new {@code ServerException} with the specified error message.
     * The message should describe the specific server-related error that occurred.
     *
     * @param errorMessage the detail message describing the server error condition
     */
    public UserInputException(String errorMessage){
        super(errorMessage);
    }

    /**
     * Returns a string representation of this exception.
     *
     * @return a string representation of this exception.
     */
    @Override
    public String toString() {
        return super.toString();
    }

    /**
     * Displays a toast notification to the user indicating the input validation error.
     * Uses a custom toast layout defined in {@code R.layout.toast_error_layout}.
     *
     * @param toastViewCaller the view providing the context for toast creation and display
     */
    public void notifyUser(View toastViewCaller){
        DisplayMessage.makeToastError(toastViewCaller, this.getMessage());
    }

}
