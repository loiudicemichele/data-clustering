package com.example.dataclustering.utils;

import android.app.AlertDialog;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.dataclustering.R;

/**
 * A utility class for displaying various types of messages and notifications to the user.
 * Provides static methods for creating toast messages, error notifications, loading indicators,
 * and alert dialogs with consistent styling throughout the application.
 *
 * <p>This class handles the creation and configuration of different message types:
 * <ul>
 *   <li>Informational toast messages</li>
 *   <li>Error toast messages</li>
 *   <li>Loading indicators with animation</li>
 *   <li>Alert dialogs for important notifications</li>
 * </ul>
 * </p>
 */
public class DisplayMessage {

    /**
     * Creates and displays an informational toast message at the bottom of the screen.
     * The message is associated to {@code toast_info_layout}.
     *
     * @param view the view used to obtain context for toast creation
     * @param text the error text content to display in the toast
     * @return the created Toast object
     *
     * @see Toast
     */
    public static Toast makeToastMessage(View view, String text){
        // Defining the toast view.
        View toastMessageView = LayoutInflater.from(view.getContext()).inflate(R.layout.toast_info_layout,null);

        // Getting the EditText and setting the error message.
        TextView tvInfoToast = toastMessageView.findViewById(R.id.toast_info_text);
        tvInfoToast.setText(text);

        // Creating the Toast on the screen
        Toast toast = new Toast(view.getContext());
        toast.setView(toastMessageView);
        toast.setGravity(Gravity.BOTTOM, 0, 0);
        toast.show();
        return toast;
    }

    /**
     * Creates and displays an error toast message at the bottom of the screen.
     * The message is associated to {@code toast_error_layout}.
     *
     * @param view the view used to obtain context for toast creation
     * @param text the error text content to display in the toast
     * @return the created Toast object
     *
     * @see Toast
     */
    public static Toast makeToastError(View view ,String text){
        // Defining the toast view.
        View toastView = LayoutInflater.from(view.getContext()).inflate(R.layout.toast_error_layout, null);

        // Getting the EditText and setting the error message.
        TextView tvError = toastView.findViewById(R.id.toast_error_text);
        tvError.setText(text);

        // Creating the Toast on the screen
        Toast errorToast = new Toast(view.getContext());
        errorToast.setGravity(Gravity.BOTTOM, 0, 0);
        errorToast.setView((toastView));
        errorToast.show();
        return errorToast;
    }

    /**
     * Creates and displays a loading toast message with animated progress indicator at the top of the screen.
     * The message is associated to {@code toast_waiting_layout}.
     *
     * @param view the view used to obtain context for toast creation
     * @param text the text content to display in the loading toast
     * @return the created Toast object
     *
     * @see Toast
     */
    public static Toast makeToastLoading(View view ,String text){
        // Text view of the toast initialization.
        View toastLoadingView = LayoutInflater.from(view.getContext()).inflate(R.layout.toast_waiting_layout,null);

        TextView tvWaitingToast = toastLoadingView.findViewById(R.id.toast_waiting_text);
        tvWaitingToast.setText(text);

        // Progress bar loading object initialization.
        ProgressBar progressBar = toastLoadingView.findViewById(R.id.progress_bar);
        Animation rotateAnimation = AnimationUtils.loadAnimation(view.getContext(), R.anim.anim_rotate);
        progressBar.startAnimation(rotateAnimation);

        // Toast initialization.
        Toast toast = new Toast(view.getContext());
        toast.setView(toastLoadingView);
        toast.setGravity(Gravity.TOP, 0, 0);
        toast.show();
        return toast;
    }

    /**
     * Creates and displays an alert dialog for important error or information messages.
     *
     * @param view the view used to obtain context for dialog creation
     * @param text the message content to display in the dialog
     *
     * @see AlertDialog
     */
    public static void makeAlertDialog(View view, String text){
        AlertDialog dialog = new AlertDialog.Builder(view.getContext(), R.style.AlertDialogTheme)
                .setTitle(view.getContext().getString(R.string.error))
                .setMessage(text)
                .setPositiveButton(view.getContext().getString(R.string.ok), (d,which) -> d.dismiss() )
                .setCancelable(true)
                .create();
        dialog.show();
    }

    /**
     * Returns a string representing the class name.
     * @return a string representing the class name.
     */
    public String toString(){
        return "DisplayMessage Class";
    }
}
