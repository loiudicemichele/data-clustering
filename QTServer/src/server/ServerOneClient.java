package server;

import java.net.Socket;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import data.Data;
import data.EmptyDatasetException;
import mining.ClusteringRadiusException;
import mining.QTMiner;

/**
 * Handles communication between the server and a single client in a multithreaded environment.
 * 
 * Each instance of {@code ServerOneClient} manages a dedicated thread for a connected client,
 * allowing for concurrent client-server interactions. The class supports operations such as
 * fetching data from a database, clustering data using the QT algorithm, serializing and
 * deserializing clustering results, and handling client disconnections.
 *
 *
 * <ul>
 *   <li><b>Functionality codes:</b>
 *     <ul>
 *       <li>0: Fetch data from a database table</li>
 *       <li>1: Cluster the fetched data</li>
 *       <li>2: Serialize the computed clustering data</li>
 *       <li>3: Deserialize clustering data from a file</li>
 *       <li>4: Disconnect client</li>
 *     </ul>
 *   </li>
 * </ul>
 *
 *
 * @see QTMiner
 * @see Data
 * @see ServerException
 * @see EmptyDatasetException
 * @see ClusteringRadiusException
 */
class ServerOneClient extends Thread{
    /**
     * Socket of the client that connected, which class is handling the connection.
     */
    private Socket socket;

    /**
     * Input Stream of the client that connected to the server, which class instance is handling the connection.
     */
    private ObjectInputStream in;

    /**
     * Output Stream of the client that connected to the server, which class instance is handling the connection.
     */
    private ObjectOutputStream out;

    /**
     * Root path where serialized clustering data are stored.
     */
    private final String serializationPath = "./serialization/";

    /**
     * File extension of the file in which serialized data are stored.
     */
    private final String serializationFileExtension = ".dat";

    /**
     * Radius value of the last {@link QTMiner} computation.
     */
    private Double lastComputedRadius;

    /**
     * Last fetched data table name.  
     */
    private String lastDBTable;

    /**
     * {@link QTMiner} instance used to compute the {@code Quality Threshold} algorithm.
     */
    private QTMiner kmeans;

    /**
     * Initializes the {@link ServerOneClient} class using the data of the socket object
     * passed by the client connecting to the server.
     * 
     * @param clientSocket socket object used by the client for connecting to the server.
     * @throws IOException if a connection error occurs during class initialization.
     */
    ServerOneClient(Socket clientSocket) throws IOException{
        System.out.println("Client connected! " + this.getName() + " will be dealing the connection!");
        this.socket = clientSocket;
        this.in = new ObjectInputStream(clientSocket.getInputStream());
        this.out = new ObjectOutputStream(clientSocket.getOutputStream());
        super.start();
    }

    /**
     * Handles communication and operations for a single client connection in the server.
     * 
     * This class manages the client lifecycle, including receiving requests, executing
     * server-side functionalities such as fetching data, clustering, serialization, and
     * deserialization, and handling client disconnection. It also manages error reporting
     * and resource cleanup upon client disconnect.
     *
     *
     * <p>
     * The supported functionalities are:
     * <ul>
     *   <li>0: Fetch data from the database.</li>
     *   <li>1: Cluster the fetched data.</li>
     *   <li>2: Serialize the computed data.</li>
     *   <li>3: Deserialize data from a specified file.</li>
     *   <li>4: Disconnect the client.</li>
     * </ul>
     * </p>
     *
     * <p>
     * All server-side exceptions are handled using the {@link ServerException} class,
     * and error messages are communicated back to the client.
     * </p>
     *
     */
    @Override
    public void run(){
        boolean leave = false;
        Data data = null;
        while(!leave){
            Integer functionality = 4;
            try{
                functionality = (Integer)in.readObject();
            } catch(IOException e){
                System.out.println("[!] Couldn't communicate with the client! \n");
                break;
            } catch (ClassNotFoundException|ClassCastException e) {
                    functionality = 5;
            }
            try {
                
                switch(functionality){
                    // The user wants to fetch data from a database table.
                    case 0 : {
                        data = this.fetchDataFromDB();
                        break;
                    }
                    // The user wants to cluster the fetched data.
                    case 1 : {
                        this.computeQTMiner(data);
                        break;
                    }
                    // The user wants to serialized the computed data.
                    case 2 : {
                        this.serializeData();
                        break;
                    }
                    // The user wants to retrieve data from a specified file.
                    case 3 : {
                        this.deserializeData();
                        break;
                    }
                    // The user disconnected.
                    case 4 : {
                        leave = true;
                        break;
                    }
                    default:{
                        throw new ServerException("[!] Was not able to recognize the called functionality!");
                    }
                }   
                // All the possible Server-side exception are dealt with ServerException class. 
            } catch (ServerException error) {
                try {
                    // Letting the client know the kind of error happened on server side.
                    out.writeObject(error.getMessage());
                    // Writing the error log on the screen.
                } 
                // If the client doesn't respond we write on terminal that the connection has been lost.
                catch (IOException e) {
                    System.out.println(error.serverErrorString(getName()));
                }
            }
        }
        // The client disconnected. Closing all the data streams.
        try {
            // Using the socket to close the socket itself and both InputStream and OutputStream.
            this.socket.close();
        } catch (IOException e) {
            // Error thrown when 
            System.out.println("[!] Error while closing the connection with the client!\n"
            + e.getMessage());
        } finally{
            System.out.println("Client disconnected! Disposing the thread: " + this.getName());
        }
    }


