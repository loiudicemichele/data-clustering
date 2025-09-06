import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;

import keyboardinput.Keyboard;

/**
 * The {@code MainTest} class acts as a client for communicating with a clustering server.
 * It establishes a socket connection to the server, provides a menu-driven interface for the user,
 * and facilitates operations such as loading clusters from files, retrieving data from a database,
 * performing clustering computations, and storing clustered results.
 * <p>
 * Communication between the client and server is handled via {@link ObjectOutputStream} and {@link ObjectInputStream},
 * allowing for the exchange of serialized objects. The class manages user input, error handling, and
 * interaction logic to ensure a robust client experience.
 * </p>
 *
 * <h4>Exceptions</h4>
 * <ul>
 *   <li>{@link IOException} - If an I/O error occurs during communication</li>
 *   <li>{@link SocketException} - If the connection is interrupted</li>
 *   <li>{@link ServerException} - If the server encounters an error</li>
 *   <li>{@link ClassNotFoundException} - If a serialized object cannot be deserialized</li>
 * </ul>
 *
 */
public class MainTest {
	/**
	 * Defining the two streams for communication. Client and the Server will be
	 * sending objects through the streams.
	 */  
	/**
	 * Object Output Stream: From the client to the Server.
	 */
	private ObjectOutputStream out;
	
	/**
	 * Object Input Stream: From the Server to the client.
	 */
	private ObjectInputStream in;

	/**
	 * Initialize the connection between the {@code Client} and the {@code Server}.
	 * The server is located at {@code <ip>:<port>} assigned via jar's execution parameters.
	 * 
	 * @param ip the ip of the server to connect to.
	 * @param port the port where the server is listening to.
	 * @throws IOException error thrown when the client couldn't establish an outgoing 
	 * stream with the server.
	 */
	public MainTest(String ip, int port) throws IOException{
		// Using InetAddress class to locate the server to commuticate to.
		InetAddress addr = InetAddress.getByName(ip);
		System.out.println("addr = " + addr);
		// Creating a connection with the located server on the input port.
		Socket socket = new Socket(addr, port); 
		System.out.println(socket);
		
		/**
		 * One the connection is established, we set the Input and Output streams of the communication.
		 */ 
		// Output stream: From the client to the Server.
		this.out = new ObjectOutputStream(socket.getOutputStream());
		// Input stream: From the Server to the client.
		this.in = new ObjectInputStream(socket.getInputStream());
	}
	
	/**
	 * Shows the menu to the user.
	 * The menus consists in the possible choices of the functionalities that the program offers.
	 * @return the answer of the user mapped as:
	 * {@code 1} For loading the cluster from a file.
	 * {@code 2} For loading data from the Database. 
	 */
	private int menu(){
		int answer;
		do{
			System.out.println("(1) Load clusters from file.");
			System.out.println("(2) Load data from db.");
			System.out.print("Answer [1/2]: ");
			answer = Keyboard.readInt();
		}
		while(answer <= 0 || answer > 2);
		return answer;
	}
	
	/**
	 * Request to the server the clustered data fetching from a file by specifying the file name. 
	 * The file name is composed as followed: {@code <table name>_<radius value>} therefore table name and
	 * radius value are requested as user inputs. 
	 * 
	 * @return the loaded data as a formatted String.
	 * @throws SocketException error occurred if the connection is interrupted during the communication. 
	 * @throws ServerException error occurred if the server couldn't process the computation.
	 * @throws IOException error occurred if user input doesn't match the criteria.
	 * @throws ClassNotFoundException error occurred if the class of a serialized object on the stream cannot be found.
	 */
	private String learningFromFile() 
	throws SocketException, ServerException, IOException, ClassNotFoundException{
		// Letting know to the server the user choice of the service to invoke. 
		this.out.writeObject(3);

		// Requesting & reading from input the table to retrieve data from.
		System.out.print("Table Name: ");
		String tabName = Keyboard.readString();
		// Sending the table name to the server.
		out.writeObject(tabName);
		// Default radius assignment.
		double r = 1.0;
		do{
			//Acquiring the new input value for the radius. 
			System.out.print("Radius: ");
			r = Keyboard.readDouble();

		} while(r <= 0);
		// Sending the radius to the Server.
		out.writeObject(r);
		// Waiting for it to fetch the data from the file.
		String result = (String)in.readObject();
		// If the request was processed successfully, the server sends the fetched data back to the client.
		if(result.equals("OK"))
			return (String)in.readObject();
		// Otherwise it sends the Server-side exception occurred.
		else throw new ServerException(result);
	}

