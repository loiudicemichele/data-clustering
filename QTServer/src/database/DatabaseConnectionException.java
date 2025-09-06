package database;

/**
 * Exception thrown when an operation on a database fails.
 * This exception extends the {@link Exception} class and provides
 * constructors for specifying the error messages.
 */
public class DatabaseConnectionException extends Exception{
    /**
     * Constructs a new {@link Exception} with a default error type.
     */
    public DatabaseConnectionException() {
        super("DatabaseConnectionException");
    }

    /**
     * Constructs a new {@link Exception} with the specified error message.
     * and default Exception Type.
     * 
     * @param errorMessage the detailed error message describing the exception.
     */
    public DatabaseConnectionException(String errorMessage) {
        super(errorMessage);
    }
    
    /**
     * Returns the string of the error message.
     * 
     * @return string of the occurred error message.
     */
    @Override
    public String toString(){
        return super.getMessage();
    }
}