    /**
     * Handles fetching data from the database for a single client connection.
     * <p>
     * This method reads the table name from the client input stream, retrieves the corresponding
     * data from the database, and sends the result back to the client. If the dataset is empty,
     * an {@link EmptyDatasetException} is thrown. The method also updates the last accessed
     * table name for serialization purposes.
     * </p>
     *
     * @return {@link Data} the data object containing the examples fetched from the database.
     * @throws ServerException error occurred during the data fetching process, including
     *                         empty datasets or I/O issues.
     */
    private Data fetchDataFromDB() throws ServerException{
        try{
            // Reading the table from the client stream.
            String tableName = (String)this.in.readObject();
            Data data = new Data(tableName);
            // Memorizing the table name in order to save the data in serializeData() 
            this.lastDBTable = tableName;
            // Letting the client know that the server was able to compute successfully.
            out.writeObject("OK");
            out.flush();
            // Writing the fetched data on the output stream. 
            this.out.writeObject(data.toString());
            return data;
            // Using polymorphisms to catch the Exception and call the getMessage of the Exception's subclasses.
        }catch(Exception e){ throw new ServerException(e.getMessage()); }
    }

    /**
     * Handles the computation of clustering using the QT (Quality Threshold) algorithm for a single client.
     * <p>
     * This method reads the clustering radius from the input stream, performs clustering on the provided data,
     * and communicates the clusters back to the client with a formatted string. 
     * It also manages exceptions that may occur during the process.
     * </p>
     *
     * @param data the {@link Data} object containing the dataset to be clustered.
     * @throws ServerException error occurred during clustering, data serialization, or communication with the client.
     *
     */
    private void computeQTMiner(Data data) throws ServerException{
        try{
            double radius = (double)this.in.readObject();
            this.kmeans = new QTMiner(radius);
            int numIter = kmeans.compute(data); // Number of cluster found 
            // Memorizing the radius in order to save the data in serializeData() 
            this.lastComputedRadius = radius;
            // Letting the client know that the server was able to compute successfully.
            out.writeObject("OK");
            // Sending the data out to the client.
            this.out.writeObject(numIter); // Number of cluster found.
            this.out.writeObject(kmeans.getC().toString(data)); // Clustered Data.
        } catch(IOException|ClusteringRadiusException|ClassNotFoundException|ClassCastException e){ throw new ServerException(e.getMessage()); }
    }

    /**
     * Serializes the clustering data.
     * <p>
     * The method attempts to save the current state of the k-means clustering to a file, whose path is constructed
     * using: {@link #serializationPath}, the last database table name {@link #lastDBTable}, the last computed {@link #lastComputedRadius},
     * and the file extension {@link #serializationFileExtension}. If the k-means instance
     * is not initialized, a {@link ServerException} is thrown. Upon successful serialization, an "OK" message is sent
     * to the client via the output stream.
     * </p>
     *
     * @throws ServerException error occurred if the k-means instance is not initialized or if an I/O error occurs during serialization.
     */
    private void serializeData() throws ServerException{
        try{
            try{
                this.kmeans.salva(this.serializationPath + this.lastDBTable + "_" + this.lastComputedRadius
                                            + this.serializationFileExtension);
            } catch(NullPointerException e){ e.getMessage(); throw new ServerException("QTMiner not initialized!"); }
            this.out.writeObject("OK");
        } catch(IOException|ClassCastException e){ throw new ServerException(e.getMessage()); }  
    }
    
    /**
     * Handles the deserialization of clustering data.
     * 
     * <p>
     * This method reads the table name and clustering radius from the input stream,
     * constructs the corresponding filename, and attempts to deserialize the clustering
     * results from the file. If successful, it notifies the client and sends the
     * cluster information back. If any error occurs during deserialization, a
     * {@link ServerException} is thrown.
     * </p>
     *
     * @throws ServerException error occurred if the serialized object couldn't be retrieved due tue {@link IOException} or {@link ClassNotFoundException}.
     */
    private void deserializeData() throws ServerException {
        try{
            // Reading the table name.
            String tableName = (String)this.in.readObject();
            // Reading the radius.
            Double radius = (Double)this.in.readObject();
            // Composing the file name.
            String fileName = tableName + "_" + radius;
            // De-serializing the file retrieving the Clustered Clusters.
            this.kmeans = new QTMiner(this.serializationPath + fileName 
                                        + this.serializationFileExtension);
            // Letting know the client that the operation was successful. Otherwise and error is thrown by the function.
            this.out.writeObject("OK");
            this.out.writeObject(this.kmeans.getC().toString());
         } catch(ClassNotFoundException|IOException|ClassCastException e){ throw new ServerException(e.getMessage()); }  
    }

}
