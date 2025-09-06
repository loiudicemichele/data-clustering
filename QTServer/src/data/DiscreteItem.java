package data;

/**
 * The {@code DiscreteItem} class represents an item with a discrete attribute and value.
 * It extends the {@link Item} class and provides specific functionality for handling
 * discrete attributes.
 */
class DiscreteItem extends Item {

    /**
     * Constructs a {@code DiscreteItem} with the specified attribute and value.
     *
     * @param attribute the discrete attribute associated with this item.
     * @param value     the value of the discrete attribute.
     */
    DiscreteItem(DiscreteAttribute attribute, String value) {
        super(attribute, value);
    }

    /**
     * Computes the distance between this item's value and the specified object.
     * The distance is 0 if the values are equal, otherwise it is 1.
     *
     * @param a the object to compare with this item's value.
     * @return 0 if the values are equal, 1 otherwise.
     */
    double distance(Object a) {
        return super.getValue().equals(((DiscreteItem)a).getValue()) ? 0 : 1;
    }

    /**
     * Returns a string representation of this DiscreteItem.
     *
     * @return the string representation of the item.
     */
    @Override
    public String toString() {
        return super.toString();
    }
}