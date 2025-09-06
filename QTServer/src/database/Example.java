package database;

import java.util.ArrayList;
import java.util.List;

/**
 * The {@code Example} class represents a single record from a database table.
 *
 * It stores a list of attribute values (as {@code Object}) and provides methods to add values,
 * retrieve values by index, compare two examples, and obtain a string representation.
 */
public class Example implements Comparable<Example> {

    /**
     * The list of attribute values of the item example.
     */
    private List<Object> example = new ArrayList<Object>();

    /**
     * Adds an attribute value to the example.
     *
     * @param o the attribute value to add.
     */
    public void add(Object o){
        this.example.add(o);
    }
    
    /**
     * Retrieves the attribute value at the specified index.
     *
     * @param i the index of the attribute value to retrieve.
     * @return the attribute value at the specified index.
     */
    public Object get(int i){
        return this.example.get(i);
    }

    /**
     * Compares this example to the input example comparing them.
     * The comparison is performed attribute by attribute, using the natural ordering of the attribute values.
     *
     * @param ex the {@code Example} to compare to.
     * @return a negative integer, zero, or a positive integer as this example is less than, equal to, 
	 * or greater than the specified example respectively.
     */
    public int compareTo(Example ex) {
        int i = 0;
        for(Object o : ex.example){
            if(!o.equals(this.example.get(i)))
                return ((Comparable)o).compareTo(this.example.get(i));
            i++;
        }
        return 0;
    }

    /**
     * Returns the size of the example.
     * 
     * @return the size of the example.
     */
    public int size(){
        return this.example.size();
    }
    
    /**
     * Returns a string representation of this example.
     *
     * @return the string representation of the example.
     */
    public String toString(){
        String str = "";
        for(Object o : example)
            str += o.toString()+ " ";
        return str;
    }
    
}