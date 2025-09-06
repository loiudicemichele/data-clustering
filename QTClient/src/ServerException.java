/**
 * Exception thrown from the client due to a server error.
 * This exception extends the {@link Exception} class and provides
 * constructors for specifying the error messages.
 */
class ServerException extends Exception{
    /**
     * Constructs a new {@link Exception} with a default error type.
     */
    ServerException() {
        super("[!] The server has encountered an error!\n" + "ServerException");
    }

    /**
     * Constructs a new {@link Exception} with the specified error message.
     * and default Exception Type.
     * 
     * @param error_message The detailed error message describing the exception.
     */
    ServerException(String error_message) {
        super("[!] The server has encountered an error!\n" + error_message);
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