	/**
	 * Acquire and communicate to the server the name of the table of the database
	 * to retrieve data from.
	 * 
	 * @throws SocketException error occurred if the connection is interrupted during the communication. 
	 * @throws ServerException error occurred if the server couldn't process the computation.
	 * @throws IOException if user input doesn't match the criteria.
	 * @throws ClassNotFoundException if the class of a serialized object on the stream cannot be found.
	 */
	private void storeTableFromDb() throws SocketException, ServerException, IOException, ClassNotFoundException{
		// Letting know to the server the user choice of the service to invoke. 
		this.out.writeObject(0);
		
		// Acquiring the table to retrive data from.
		System.out.print("Table name: ");
		String tabName = Keyboard.readString();
		// Sending the table name to the server.
		this.out.writeObject(tabName);
		// Waiting for server response and parsing the input.
		String result = (String)this.in.readObject();
		// Throwing a Server exception if there was an error on the server side. 
		if(!result.equals("OK"))
			throw new ServerException(result);
		System.out.println((String)this.in.readObject());
	}

	/**
	 * Acquires the clustering radius from user input, sends it to the server, and requests clustering computation
	 * on the previously loaded database table. 
	 * The method communicates with the server to initiate the clustering
	 * process, receives the result, and returns a string representation of the clusters found.
	 *
	 * @return a string representation of the clusters found by the server.
	 * @throws SocketException error occurred if a socket error occurs during communication.
	 * @throws ServerException error occurred if the server returns an error message.
	 * @throws IOException error occurred if an I/O error occurs during communication.
	 * @throws ClassNotFoundException error occurred if the received object class cannot be found.
	 */
	private String learningFromDbTable() throws SocketException, ServerException, IOException, ClassNotFoundException{
		// Letting know to the server the user choice of the service to invoke. 
		out.writeObject(1);

		// Reading the radius for the computation on loaded data. 
		Double r = 1.0;
		do{
			System.out.print("Radius: ");
			r = Keyboard.readDouble();
		} while(r <= 0);
		
		out.writeObject(r);
		String result = (String)in.readObject();
		if(result.equals("OK")){
			// Printing the number of cluster found.
			System.out.println("Number of Clusters: " +  in.readObject());
			// Returning the cluster found string representation.
			return (String)in.readObject();
		}
		else throw new ServerException(result);
	}
	
	/**
	 * Request to the server the serialization of the clustered data. 
	 * The file name is saved on the server as followed: {@code <table name>_<radius value>.dat}.
	 * The user needn't to know how it is stored, but the value used for that computation to retrieve it.
	 * 
	 * @throws SocketException error occurred if a socket error occurs during communication.
	 * @throws ServerException error occurred if the server returns an error message.
	 * @throws IOException error occurred if an I/O error occurs during communication.
	 * @throws ClassNotFoundException error occurred if the received object class cannot be found.
	 */
	private void storeClusterInFile() throws SocketException, ServerException, IOException, ClassNotFoundException{
		// Letting know to the server the user choice of the service to invoke. 
		out.writeObject(2);
		// Reading the server feedback.
		String result = (String)in.readObject();
		if( !result.equals("OK") )
			 throw new ServerException(result);
	}

