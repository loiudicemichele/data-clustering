package data;

/**
 * The {@code ContinuousItem} class represents an item with a continuous attribute and value.
 * It extends the {@link Item} class and provides specific functionality for handling
 * continuous attributes.
 */
class ContinuousItem extends Item{

    /**
     * Constructs a {@code ContinuousItem} with the specified attribute and value.
     *
     * @param attribute the continuous attribute associated with this item.
     * @param value     the value of the discrete attribute.
     */
    ContinuousItem(Attribute attribute, Double value){
        super(attribute, value);
    }

    /**
     * Computes the distance between this item's value and the specified object.
     * The distance is calculated with the absolute difference 
     * between the two items scaled values.
     *
     * @param a the Item to compare calculate the distance with.
     * @return absolute difference between Items values.
     */
    double distance(Object a){
        // Fetching the local scaled Value.
        ContinuousAttribute localAttribute = (ContinuousAttribute)super.getAttribute();
        Double localValue = (Double)super.getValue();
        Double localScaledValue = localAttribute.getScaledValue(localValue);

        //Fetching the input scaled value.
        ContinuousAttribute inAttribute =  (ContinuousAttribute)((Item)a).getAttribute();
        Double inValue = (Double)((Item)a).getValue();
        Double inScaledValue = inAttribute.getScaledValue(inValue);

        // Calculating the value of the difference.
        return Math.abs(localScaledValue - inScaledValue);
    }

    /**
     * Returns a string representation of a Continuous Item.
     *
     * @return the string representation of a Continuous item.
     */
    @Override
    public String toString(){
        return super.toString();
    }
}
