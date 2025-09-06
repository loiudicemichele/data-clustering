package data;

import java.io.Serializable;

/**
 * Represents an abstract item characterized by an attribute and a value.
 * This class provides a base for creating specific types of items with
 * functionality to calculate the distance between values.
 */
abstract class Item implements Serializable{

    /**
     * The attribute associated with this item.
     */
    private Attribute attribute;

    /**
     * The value associated with this item.
     */
    private Object value;

    /**
     * Constructs an Item with the specified attribute and value.
     *
     * @param attribute the attribute associated with the item.
     * @param value the value associated with the item.
     */
    Item(Attribute attribute, Object value) {
        this.attribute = attribute;
        this.value = value;
    }

    /**
     * Returns the attribute associated with the item.
     *
     * @return the attribute of the item.
     */
    Attribute getAttribute() {
        return this.attribute;
    }

    /**
     * Returns the value associated with the item.
     *
     * @return the value of the item.
     */
    Object getValue() {
        return this.value;
    }

    /**
     * Returns a string representation of the item, including its attribute
     * and value.
     *
     * @return a string representation of the item.
     */
    public String toString() {
        return value.toString();
    }

    /**
     * Calculates the distance between the value of the item and another
     * specified value based on the type of the attribute istance declared.
     *
     * @param a the value to calculate the distance to.
     * @return the calculated distance as a double.
     */
    abstract double distance(Object a);
}