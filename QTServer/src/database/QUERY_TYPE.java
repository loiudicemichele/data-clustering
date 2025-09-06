package database;

/**
 * Models the type of aggregate operation to perform on a database.
 * {@link #MIN}: Refers to the aggregate operator {@code MIN()}
 * {@link #MAX}: Refers to the aggregate operator {@code MAX()}
 */
public enum QUERY_TYPE {
    /**
     * Represents a query aggregation operator that retrieves the minimum value.
     */
    MIN,
    /**
     * Represents a query aggregation operator that retrieves the maximum value.
     */
    MAX
}
