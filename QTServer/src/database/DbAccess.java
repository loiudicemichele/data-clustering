package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides methods to manage a connection to a MySQL database using JDBC.
 * <p>
 * This class handles loading the JDBC driver, establishing a connection,
 * retrieving the connection object, and closing the connection.
 * The connection parameters are defined as class constants.
 *
 * @see #initConnection()
 * @see #getConnection()
 * @see #closeConnection()
 * @see java.sql.Connection
 * @see java.sql.DriverManager
 * @see DatabaseConnectionException
 *
 * <h2>Connection Parameters</h2>
 * <ul>
 *   <li>{@code DRIVER_CLASS_NAME} - JDBC driver class name</li>
 *   <li>{@code DBMS} - Database management system URL prefix</li>
 *   <li>{@code SERVER} - Database server address</li>
 *   <li>{@code DATABASE} - Database name</li>
 *   <li>{@code PORT} - Database server port</li>
 *   <li>{@code USER_ID} - Username for database access</li>
 *   <li>{@code PASSWORD} - Password for database access</li>
 * </ul>
 */
public class DbAccess {

    /**
     * Driver path of JDBC connector for MySQL.
     */
    private String DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver";
    
    /**
     * Dbms used to access the DB.
     */
    private final String DBMS = "jdbc:mysql";

    /**
     * Ip of the server where the Database is hosted. 
     * (localhost in this case).
     */
    private final String SERVER = "127.0.0.1";
    
    /**
     * Database name where data are stored.
     */
    private final String DATABASE = "MapDB";
    
    /**
     * Port of the DBMS service. (MySQL default in this case). 
     */
    private final String PORT = "3306"; 

    /**
     * Username of the user that the program uses to access the DB.
     */
    private final String USER_ID = "MapUser";

    /**
     * Password of the user that the program uses to access the DB.
     */
    private final String PASSWORD = "map";

    /**
     * Connection Object. When initialized refers to a connection
     * to the database referenced by the constants define in the class.
     */
    private Connection conn;

    /**
     * Initialize a connection with the database.
     * This method invoke the load the MySql connector driver and try to establish a connection.
     * The connection is established with the server specified by the constants of the class:
     * 
     * @throws DatabaseConnectionException error occurred when connection couldn't be established.
     */
    public void initConnection() throws DatabaseConnectionException{
        
        //Invoking the class loader to load the Database Driver Class 
        try {
            Class.forName(this.DRIVER_CLASS_NAME).newInstance();
            // Dealing with the possible errors during Driver research.
        }catch (ClassNotFoundException e ){
            throw new DatabaseConnectionException("[!] Driver not found: " + e.getMessage());
        } catch ( InstantiationException e ){
             throw new DatabaseConnectionException("[!] Error during the instantiation : " + e.getMessage());
        } catch(IllegalAccessException e ){
            throw new DatabaseConnectionException("[!] Cannot access the driver : " + e.getMessage());
        }

        String connectionString = this.DBMS + "://" + this.SERVER + ":" + this.PORT 
                                + "/" + this.DATABASE + "?user=" 
                                + this.USER_ID + "&password=" + this.PASSWORD 
                                + "&serverTimezone=UTC";
        try{
            this.conn = DriverManager.getConnection(connectionString);
        } catch (SQLException e){
            throw new DatabaseConnectionException(
                "[!] SQLException: " + e.getMessage() + "\n" +
                "[!] SQLState: " + e.getSQLState() + "\n" +
                "[!] VendorError: " + e.getErrorCode() + "\n"
            );
        }
    }

    /**
     * Returns the Object {@link Connection} related to the connection have been established or {@code null}
     * if no connection has been established before.
     * 
     * @return the connection Object related to the current connection with the Database.
     */
    public Connection getConnection() {
        return this.conn;
    }

    /**
     * Close the connection established only if it has been opened, otherwise it does nothing.
     * In case of errors during the closure, it deals the error internally.
     * 
     * @throws SQLException error occurred during the connection closure.
     */
    public void closeConnection() throws SQLException{
        if (this.conn != null) this.conn.close();
    }

    /**
     * Returns the string representing the connection string used to connect to the database.
     */
    public String toString(){
        return this.DBMS + "://" + this.SERVER + ":" + this.PORT 
                                + "/" + this.DATABASE + "?user=" 
                                + this.USER_ID + "&password=" + this.PASSWORD 
                                + "&serverTimezone=UTC";
    }
}
