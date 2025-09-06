//********************************************************************
//  Keyboard.java       Author: Lewis and Loftus
//
//  Facilitates keyboard input by abstracting details about input
//  parsing, conversions, and exception handling.
//********************************************************************

package keyboardinput;

import java.io.*;
import java.util.*;

/**
 * The {@code Keyboard} class provides static utility methods for reading various types of input
 * from the standard input stream (keyboard) in a tokenized manner. It supports reading strings,
 * words, characters, booleans, integers, longs, floats, and doubles, with built-in error handling
 * and customizable error reporting.
 * <p>
 * Input is parsed using a {@link StringTokenizer} with configurable delimiters, allowing for
 * flexible token extraction from user input. The class maintains an internal error count and
 * provides options to print error messages to standard output.
 * </p>
 * 
 */
public class Keyboard {
    // ************* Error Handling Section **************************
    private static boolean printErrors = true;
    private static int errorCount = 0;

    /**
     * Returns the current error count.
     * 
     * @return The number of errors that have occurred since the last reset
     */
    public static int getErrorCount() {
        return errorCount;
    }

    /**
     * Resets the error count to zero.
     */
    public static void resetErrorCount() {
        errorCount = 0;
    }

    /**
     * Returns whether input errors are printed to standard output.
     * 
     * @return true if errors are printed, false otherwise
     */
    public static boolean getPrintErrors() {
        return printErrors;
    }

    /**
     * Sets whether input errors should be printed to standard output.
     * 
     * @param flag true to print errors, false to suppress them
     */
    public static void setPrintErrors(boolean flag) {
        printErrors = flag;
    }

    /**
     * Increments the error count and prints the error message if
     * appropriate.
     *
     * @param str error to be printed.
     */
    private static void error(String str) {
        errorCount++;
        if (printErrors)
            System.out.println(str);
    }


    // ************* Tokenized Input Stream Section ******************
    
    /**
     * Holds the current token entered via keyboard input.
     * <p>
     * This static variable is used to store the latest token value that has been
     * processed or received. It is shared across all instances of the {@code Keyboard}
     * class and can be accessed or modified as needed.
     * </p>
     */
    private static String current_token = null;
    
    /**
     * A static instance of {@link StringTokenizer} used to parse input strings.
     * <p>
     * This tokenizer is typically initialized with a string containing keyboard input,
     * and is used to break the input into tokens for further processing.
     * </p>
     */
    private static StringTokenizer reader;
    
    /**
     * A static {@link BufferedReader} instance used to read input from the keyboard via standard input.
     * <p>
     * This reader wraps {@link System#in}.
     * </p>
     */
    private static BufferedReader in = new BufferedReader(
            new InputStreamReader(System.in));

    /**
     * Gets the next input token assuming it may be on subsequent
     * input lines.
     * @return next token in the string
     */
    private static String getNextToken() {
        return getNextToken(true);
    }

    /**
     * Retrieves the next token from the input. If a token is already stored in
     * the {@code current_token} variable, it returns that token and clears the variable.
     * Otherwise, it fetches the next token from the input source.
     *
     * @param skip boolean flag indicating whether to skip certain input tokens
     *             (implementation of skipping depends on the `getNextInputToken` method).
     * @return the next token as a String.
     */
    private static String getNextToken(boolean skip) {
        String token;
        if (current_token == null)
            token = getNextInputToken(skip);
        else {
            token = current_token;
            current_token = null;
        }
        return token;
    }
    
    /**
     * Retrieves the next input token from the input stream.
     * 
     * @param skip A boolean flag indicating whether to skip delimiter tokens.
     *             If true, the method skips over tokens that are delimiters.
     * @return The next token as a String, or null if an exception occurs or no
     *         tokens are available.
     * 
     * The method uses a StringTokenizer to parse the input stream based on a set
     * of delimiters (space, tab, newline, carriage return, and form feed). If the
     * input stream is exhausted or an error occurs, the method returns null.
     */
    private static String getNextInputToken(boolean skip) {
        final String delimiters = " \t\n\r\f";
        String token = null;
        try {
            if (reader == null)
                reader = new StringTokenizer(in.readLine(), delimiters, true);

            while (token == null || ((delimiters.indexOf(token) >= 0) && skip)) {
                while (!reader.hasMoreTokens())
                    reader = new StringTokenizer(in.readLine(), delimiters,
                            true);

                token = reader.nextToken();
            }
        } catch (Exception exception) {
            token = null;
        }
        return token;
    }

