package mining;
import data.Data;

import java.io.Serializable;

import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

/**
 * Represents a set of clusters and provides methods to manage them.
 * This class implements the {@link Iterable} interface, allowing
 * iteration over its clusters using enhanced for-loops or iterators.
 * The class implements {@link Serializable} to make the generated cluster
 * set serializable in a Stream.
 * 
 * @see Cluster
 * @see java.util.Set
 * @see java.util.Iterator
 *
 */
public class ClusterSet implements Iterable<Cluster>, Serializable{
    
    /**
     * Cluster set, initially declared empty.
     */
    private Set<Cluster> C = new TreeSet<Cluster>();

    /**
     * Adds a new cluster to the set.
     *
     * @param c the cluster to be added.
     */
    void add(Cluster c){
        this.C.add(c);
    }

    /**
     * Returns a string representation of the cluster set.
     * Each cluster is represented by its index and centroid.
     *
     * @return a string representation of the cluster set printing the centroids only.
     */
    public String toString(){
        String str = "";
        int i = 1;
        for(Cluster cluster : this.C){
            str += cluster.getCentroid() + "\n";
            i++;
        }
        return str;
    }

    /**
     * Returns a string representation of the cluster set with additional data.
     * Each cluster is represented by its index and detailed information about
     * its components.
     *
     * @param data The data used to provide additional details about the clusters.
     * @return A string representation of the cluster set with additional data.
     */
    public String toString(Data data){
        String str = "";
        int i = 1;
        for(Cluster cluster : this.C){
            str += cluster.toString(data) + "-";
            i++;
        }
        return str;
    }

    /**
     * Returns an iterator over the elements in this cluster set.
     * 
     * The returned iterator provides sequential access to the
     * clusters contained in this set.
     *
     * @return an {@link Iterator} over the clusters in this set
     */
    @Override
    public Iterator<Cluster> iterator() {
        return this.C.iterator();
    }

}
