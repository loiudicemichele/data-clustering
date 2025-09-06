package com.example.dataclustering.networking;

import com.example.dataclustering.exceptions.ApplicationException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;


/**
 * A socket connection wrapper that manages network communications with a server.
 * Provides socket operations using a dedicated single-thread executor to handle
 * all network I/O operations without blocking the main application thread.
 *
 * The multi-thread is required from android specification.
 *
 * <p>This class encapsulates the complete socket lifecycle including:
 * <ul>
 *   <li>Connection establishment and termination</li>
 *   <li>Object serialization and deserialization</li>
 *   <li>Error handling and state management</li>
 *   <li>Thread-safe operation execution</li>
 * </ul>
 * </p>
 *
 *
 * @see Socket
 * @see ObjectInputStream
 * @see ObjectOutputStream
 * @see ExecutorService
 */
class SocketConnection {

    /**
     * The underlying TCP socket used for network communications.
     */
    private Socket connSocket;

    /**
     * Input stream for reading serialized objects from the socket connection.
     */
    private ObjectInputStream in;

    /**
     * Output stream for writing serializable objects to the socket connection.
     */
    private ObjectOutputStream out;

    /**
     * Single-thread executor service dedicated to handling all socket operations
     * asynchronously to prevent UI thread blocking.
     * @see ExecutorService
     */
    private ExecutorService executor;

    /**
     * The last error that occurred during socket operations, or {@code null} if no error occurred.
     */
    private ApplicationException error;

    /**
     * Constructs a new {@code SocketConnection} instance.
     * Initializes the executor service, error state and connection socket.
     */
    SocketConnection(){
        this.connSocket = new Socket();
        this.executor = Executors.newSingleThreadExecutor();
        this.error = null;
    }

    /**
     * Resets the error state by clearing any previously stored exception.
     * Should be called after handling an error to prepare for subsequent operations.
     */
    void resetErrorState(){
        this.error = null;
    }

    /**
     * Checks whether an error has occurred during any socket operation.
     *
     * @return {@code true} if an error has occurred, {@code false} otherwise
     */
    boolean errorOccurred(){
        return this.error != null;
    }

    /**
     * Retrieves the last error that occurred during socket operations.
     *
     * @return the exception representing the last error, or {@code null} if no error occurred
     */
    ApplicationException getError(){
        return this.error;
    }

    /**
     * Executes a runnable task on a new thread with a timeout and handles execution exceptions.
     *
     * @param function the {@link Runnable} function to execute on a new thread.
     * @throws ApplicationException error occurred on a failed task execution.
     */
    private void runOnNewThread(Runnable function) throws ApplicationException{
        Future<?> result = this.executor.submit(function);
        try{
            // Fetching the result, if the execution has thrown an exception we deal with it.
            result.get(5, TimeUnit.SECONDS);
        } catch(ExecutionException e){
            // In case the executable throws the ExecutionException we wrap it.
            throw new ApplicationException( e.getMessage() );
        } catch (TimeoutException | InterruptedException e) {
            // In case the operation couldn't be completed or is interrupted.
            this.error = new ApplicationException("Server took too long to respond! " + e.getMessage());
        }
        // Dealing an error happened during the execution.
        if(this.error != null){
            ApplicationException error = this.error;
            this.resetErrorState();
            throw new ApplicationException(error.getMessage());
        }
    }

    /**
     * Establishes a connection to the specified server.
     * Initializes the socket, input stream, and output stream asynchronously.
     * Afterwards it calls the callbackFunction Runnable function.
     *
     * @param ipAddress the IP address of the server to connect to
     * @param port the port number on which the server is listening
     * @param callbackFunction the {@link Runnable} function to execute after the connection.
     */
    void createConnection(String ipAddress, int port, Runnable callbackFunction){
        // Executing the connection on a background thread.
        executor.execute(
            () -> {
                try {
                    // Initializing the connection to the server.
                    InetSocketAddress ip_port = new InetSocketAddress(ipAddress, port);
                    // Setting the connection time-out to 3 seconds.
                    this.connSocket.connect(ip_port, 3000);
                    // Initializing the streams.
                    this.out = new ObjectOutputStream( this.connSocket.getOutputStream() );
                    this.in = new ObjectInputStream( this.connSocket.getInputStream() );
                } catch(IOException e){
                    // Server was not available.
                    this.error = new ApplicationException(e.getMessage());
                } finally {
                    callbackFunction.run();
                }
            }
        );
    }

    /**
     * Closes the socket connection and shuts down the executor service.
     * Performs cleanup of network resources and terminates the dedicated executor.
     */
    void closeConnection() {
        executor.execute(
                () -> {
                    try{
                        // Closing the socket connection (It closes both the input streams).
                        this.connSocket.close();
                    } catch(IOException e){
                        this.error = new ApplicationException(e.getMessage());
                    }
                }
        );
        executor.shutdown();
    }

    /**
     * Sends an object through the socket connection to the server.
     * The object must be serializable.
     *
     * @param o the object to send.
     * @throws ApplicationException if an error occurs during object forwarding.
     */
    void send(Object o) throws ApplicationException{
        runOnNewThread(
                () -> {
                    try{
                        // Writing the object on the client output stream.
                        out.writeObject(o);
                    } catch (IOException e) {
                        this.error = new ApplicationException(e.getMessage());
                    }
                }
        );
    }

    /**
     * Receives an object from the socket connection.
     * Blocks until an object is available or an error occurs.
     *
     * @return the received object, or {@code null} if an error occurred
     * @throws ApplicationException if an I/O error occurs during reception
     *                              or if the object cannot be deserialized
     * @see ObjectInputStream#readObject()
     * @see Future#get()
     */
    Object receive() throws ApplicationException{
        // Fetching the Future object result of the computation.
        Future<Object> result = executor.submit(
                () -> {
                    try{
                        return in.readObject();
                    } catch(IOException|ClassNotFoundException e){
                        this.error = new ApplicationException(e.getMessage());
                        return null;
                    }
                }
        );
        try{
            // Returning the result or throwing the exception of the computation.
            return result.get();
        } catch (ExecutionException|InterruptedException e) {
            // Wrapping the error into the ApplicationException.
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Returns the current saved connection values if sets.
     * @return string representing the connection values if sets.
     */
    public String toString(){
        return "IpV4: " + this.connSocket.getInetAddress().toString() +
                "\nPort: " + this.connSocket.getPort();
    }

}
