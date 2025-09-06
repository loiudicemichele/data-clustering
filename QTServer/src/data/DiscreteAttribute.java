package data;
import java.util.Arrays;
import java.util.Iterator;
import java.util.TreeSet;
import java.util.Set;

/**
 * The DiscreteAttribute class represents an attribute with a discrete set of values.
 * It extends the Attribute class and provides additional functionality for handling
 * discrete values.
 *
 */
class DiscreteAttribute extends Attribute implements Iterable<String>{

    /**
     * Set of discrete values associated with this attribute.
     */
    private Set<String> values;

    /**
     * Constructs a DiscreteAttribute with the specified name, index, and discrete values.
     *
     * @param name   the name of the attribute.
     * @param index  the index of the attribute.
     * @param values the array of discrete values for this attribute.
     */
    DiscreteAttribute(String name, int index, String[] values) {
        super(name, index);
        //Copying the String values into the TreeSet.
        this.values = new TreeSet<String>(Arrays.asList(values));
    }

    /**
     * Returns the number of distinct discrete values for this attribute.
     *
     * @return the number of distinct values.
     */
    int getNumberOfDistinctValues() {
        return this.values.size();
    }

    /**
     * Returns a string representation of the {@code DiscreteAttribute}, including its name,
     * and the list of discrete values.
     *
     * @return a string representation of the {@code DiscreteAttribute}.
     */
    public String toString() {
        String s = "";
        for(String string : this.values){
            s += " " + string;
        }
        return s;
    }
    

    /**
     * Returns an iterator over the values of this discrete attribute.
     *
     * @return an {@link Iterator} over the set of values contained in this attribute
     */
    @Override
    public Iterator<String> iterator() {
        return this.values.iterator();
    }
}