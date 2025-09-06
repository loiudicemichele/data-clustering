package mining;

/**
 * This exception is thrown to indicate an issue related to the clustering radius
 * during a clustering operation, it is specific for errors caused by the user inputted 
 * radius.
 * 
 * <p>
 * The {@code ClusteringRadiusException} extends {@link Exception} and
 * provides constructors to specify the error message of the exception.
 * </p>
 * 
 * <p>Available constructors:</p>
 * <ul>
 *   <li>A default constructor with a predefined exception name.</li>
 *   <li>A constructor that accepts a custom error message.</li>
 *   <li>A constructor that accepts both a custom error message and a probable cause.</li>
 * </ul>
 * 
 * @see java.lang.Exception
 */
public class ClusteringRadiusException extends Exception {

    /**
     * Inizializes the {@link ClusteringRadiusException} by passing the default
     * error to the superclass.
     */
    public ClusteringRadiusException(){
        super("ClusteringRadiusException");
    }

    /**
     * Inizializes the {@link ClusteringRadiusException} by passing the default
     * {@param error_message} to the superclass.
     * 
     * @param error_message is the error message of the error occurred.
     */
    public ClusteringRadiusException(String error_message){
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