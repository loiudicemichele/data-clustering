package data;

import java.io.Serializable;

/**
 * Represents an abstract attribute with a name and an index.
 * This class serves as a base for specific types of attributes.
 */
abstract class Attribute implements Serializable{

    /**
     * The name of the attribute.
     */
    private String name;

    /**
     * The identifier (index) of the attribute.
     */
    private int index;

    /**
     * Constructs an Attribute with the specified name and index.
     *
     * @param name  the name of the attribute.
     * @param index the identifier (index) of the attribute.
     */
    Attribute(String name, int index) {
        this.name = name;
        this.index = index;
    }

    /**
     * Returns the name of the attribute.
     *
     * @return the name of the attribute.
     */
    String getName() {
        return this.name;
    }

    /**
     * Returns the index of the attribute.
     *
     * @return the index of the attribute.
     */
    int getIndex() {
        return this.index;
    }

    /**
     * Returns a string representation of the attribute, which is its name.
     *
     * @return the name of the attribute as a string.
     */
    public String toString() {
        return this.getName();
    }
    
}