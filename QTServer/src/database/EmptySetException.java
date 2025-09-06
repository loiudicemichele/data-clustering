package database;

/**
 * Exception thrown when the fetching operation on the database returns
 * an empty ResultSet.
 * This exception extends the {@link Exception} class and provides
 * constructors for specifying the error messages.
 */
public class EmptySetException extends Exception{
    /**
     * Constructs a new {@link Exception} with a default error type.
     */
    public EmptySetException() {
        super("EmptySetException");
    }

    /**
     * Constructs a new {@link Exception} with the specified error message.
     * and default Exception Type.
     * 
     * @param error_message The detailed error message describing the exception.
     */
    public EmptySetException(String error_message) {
        super(error_message);
    }

    
    /**
     * Returns the string of the error message.
     * 
     * @return string of the occurred error message.
     */
    @Override
    public String toString(){
        return "[!]" + getMessage();
    }
}

