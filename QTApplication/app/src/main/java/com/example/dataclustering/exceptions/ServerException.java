package com.example.dataclustering.exceptions;

import android.app.AlertDialog;
import android.view.View;

import com.example.dataclustering.utils.DisplayMessage;

/**
 * A custom exception class that represents errors occurring during server communication operations.
 * Extends {@link Exception} to provide specialized error handling for server-related issues
 * and includes user notification capabilities through Android dialog displays.
 *
 * <p>This exception is typically thrown when:
 * <ul>
 *   <li>Server connection failures occur</li>
 *   <li>Message transmission/reception fails</li>
 * </ul>
 * </p>
 *
 * extends Exception
 *
 * @see Exception
 * @see AlertDialog
 * @see View
 */
public class ServerException extends Exception {

    /**
     * Constructs a new {@code ServerException} with the specified error message.
     * The message should describe the specific server-related error that occurred.
     *
     * @param errorMessage the detail message describing the server error condition
     */
    public ServerException(String errorMessage){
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
     * Displays an error dialog to the user notifying it of the server exception.
     * Uses the {@link DisplayMessage} object to generate a {@link android.app.Dialog} with a custom
     * theme to present the error message with an acknowledgment button.
     *
     * @param dialogViewCaller the view providing the context for dialog creation and display.
     */
    public void notifyUser(View dialogViewCaller){
        DisplayMessage.makeAlertDialog(dialogViewCaller, this.getMessage());
    }

}
