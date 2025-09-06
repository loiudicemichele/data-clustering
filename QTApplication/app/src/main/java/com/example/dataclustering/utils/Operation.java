package com.example.dataclustering.utils;

/**
 * Enumeration of operations supported by the client in the data clustering workflow.
 * <p>
 * Each operation is associated with a unique integer value that can is associated to the server
 * operation.
 * </p>
 *
 * <ul>
 *   <li>{@link #FETCH_DATA} (0): Fetch data from the database.</li>
 *   <li>{@link #CLUSTER_DATA} (1): Cluster the fetched data.</li>
 *   <li>{@link #DESERIALIZE_DATA} (3): Deserialize data from a specified file.</li>
 *   <li>{@link #SHOWING_RESULT} (4): Showing the result of an operation.</li>
 * </ul>
 *
 */
public enum Operation{

    /**
     * Fetch data from the database operation.
     */
    FETCH_DATA(0),

    /**
     * Cluster the fetched data operation.
     */
    CLUSTER_DATA(1),

    /**
     * Serialize the data after a computation.
     */
    SERIALIZE_DATA(2),

    /**
     * Deserialize data from a specified file operation.
     */
    DESERIALIZE_DATA(3),

    /**
     * Sowing on the screen the result of an operation.
     */
    SHOWING_RESULT(4);

    /**
     * The integer value associated with the operation.
     */
    private int value;

    /**
     * Constructs an {@code Operation} with the specified integer value.
     *
     * @param value the integer value representing the operation
     */
    Operation(int value){
        this.value = value;
    }

    /**
     * Returns the integer value associated with this operation.
     *
     * @return the operation's integer value
     */
    public int getValue(){
        return this.value;
    }

    /**
     * Returns the current saved value as a string.
     * @return string representing the current value.
     */
    public String toString() {
        return String.valueOf(this.value);
    }

}
