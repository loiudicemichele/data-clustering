package mining;

import data.Tuple;
import data.Data;

import java.util.HashSet;
import java.util.Set;
import java.util.Iterator;

import java.io.Serializable;

/**
 * The Cluster class represents a cluster in a data clustering context.
 * It contains a centroid and a collection of data points associated with the cluster.
 */
class Cluster implements Iterable<Integer>, Comparable<Cluster>, Serializable{
	/**
	 * Centroid of the cluster.
	 */
	private Tuple centroid;

	/**
	 * Tuple references of the tuples in the dataset that belong to the cluster.
	 */
	private Set<Integer> clusteredData; 

	/**
	 * Constructs a Cluster with the specified centroid.
	 *
	 * @param centroid the initial centroid of the cluster.
	 */
	Cluster(Tuple centroid){
		this.centroid = centroid;
		this.clusteredData = new HashSet<Integer>();
	}
	
	/**
	 * Retrieves the centroid of the cluster.
	 *
	 * @return the centroid of the cluster.
	 */
	Tuple getCentroid(){
		return centroid;
	}
	
	/**
	 * Marks a tuple as clustered.
	 *
	 * @param id the identifier of the tuple to mark.
	 * @return true if the data point was successfully added, false otherwise.
	 */
	boolean addData(int id){
		this.clusteredData.add(id);
		return true;
	}
	
	/**
	 * Checks if specific tuple has been clustered.
	 *
	 * @param id the identifier of the tuple to check.
	 * @return true if the tuple is in the cluster, false otherwise.
	 */
	boolean contain(int id){
		return this.clusteredData.contains(id);
	}
	
	/**
	 * Removes a tuple from the cluster.
	 *
	 * @param id the identifier of the tuple to remove.
	 */
	void removeTuple(int id){
		this.clusteredData.remove(id);
	}
	
	/**
	 * Retrieves the number of tuples in the cluster.
	 * 
	 * @return the size of the cluster.
	 */
	int getSize(){
		return this.clusteredData.size();
	}
	
	/**
	 * Returns a string representation of the cluster's centroid.
	 *
	 * @return a string representation of the cluster's centroid.
	 */
	public String toString(){
		String str = "Centroid = ( ";
		for(int i = 0; i < centroid.getLength(); i++)
			str += centroid.get(i) + " ";
		str += ")";
		return str;
	}
	
	/**
	 * Returns a detailed string representation of the cluster, including its centroid
	 * and the data points it contains, along with their distances from the centroid.
	 *
	 * @param data the dataset.
	 * @return a detailed string representation of the cluster.
	 */
	public String toString(Data data){
		// Constructing the centroid string representation.
		String str = "";
		for(int i = 0; i < centroid.getLength(); i++)
			str += centroid.get(i) + " ";
		str += "\n";

		// Fetching the clusteredData and constructing appending their representation to the final string.
		for (Integer reference : this.clusteredData){
			str += "";
			for(int j = 0; j < data.getNumberOfAttributes(); j++)
				str += data.getValue(reference, j) + " ";
			str += this.getCentroid().getDistance(data.getItemSet(reference)) + "\n";
		}
		str += this.getCentroid().avgDistance(data, this.clusteredData);
		return str;
	}

	/**
	 * Retrieves an array of data point identifiers in the cluster.
	 *
	 * @return the iterator of the clustered data identifiers.
	 * @see java.util.Iterator
	 */
	@Override
	public Iterator<Integer> iterator(){
		return this.clusteredData.iterator();
	}

	
	/**
	 * Compares two clusters based on their sizes. (The number of clustered tuples).
	 * 
	 * @param cluster cluster to compare.
	 * @return 1 if the cluster on which the method is called is more populous; -1 otherwise. 
	 */
	@Override
	public int compareTo(Cluster o) {
		int diff = this.getSize() - o.getSize();
		return  diff >= 0 ? 1 : -1;
	}
}
