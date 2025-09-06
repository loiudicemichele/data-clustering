package server;
/**
 * Exception thrown from the server.
 * This exception extends the {@link Exception} class and provides
 * constructors for specifying the error messages.
 */
class ServerException extends Exception{
    /**
     * Constructs a new {@link Exception} with a default error type.
     */
    ServerException() {
        super("ServerException");
    }

    /**
     * Constructs a new {@link Exception} with the specified error message.
     * and default Exception Type.
     * 
     * @param error_message The detailed error message describing the exception.
     */
    ServerException(String error_message) {
        super(error_message);
    }

    /**
     * Returns the formatted string which specifies the Thread that has raised the exception.
     * 
     * @param threadName the name of the thread that raised the exception.
     * @return a formatted string with thread name and error message.
     */
    String serverErrorString(String threadName){
        return "[!]Exception in thread:  " + threadName + "!\n" + getMessage();
    }

    /**
     * Returns the string of the error message.
     * 
     * @return string of the occurred error message.
     */
    @Override
    public String toString(){
        return getMessage();
    }
}