    /**
     * Checks if there are no more tokens to read on the current input line.
     * 
     * @return true if the end of line is reached, false otherwise
     */
    public static boolean endOfLine() {
        return !reader.hasMoreTokens();
    }

    // *********************** Reading Section *********************************

    /**
     * Reads a string from standard input.
     * 
     * @return The string read from input, or null if an error occurs
     */
    public static String readString() {
        String str;
        try {
            str = getNextToken(false);
            while (!endOfLine()) {
                str = str + getNextToken(false);
            }
        } catch (Exception exception) {
            error("Error reading String data, null value returned.");
            str = null;
        }
        return str;
    }

    /**
     * Reads a space-delimited word from standard input.
     * 
     * @return The word read from input, or null if an error occurs
     */
    public static String readWord() {
        String token;
        try {
            token = getNextToken();
        } catch (Exception exception) {
            error("Error reading String data, null value returned.");
            token = null;
        }
        return token;
    }

    /**
     * Reads a boolean value from standard input.
     * 
     * @return The boolean value read from input, or false if an error occurs
     */
    public static boolean readBoolean() {
        String token = getNextToken();
        boolean bool;
        try {
            if (token.toLowerCase().equals("true"))
                bool = true;
            else if (token.toLowerCase().equals("false"))
                bool = false;
            else {
                error("Error reading boolean data, false value returned.");
                bool = false;
            }
        } catch (Exception exception) {
            error("Error reading boolean data, false value returned.");
            bool = false;
        }
        return bool;
    }

    /**
     * Reads a single character from standard input.
     * 
     * @return The character read from input, or Character.MIN_VALUE if an error occurs
     */
    public static char readChar() {
        String token = getNextToken(false);
        char value;
        try {
            value = token.charAt(0);
            current_token = null;
        } catch (Exception exception) {
            error("Error reading char data, MIN_VALUE value returned.");
            value = Character.MIN_VALUE;
        }

        return value;
    }

    /**
     * Reads an integer from standard input.
     * 
     * @return The integer read from input, or Integer.MIN_VALUE if an error occurs
     */
    public static int readInt() {
        String token = getNextToken();
        int value;
        try {
            value = Integer.parseInt(token);
        } catch (Exception exception) {
            error("Error reading int data, MIN_VALUE value returned.");
            value = Integer.MIN_VALUE;
        }
        return value;
    }

    /**
     * Reads a long integer from standard input.
     * 
     * @return The long integer read from input, or Long.MIN_VALUE if an error occurs
     */
    public static long readLong() {
        String token = getNextToken();
        long value;
        try {
            value = Long.parseLong(token);
        } catch (Exception exception) {
            error("Error reading long data, MIN_VALUE value returned.");
            value = Long.MIN_VALUE;
        }
        return value;
    }

    /**
     * Reads a float from standard input.
     * 
     * @return The float read from input, or Float.NaN if an error occurs
     */
    public static float readFloat() {
        String token = getNextToken();
        float value;
        try {
            value = Float.parseFloat(token);
        } catch (Exception exception) {
            error("Error reading float data, NaN value returned.");
            value = Float.NaN;
        }
        return value;
    }

    /**
     * Reads a double from standard input.
     * 
     * This method attempts to read a double value from the input stream. If the input
     * cannot be parsed as a double or an error occurs during reading, the method
     * returns `Double.NaN` and increments the error count. If error printing is enabled,
     * an error message is displayed.
     * 
     * @return The double value read from input, or `Double.NaN` if an error occurs.
     */
    public static double readDouble() {
        String token = getNextToken();
        double value;
        try {
            value = Double.parseDouble(token);
        } catch (Exception exception) {
            error("Error reading double data, NaN value returned.");
            value = Double.NaN;
        }
        return value;
    }

}