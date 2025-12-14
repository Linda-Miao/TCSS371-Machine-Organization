/*
 * Convert.java
 * 
 * TCSS 371 assignment 1
 */

package code;

/**
 * A class to provide static methods for converting numbers between bases.
 * 
 * @author Alan Fowler
 * @author Linda Miao
 * @version Winter 2025
 */
public final class Convert {
    
    /**
     * A private constructor to inhibit instantiation of this class.
     */
    private Convert() {
        // Objects should not be instantiated from this class.
        // This class is just a home for static methods (functions).
        // This design is similar to the Math class in the Java language.
    }
    
    /**
     * Accepts an array of characters representing the bits in a two's complement number
     * and returns the decimal equivalent.
     *
     * precondition:
     * This method requires that the maximum length of the parameter array is 16.
     *
     * postcondition:
     * The value returned is the decimal equivalent of the two's complement parameter.
     * The parameter array is unchanged.
     * 
     * @param theBits an array representing the bits in a two's complement number
     * @throws IllegalArgumentException if the length of the parameter array > 16.
     * @return the decimal equivalent of the two's complement parameter
     */
    
    public static int convert2sCompToDecimal(final char[] theBits) {
        
        /*
         * Write code here to implement this function.
         * Add comments, to explain any complex parts of your algorithm.
         * 
         * IMPORTANT: Be sure to include a comment to indicate which algorithm
         * from the chapter 2 lecture slides you are using.
         * Method 1 from slide 24
         * OR
         * Method 2 from slide 26
         */
    	
    	//below method1 apply from slide 24.  
    	final int n = theBits.length; // Number of bits
        boolean foundFirst = false; // Flag to find the first '1' from the right
        boolean LeftMostNegative = false; // Indicates if the number is negative (based on MSB)
        char[] bits = new char[n]; // Array to store the flipped 2's complement representation

        // Ensure the input does not exceed the maximum supported length of 16 bits
        if (n > 16) {
            throw new IllegalArgumentException("Input exceeds maximum length of 16 bits.");
        }

        // Confirm the input contains only '0' and '1'
//        for (char bit : theBits) {
//            if (bit != '0' && bit != '1') {
//                throw new IllegalArgumentException("Input contains invalid characters.");
//            }
//        }

        // Determine if the number is negative by checking the leftmost number (MSB)
        if (theBits[0] == '1') {
            LeftMostNegative = true;

            // checking from right to left to find the first '1' and flip rest of subList bits
            for (int i = n - 1; i >= 0; i--) {
                if (!foundFirst) {
                	// Copy bits until the first '1' is found, copy if bit are zero.
                    bits[i] = theBits[i];
                    if (theBits[i] == '1') {
                        foundFirst = true;
                    }
                } else {
                    // Flip bits after the first '1'
                    bits[i] = (theBits[i] == '1') ? '0' : '1';
                }
            }
        } else {
     
     // If the number is positive, clone theBits as-is
            bits = theBits.clone();
        }
        
       // leftmost = 0, direct to computer decimal, leftmost =1, convert to 2's complement then convert to decimal 
        // Convert the binary representation to decimal
        int result = 0;
        for (int i = 0; i < n; i++) {
            if (bits[i] == '1') {
            	//2^(n-i-1)
//                result += 1 << (n - i - 1); // Use bit shifting for power calculation (result += (int) Math.pow(2, n - i - 1);)
                result += (int) Math.pow(2, n - i - 1);
            }
        }

        // If the number is negative, multiply the result by -1
        if (LeftMostNegative) {
            result *= -1;
        }

        return result;
    }
    
    

    
    /**
     * Accepts a decimal parameter and returns an array of characters
     * representing the bits in the 16 bit two's complement equivalent.
     * 
     * precondition:
     * This method requires that the two's complement equivalent
     * won't require more than 16 bits
     *
     * postcondition:
     * The returned array represents the 16 bit two's complement equivalent
     * of the decimal parameter.
     * 
     * @param theDecimal the decimal number to convert to two's complement
     * @throws IllegalArgumentException if the parameter cannot be represented in 16 bits.
     * @return a 16 bit two's complement equivalent of the decimal parameter
     */
    public static char[] convertDecimalTo2sComp(final int theDecimal) {
        
        /*
         * Write code here to implement this function.
         * Add comments, to explain any complex parts of your algorithm.
         * 
         * IMPORTANT: Be sure to include a comment to indicate which algorithm
         * from the chapter 2 lecture slides you are using.
         * Method 1 from slide 28
         * OR
         * Method 2 from slide 29
         */
    	
    	//Method 2 from slide 29
    	 // Validate input range
    	final int NUM_BITS = 16; // Fixed number of bits (supports up to 16-bit integers)
        final int MIN_VALUE = -32768; // Minimum value for a 16-bit signed integer
        final int MAX_VALUE = 32767;  // Maximum value for a 16-bit signed integer

        // checking the range
        if (theDecimal < MIN_VALUE || theDecimal > MAX_VALUE) {
            throw new IllegalArgumentException(" checking the range of 16-bit signed integer:" + theDecimal);
        } 
        char[] bits = new char[NUM_BITS]; // Initialize the 2's complement binary array
        
        // for deal the positive ad negative condition separately.
        if (theDecimal >= 0) {
            // Positive: Convert it to binary
            int value = theDecimal;
            for (int i = NUM_BITS - 1; i >= 0; i--) {
                bits[i] = (value % 2 == 0) ? '0' : '1'; // Determine each bit
                value /= 2; // Move to the next bit
            }
        } else {
            // Negative condition: Perform 2's complement conversion
        	// for absolute value
            int value = Math.abs(theDecimal); 

            // Convert the absolute value to binary
            for (int i = NUM_BITS - 1; i >= 0; i--) {
                bits[i] = (value % 2 == 0) ? '0' : '1'; // Determine each bit
                value /= 2; // Move to the next bit
            }
            
            // Flip all bits
            for (int i = 0; i < NUM_BITS; i++) {
                bits[i] = (bits[i] == '0') ? '1' : '0';
            }

            // then, Add 1 to the last significant binary
            boolean carry = true;
            for (int i = NUM_BITS - 1; i >= 0; i--) {
                if (bits[i] == '0' && carry) {
                    bits[i] = '1';
                    carry = false; // Stop carry 1, because already added
                } else if (bits[i] == '1' && carry) {
                    bits[i] = '0'; // Carry continues
                } else {
                    break; // No carry to propagate
                }
            }
        }

        return bits;  // Replace the null return value with a correct return value.
    }
    
    
    /*
     * NOTE: If you wish, you may also include private helper methods in this class.
     */

}
