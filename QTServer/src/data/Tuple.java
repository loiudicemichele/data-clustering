package data;

import java.io.Serializable;
import java.util.Set;

/**
 * Represents a Tuple consisting of an array of Items.
 * Provides methods to manipulate and calculate distances between tuples.
 */
public class Tuple implements Serializable{
    
    /**
     * Represents the tuple in the Dataset.
     */
    private Item[] tuple;
    
    /**
     * Constructs a Tuple with a specified size.
     * 
     * @param size the number of elements in the tuple.
     */
    public Tuple(int size){
        this.tuple = new Item[size];
    }

    /**
     * Returns the length of the tuple.
     * 
     * @return the number of elements in the tuple.
     */
    public int getLength(){
        return this.tuple.length;
    }

    /**
     * Retrieves the Item at the specified index in the tuple.
     * 
     * @param i the index of the item to retrieve.
     * @return the Item at the specified index.
     */
    public Item get(int i){
        return this.tuple[i];
    }

    /**
     * Adds an Item to the tuple at the specified index.
     * 
     * @param c the Item to add.
     * @param i the index at which to add the Item.
     */
    public void add(Item c, int i){
        this.tuple[i] = c;
    }

    /**
     * Calculates the distance between current tuple and input tuple.
     * If the lengths of the tuples are not equal, returns -1.
     * 
     * @param obj the other Tuple to calculate the distance to.
     * @return the distance calculated by summing the distances between the tuples 
     *          values at the same index.
     */
    public double getDistance(Tuple obj){
        if(this.getLength() != obj.getLength()) return -1;
        Double distance = 0.0;
        for (int i = 0; i < this.getLength(); i++){
            distance += this.tuple[i].distance(obj.get(i)); 
        }
        return distance;
    }

    /**
     * Calculates the average distance between current tuple and a set of tuples
     * specified by their indices in the given Data set Object.
     * 
     * @param data the DataSet object containing the tuples.
     * @param clusteredData an array of indices representing the tuples to calculate the distance with.
     * @return the average distance.
     */
    public double avgDistance(Data data, Set<Integer> clusteredData){
        double p = 0.0, sumD = 0.0;
        for (Integer value : clusteredData){
            double d = this.getDistance(data.getItemSet(value));
            sumD += d;
        }
        p = sumD/clusteredData.size();
        return p;
    }

    /**
     * Returns a string representation of the tuple.
     * 
     * @return a string containing the tuple's elements.
     */
    public String toString(){
        String str = "";
        for(int i = 0; i < this.getLength(); i++){
            str += this.tuple[i] + " ";
        }
        return str;
    }

}
