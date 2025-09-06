package com.example.dataclustering.networking;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import com.example.dataclustering.R;
import com.example.dataclustering.exceptions.ApplicationException;
import com.example.dataclustering.utils.DisplayMessage;

/**
 * A utility class that manages the connection between the Android UI and the {@link SocketConnection} class.
 * Acts as a bridge between the user interface components and the underlying {@link SocketConnection},
 * providing toast notifications for connection events and error handling.
 *
 * <p>This class handles the complete lifecycle of server connections including:
 * <ul>
 *   <li>Establishing and closing connections</li>
 *   <li>Sending and receiving messages</li>
 *   <li>Displaying user feedback via toast notifications</li>
 *   <li>Converting socket errors into appropriate application exceptions</li>
 * </ul>
 * </p>
 *
 * @see SocketConnection
 * @see ApplicationException
 */
public class ConnectionViewDealer{

    /**
     * The singleton instance of {@link SocketConnection} used for all network communications.
     * Shared across all instances of {@code ConnectionViewDealer} to maintain a single connection.
     */
    private static SocketConnection socketConnection;

    /**
     * The parent view component used for context and toast display positioning.
     */
    private View UIComponent;

    /**
     * Android main Thread handler, make the methods run on the main android thread.
     */
    private Handler handler;

    /**
     * Constructs a new {@code ConnectionViewDealer} instance with the specified UI component.
     * Initializes the socket connection singleton and prepares toast layouts.
     *
     * @param UIComponent the parent view to attach Toast to.
     */
    public ConnectionViewDealer(View UIComponent){
        // The socket will be the same for each Activity, only the UIComponent must change between activities.
        if (socketConnection == null) {
            // First initialization of the socket connection.
            socketConnection = new SocketConnection();
        } else{
            socketConnection = getSocketConnectionInstance();
        }
        // Initializing all the View component that the class manages.
        this.UIComponent = UIComponent;


        this.handler = new Handler(Looper.getMainLooper());
    }

    /**
     * Retrieves the singleton instance of the {@link SocketConnection}.
     *
     * @return the singleton {@link SocketConnection} instance
     */
    private static SocketConnection getSocketConnectionInstance(){
        return socketConnection;
    }

    /**
     * Executes a runnable task on the main Android UI thread.
     *
     * @param function the {@link Runnable} task to execute on the main thread
     */
    private void runOnMainActivity(Runnable function){
        if (function != null){
            handler.post( () -> function.run() );
        }
    }

    /**
     * Establishes a connection to the specified server and handles the result.
     *
     * @param ipAddress the IP address of the server to connect to
     * @param port the port number on which the server is listening
     * @param callback the {@link Runnable} to execute on successful connection
     * @param errorCallback the {@link Runnable} to execute on connection failure
     */
    public void connect(String ipAddress, int port, Runnable callback, Runnable errorCallback) {
        // Displaying a loading toast message.
        Toast waitingToast = DisplayMessage.makeToastLoading(this.UIComponent, this.UIComponent.getContext().getString(R.string.waiting_connection));
        // Keeping the main thread alive while dealing the connection on another thread.
        Runnable connectionResult = () -> this.dealConnectionResult(waitingToast, callback, errorCallback);
        socketConnection.createConnection(ipAddress, port, connectionResult);
    }

    /**
     * Sends a message through the socket connection to the server.
     *
     * @param message the object to send
     * @throws ApplicationException if an error occurs during message sending
     */
    public void sendMessage(Object message) throws ApplicationException {
        socketConnection.send(message);
    }

    /**
     * Receives a message from the socket connection.
     *
     * @return the received object
     * @throws ApplicationException if an error occurs during message reading
     */
    public Object receiveMessage() throws ApplicationException {
        Object result = socketConnection.receive();
        // Dealing the connection error.
        if(socketConnection.errorOccurred()){
            ApplicationException error = socketConnection.getError();
            socketConnection.resetErrorState();
            // Throwing the corresponding error
            throw error;
        } else{
            return result;
        }
    }

    /**
     * Closes the socket connection and cleans up resources.
     */
    public void disconnect(){
        // Closing the socket connection.
        socketConnection.closeConnection();
        // Unbinding the socket connection object.
        this.socketConnection = null;
    }

    /**
     * Handles the result of a connection attempt and executes appropriate callbacks.
     *
     * @param waitingToast the loading toast to cancel when connection completes
     * @param callback the {@link Runnable} to execute on successful connection
     * @param errorCallback the {@link Runnable} to execute on connection failure
     */
    private void dealConnectionResult(Toast waitingToast, Runnable callback, Runnable errorCallback){
        // Cancelling the waiting toast.
        waitingToast.cancel();
        // If the connection has thrown an error, we notify the user on the main thread.
        if(socketConnection.errorOccurred()){
            ApplicationException error = socketConnection.getError();
            socketConnection.resetErrorState();
            socketConnection = new SocketConnection();
            runOnMainActivity( () -> {
                        // If an error occurs, we show the error dialog and call the errorCallback function.
                        DisplayMessage.makeToastError(this.UIComponent, error.getMessage());
                        errorCallback.run();
                    });
        } else{
            // Otherwise we run the callBack function.
            runOnMainActivity( () -> {
                DisplayMessage.makeToastMessage(this.UIComponent, this.UIComponent.getContext().getString(R.string.succ_connection));
                if (callback != null) callback.run();
            });
        }
    }

    /**
     * Returns a formatted string with the component ID and connection parameters.
     * @return a formatted string with the component ID and connection parameters.
     */
    public String toString(){
        return "Component ID: " + this.UIComponent.getId()
                + "Connection parameters: " + socketConnection.toString();
    }

}
