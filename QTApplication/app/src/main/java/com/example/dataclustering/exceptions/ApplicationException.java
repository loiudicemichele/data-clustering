package com.example.dataclustering.exceptions;

import android.view.View;

import com.example.dataclustering.utils.DisplayMessage;

import java.io.Serializable;

/**
 * Exception used for errors that occur during application and server communication
 * that are irreversible. These errors typically indicate a critical failure in the
 * communication pipeline that cannot be recovered from in the current context.
 *
 * <p>When an {@code ApplicationException} is thrown, the application must navigate
 * back to the homepage as the current operation cannot continue.</p>
 *
 * <p>This exception implements {@link Serializable} to allow it to be passed between
 * activities via {@link android.content.Intent}.</p>
 */
public class ApplicationException extends Exception implements Serializable {

    /**
     * Constructs a new {@code ApplicationException} with the specified error message.
     *
     * @param errorMessage the detail message describing the error that occurred
     */
    public ApplicationException(String errorMessage){
        super(errorMessage);
    }

    /**
     * Returns a string representation of this exception.
     *
     * @return a string representation containing the exception class name and error message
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
     * @param dialogViewCaller the view used to obtain context for dialog creation
     */
    public void notifyUser(View dialogViewCaller){
        DisplayMessage.makeAlertDialog(dialogViewCaller, this.getMessage());
    }
}