	/**
	 * Program main. This method is called on the interpreter invocation. It requires an array of parameters used
	 * to run the program. Those must be ip and port of the server to connect to. Otherwise, it will apply localhost
	 * as ip and 8080 port.
	 * @param args array of parameters. First parameter must be the {@code IP Address} of the server to connect to.
	 * Second parameter must be a valid {@code application PORT} where the server is running the program onto.
	 * 
	 */
	public static void main(String[] args) {
		// Connecting to the localhost server by default.
		String ip = "127.0.0.1";
		
		// Connecting to the 8080 port by default.
		int port = 8080;
		
		/**
		 * Overwriting the ip and port of the server from the input argument to the interpreter.
		 * */
		try{
			ip = args[0];
			port = Integer.parseInt(args[1]);
		} catch(ArrayIndexOutOfBoundsException|NumberFormatException e){
			System.out.println("Parameters are not correctly inputted! Default ones will be used!\n" 
				+ e.getMessage() );
		}
		
		// Creating the connection with the server at the ip:port address.
		MainTest main = null;
		try{
			main = new MainTest(ip,port);
		} catch (IOException e){
			/**
			 * Catching the occurred error during the connection with the server,
			 * and stopping the program.
			 * */
			System.out.println(e);
			return;
		}
		
		// Looping in menu.
		do{
			int menuAnswer = main.menu();
			// Filtering the user answer related to the functionality it wants to invoke.
			switch(menuAnswer){
				case 1: // The user wants to fetch data from a file saved on the server.
					try {
						String kmeans = main.learningFromFile();
						System.out.println(kmeans);
					}
					catch (SocketException e) {
						System.out.println(e);
						return;
					}
					catch (FileNotFoundException e) {
						System.out.println(e);
						return ;
					} catch (IOException e) {
						System.out.println(e);
						return;
					} catch (ClassNotFoundException e) {
						System.out.println(e);
						return;
					}
					catch (ServerException e) {
						System.out.println(e.getMessage());
					}
					break;
				case 2 : // Learning from Database.
					while(true) {
						try{
							// Store the data acquire from the input table onto the server program instance.
							main.storeTableFromDb();
							break;
						}
						/**
						 * Handling the possible exceptions thrown:
						 * If the program state cannot be brought back, we terminate the program printing
						 * the error. Otherwise, we try repeating the input request to the user.
						 */
						catch (SocketException e) {
							System.out.println(e);
							return;
						}
						catch (FileNotFoundException e) {
							System.out.println(e);
							return;
							
						} catch (IOException e) {
							System.out.println(e);
							return;
						} catch (ClassNotFoundException e) {
							System.out.println(e);
							return;
						}
						catch (ServerException e) {
							System.out.println(e.getMessage());
						}
					} // Looping until data are correctly fetched.

					char answer = 'y'; 
					do { // Iterating until the user doesn't want to exit the program.
						try 
						{
							// Acquiring the database clustered data & printing them.
							String clusterSet = main.learningFromDbTable();
							System.out.println(clusterSet);
							// Storing the clustered data in a file on the server.
							main.storeClusterInFile();
						}

						// Handling all possible errors.
						catch (SocketException e) {
							System.out.println(e);
							return;
						}
						catch (FileNotFoundException e) {
							System.out.println(e);
							return;
						} 
						catch (ClassNotFoundException e) {
							System.out.println(e);
							return;
						}catch (IOException e) {
							System.out.println(e);
							return;
						}
						catch (ServerException e) {
							System.out.println(e.getMessage());
						}
						// Iterating the block until the user wants to move on.
						System.out.print("Would you repeat?(y/n): ");
						answer = Keyboard.readChar();
					} while(Character.toLowerCase(answer) == 'y');
					break;

				default:
					// In case the input can't be filtered.
					System.out.println("Invalid option!");
			}
			// Requesting to the user the new program execution.
			System.out.print("Would you choose a new operation from menu?(y/n): ");
			if(Keyboard.readChar() != 'y')
				break;
		} while(true);
	}
}



