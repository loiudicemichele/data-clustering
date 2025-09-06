package database;

/**
 * Exception thrown when the fetching operation on the database fails
 * because  some values couldn't be found.
 * This exception extends the {@link Exception} class and provides
 * constructors for specifying the error messages.
 */
public class NoValueException extends Exception{

    /**
     * Constructs a new {@code NoValueException} with a default error type.
     */
    public NoValueException() {
        super("NoValueException");
    }

    /**
     * Constructs a new {@code NoValueException} with the specified error message.
     * and default Exception Type.
     * 
     * @param error_message The detailed error message describing the exception.
     */
    public NoValueException(String error_message) {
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

