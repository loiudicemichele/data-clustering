package data;

/**
 * Represents a continuous attribute with a specified range (minimum and maximum values).
 * This class extends the {@link Attribute} class and provides functionality to scale
 * a value within the range of the attribute.
 */
class ContinuousAttribute extends Attribute {

    /**
     * The maximum value that the attribute can take.
     */
    private double max;

    /**
     * The minimum value that the attribute can take.
     */
    private double min;

    /**
     * Constructs a {@code ContinuousAttribute} with the specified name, index, minimum, and maximum values.
     *
     * @param name  the name of the attribute.
     * @param index the index of the attribute.
     * @param min   the minimum value of the continuous attribute.
     * @param max   the maximum value of the continuous attribute.
     */
    ContinuousAttribute(String name, int index, double min, double max) {
        super(name, index);
        this.max = max;
        this.min = min;
    }

    /**
     * Scales a given value to a range between 0 and 1 based on the attribute's minimum and maximum values.
     *
     * @param v the value to be scaled.
     * @return the scaled value, calculated as {@code (v - min) / (max - min)}.
     */
    double getScaledValue(double v) {
        return (v - this.min) / (this.max - this.min);
    }

    /**
     * Returns a string representation of the continuous attribute, including its name,
     * minimum value, and maximum value.
     *
     * @return a string representation of the continuous attribute.
     */
    public String toString() {
        return super.toString()
                + "\nMin: " + this.min
                + "\nMax: " + this.max;
    }
}