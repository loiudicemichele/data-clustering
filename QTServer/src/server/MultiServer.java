package server;

import java.io.IOException;

import java.net.ServerSocket;
import java.net.Socket;


/**
 * The {@code MultiServer} class implements a multithreaded server that listens for client connections
 * on a specified port. For each incoming client connection, a new {@code ServerOneClient} thread is spawned
 * to handle the client's requests independently.
 * <p>
 * The server runs continuously until an I/O error occurs, or it is manually stopped. The default port is 8080,
 * but a custom port can be specified via the constructor and execution parameters.
 * </p>
 *
 */
public class MultiServer {

    /**
     *  Default port where the server is running (Can be changed via execution parameters).
     */
    private int PORT = 8080;

    /**
     * tializes the server port using custom parameters passed via execution command.
     * 
     * @param port the port where the server will be listening for client connections.
     * @throws IOException error occurred when the server couldn't be run on the specified port or closed.
     * 
     */
    MultiServer(int port) throws IOException{
        this.PORT = port;
        this.run();
    }

    /**
     * Handles the main server loop for accepting client connections.
     * <p>
     * This method initializes a {@link ServerSocket} on the specified port and listens for incoming client connections.
     * For each connection, a new {@link ServerOneClient} thread is created to handle the client's requests concurrently.
     * The server runs continuously until an I/O exception occurs or the server socket is closed.
     * </p>
     *
     * @throws IOException error occurred if an I/O error occurs (when opening the socket or accepting a connection).
     */
    private void run() throws IOException{
        // Inizializing a Server Socket instance.
        ServerSocket serverSocket = new ServerSocket(this.PORT);
        System.out.println("Server running on port: " + this.PORT);
        try{
            while(true){
                // Accepting the client that makes the request on the server port.
                Socket clientSocket = serverSocket.accept();
                // Dealing the client requests on a different Thread Classes.
                new ServerOneClient(clientSocket);
            }
        } catch(IOException e){
            System.out.println(e.getMessage());
        }
        finally{
            System.out.println("Server Socket closed!");
            serverSocket.close();
        }
    }

    /**
     * Entry point for the MultiServer application.
     * <p>
     * This method initializes the server on a specified port. If no port is provided
     * or the provided argument is invalid, the server will default to port 8080.
     * </p>
     *
     * @param args command-line arguments; the first argument may specify the port number
     */
    public static void main(String [] args){
        int port = 8080;
        try{
            port = Integer.parseInt(args[0]);
        } catch(ArrayIndexOutOfBoundsException|NumberFormatException e){
            System.out.println("Not a valid execution parameters!" + e.getMessage());
            System.out.println("Running the server on the default port: " + port);
        }
        try{
            new MultiServer(port);
        } catch(IOException e){
            System.out.println("[!] Error occurred while opening the server on port " + port 
            + "\n" + e.getMessage());
        }
        
    }
}
