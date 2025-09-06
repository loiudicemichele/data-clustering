package data;

/**
 * Exception thrown when an operation is attempted on an empty dataset.
 * This exception extends the {@link Exception} class and provides
 * constructors for specifying the error messages.
 */
public class EmptyDatasetException extends Exception{
    
    /**
     * Constructs a new {@link Exception} with a default error type.
     */
    public EmptyDatasetException() {
        super("EmptyDatasetException");
    }

    /**
     * Constructs a new {@link Exception} with the specified error message.
     * 
     * @param error_message the detailed error message describing the exception.
     */
    public EmptyDatasetException(String error_message) {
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