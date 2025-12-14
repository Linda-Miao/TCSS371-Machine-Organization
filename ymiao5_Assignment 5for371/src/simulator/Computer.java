package simulator;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The Computer class is composed of registers, memory, PC, IR, and CC.
 * The Computer can execute a program based on the the instructions in memory.
 *  
 * @author mmuppa
 * @author acfowler 
 * @author Linda Miao 
 * @author Vincent Xu
 * @version 4.1
 */
public class Computer {

	private final static int MAX_MEMORY = 50; //professor set a small memory size for this assignment
	private final static int MAX_REGISTERS = 8; //8 registers (R0 to R7) are standard for LC-3

	private BitString mRegisters[]; // Declares an array to store registers, each represented as a BitString.
	private BitString mMemory[]; // Declares an array to represent memory, each location stored as a BitString.
	// Declares a BitString to represent the Program Counter (PC), which keeps track of the next instruction to execute.
	private BitString mPC; 
	// Declares a BitString to represent the Instruction Register (IR), which holds the current instruction being executed.
	private BitString mIR; 
	// Declares a BitString to represent the Condition Code (CC), used to store flags for conditional execution (e.g., zero, negative, positive flags).
	private BitString mCC; 
	
	/* why it need convert the bitString to replace the multiple form such as binary, decimal and hexadecimal?
	 * Different number systems (decimal, hexadecimal, and binary) store values in
	 * different formats depending on where they are used. But to manage everything uniformly, 
	 * it convert them all into BitString.
	 * 
	 * Source code(user writes): decimal(123), binary(0b1101), hexadecimal(0x1F)
	 * Memory(RAM, Registers): binary only
	 * CPU operations: binary only
	 * Display Output: decimal, hexadecimal,etc
	 * 
	 * PC: stores address of the next instruction to execute. 0000000000001010(stor address 10 in memory)
	 * CC: stores flags for tell the result of the last operation (nzp)
	 * IR: store the current instruction being executed.1101000100000000 (Opcode + operands)
	 */

	/**
	 * Initialize all memory addresses to 0, registers to 0 to 7
	 * PC, IR to 16 bit 0s and CC to 000.
	 */
	public Computer() {
		mPC = new BitString();//create a BitString object for the PC and sets is to 0
		mPC.setUnsignedValue(0);
		mIR = new BitString(); //create a BitString IR for the PC and sets is to 0
		mIR.setUnsignedValue(0);
		mCC = new BitString(); //create a BitString for the CC and sets is to 0,0,0
		mCC.setBits(new char[] { '0', '0', '0' });
		
		// Creates an array of BitString objects for registers. 
		//Registers are small storage areas inside the CPU.
		mRegisters = new BitString[MAX_REGISTERS];
		//Loops through each register, initializes it as a BitString, 
		//and assigns it an index value (0, 1, 2, ...).
		//This loop runs from i = 0 to i = MAX_REGISTERS - 1 and assigns each register its index value.
		for (int i = 0; i < MAX_REGISTERS; i++) {
			mRegisters[i] = new BitString();
			mRegisters[i].setUnsignedValue(i);//let the registers[2] match setUnsignedValue(00000010).UnsignedValue=255=[7:0]
		}
		mMemory = new BitString[MAX_MEMORY]; // Creates an array of BitString objects with size MAX_MEMORY
		for (int i = 0; i < MAX_MEMORY; i++) { // Loops through each element of the memory array
		    mMemory[i] = new BitString(); // Initializes each memory location as a new BitString object
		    mMemory[i].setUnsignedValue(0); //Sets each memory location to have the value of 0 before being used in any further computation
		}

	}
	
	//Helper method for NZP condition code
	private void conditionCodeNZP(BitString destBS) {
        
		int register = destBS.getUnsignedValue(); // getting the register number 
		int value = mRegisters[register].get2sCompValue(); // getting the value from above register
		
		// add code here to set the condition code
		if(value == 0) {
			mCC.setBits(new char[] { '0', '1', '0' });
			  
		}else if(value > 0){
			mCC.setBits(new char[] { '0', '0', '1' });
			  
		}else {
			mCC.setBits(new char[] { '1', '0', '0' });
			  
		}
	} 
	// The public accessory methods shown below are useful for unit testing.
	// Do NOT add public mutator methods (setters)!
	
	/**
	 * @return the registers
	 */
	public BitString[] getRegisters() {
		return copyBitStringArray(mRegisters);
	}

	/**
	 * @return the memory
	 */
	public BitString[] getMemory() {
		return copyBitStringArray(mMemory);
	}

	/**
	 * @return the PC
	 */
	public BitString getPC() {
		return mPC.copy();
	}

	/**
	 * @return the IR
	 */
	public BitString getIR() {
		return mIR.copy();
	}

	/**
	 * @return the CC
	 */
	public BitString getCC() {
		return mCC.copy();
	}
	
	/**
	 * Safely copies a BitString array.
	 * @param theArray the array to copy.
	 * @return a copy of theArray.
	 */
	private BitString[] copyBitStringArray(final BitString[] theArray) {
		//creates a new array bitStrings with the same length as theArray. 
		//It will hold the copies of the BitString objects from the original array.
		BitString[] bitStrings = new BitString[theArray.length];
		//Arrays.setAll is a utility method that allows you to fill an array by applying a function to each index.
		//For each index n, the method copies the BitString from theArray[n] and stores it in bitStrings[n]. 
		//It calls the copy() method on each BitString to ensure that the values are duplicated, not just referenced.
		Arrays.setAll(bitStrings, n -> bitStrings[n] = theArray[n].copy());
		return bitStrings;//contains copies of the original BitString objects.
	}

	/**
	 * Loads a 16 bit word into memory at the given address. 
	 * @param address memory address
	 * @param word data or instruction or address to be loaded into memory
	 */
	private void loadWord(int address, BitString word) {
		if (address < 0 || address >= MAX_MEMORY) {// Step 1: Check if the address is valid
			throw new IllegalArgumentException("Invalid address");//it throws an exception to indicate an error
		}
		//If the address is valid, 
		//this operation overwrites the current value at mMemory[address] with the new word.
		mMemory[address] = word;
	}
	
	/**
	 * Loads a machine code program, as Strings.
	 * @param theWords the Strings that contain the instructions or data.
	 */
	public void loadMachineCode(final String ... theWords) {
		if (theWords.length == 0 || theWords.length >= MAX_MEMORY) {
			throw new IllegalArgumentException("Invalid words");//Check if the input array is valid
		}
		for (int i = 0; i < theWords.length; i++) {//Loop through the provided words and store them in memory
			final BitString instruction = new BitString();//Convert the word from String to BitString
			instruction.setBits(theWords[i].toCharArray());
			loadWord(i, instruction);//Store the BitString in memory at the corresponding index
		}
	}
	
	
	
	// The next 6 methods are used to execute the required instructions:
	// BR, ADD, LD, ST, AND, NOT, TRAP
	
	/**
	 * op   nzp pc9offset
	 * 0000 000 000000000
	 * 
	 * The condition codes specified by bits [11:9] are tested.
	 * If bit [11] is 1, N is tested; if bit [11] is 0, N is not tested.
	 * If bit [10] is 1, Z is tested, etc.
	 * If any of the condition codes tested is 1, the program branches to the memory location specified by
	 * adding the sign-extended PCoffset9 field to the incremented PC.
	 */

	public void executeBranch() {
		// Extracting a portion of mIR to get the NZP condition (Negative, Zero, Positive flags)
		BitString nzp = mIR.substring(4, 3); // Analogy: Imagine a string of data where we pick the section that tells us the status of the flags (NZP), similar to checking the status of a light indicator.

		// Extracting the offset (the number that will be added to the Program Counter)
		BitString offset = mIR.substring(7, 9); // Analogy: This is like checking how much to move forward in a journey based on an instruction — the offset determines the step size.

		// Get the unsigned value of mPC (Program Counter) and add the offset (in 2's complement) to calculate the new Program Counter value.
		int newPC = mPC.getUnsignedValue() + offset.get2sCompValue(); // Analogy: The current position (PC) is adjusted based on the "step size" (offset) — if positive, move forward; if negative, move backward.

		char[] myNzp = nzp.getBits(); // Get the individual bits of the NZP flag (Negative, Zero, Positive) as a char array. 
		char[] otherCc = mCC.getBits(); // Get the bits of the Condition Codes (CC) register as a char array. 

		// Assume we want to check if the branch should be taken based on matching NZP and CC bits
		boolean branchTaken = false; // Initial assumption: don't take the branch.

		for (int i = 0; i < 3; i++) { // Loop through the three NZP flags and CC bits.
		    if (myNzp[i] == '1' && otherCc[i] == '1') { // If both the NZP flag and the corresponding CC flag are '1' (indicating the condition is met)
		        branchTaken = true; // If both match, we will take the branch.
		        break; // No need to check further; branch is already decided.
		    }
		}

		// If the branch is taken, set the new Program Counter to the calculated value.
		if (branchTaken) {
		    mPC.setUnsignedValue(newPC); // Update the Program Counter to the new value, which directs the program to the new instruction.
		} 
		// else {
		     // The branch was not taken, so PC stays at its current value.
		     //System.out.println("DEBUG: Branch NOT taken, PC stays at " + mPC.getUnsignedValue());
		// }

	}

	
	/**
	 * op   dr  sr1      sr2
	 * 0001 000 000 0 00 000
	 * 
	 * OR
	 * 
	 * op   dr  sr1   imm5
	 * 0001 000 000 1 00000
	 * 
	 * If bit [5] is 0, the second source operand is obtained from SR2.
	 * If bit [5] is 1, the second source operand is obtained by sign-extending the imm5 field to 16 bits.
	 * In both cases, the second source operand is added to the contents of SR1 and the
	 * result stored in DR. The condition codes are set, based on whether the result is
	 * negative, zero, or positive.
	 */
	public void executeAdd() {
	    // Get destination register (DR) - bits [11:9] <= index spot and length for DR
	    BitString destBS = mIR.substring(4, 3); 
	    // Extracts the destination register bits (DR) from the instruction (bits [11:9]).
	    // The destination register is where the result of the operation will be stored.
	    
	    int destReg = destBS.getUnsignedValue(); 
	    // Converts the extracted bits (from mIR) into an unsigned integer, identifying the destination register (DR).

	    // Get first source register (SR1) - bits [8:6]
	    BitString sourceBS1 = mIR.substring(7, 3);
	    // Extracts the first source register (SR1) bits (bits [8:6]) from the instruction.
	    // SR1 holds one of the operands for the addition operation.

	    int src1Reg = sourceBS1.getUnsignedValue(); 
	    // Converts the extracted bits (from mIR) into an unsigned integer, identifying the first source register (SR1).

	    // Get value from first source register
	    int src1Value = mRegisters[src1Reg].get2sCompValue(); 
	    // Retrieves the value stored in the first source register (SR1) using `get2sCompValue()`, which returns its 2's complement value.

	    // Get the bit 5 to determine if using SR2 or imm5
	    BitString bitFive = mIR.substring(10, 1); 
	    // Extracts the bit at position 10, which determines whether the instruction uses a second source register (SR2) or an immediate value (imm5).

	    int src2Value; 
	    // Declares a variable to hold the value of the second source operand (either SR2 or imm5).

	    // Check if bit 5 indicates a second source register or an immediate value
	    if(bitFive.getBits()[0] == '0') { 
	        // If bit 5 is '0', it indicates the second operand is another register (SR2).
	        
	        // Using SR2
	        BitString sourceBS2 = mIR.substring(13, 3); 
	        // Extracts the bits for the second source register (SR2) from the instruction (bits [13:11]).

	        int src2Reg = sourceBS2.getUnsignedValue(); 
	        // Converts the extracted bits (from mIR) into an unsigned integer, identifying the second source register (SR2).

	        src2Value = mRegisters[src2Reg].get2sCompValue(); 
	        // Retrieves the value stored in the second source register (SR2) using `get2sCompValue()`, which returns its 2's complement value.
	    } else { 
	        // If bit 5 is '1', it indicates the second operand is an immediate value (imm5).
	        
	        // Using imm5
	        BitString imm5 = mIR.substring(11, 5); 
	        // Extracts the 5-bit immediate value (imm5) from the instruction (bits [11:7]).

	        src2Value = imm5.get2sCompValue(); 
	        // Converts the extracted immediate value into its 2's complement value.
	    }

	    // Perform the addition
	    int result = src1Value + src2Value; 
	    // Performs the addition operation by adding the two operands (SR1 value and SR2 or imm5).

	    // Store the result in the destination register
	    mRegisters[destReg].set2sCompValue(result); 
	    // Stores the result of the addition in the destination register (DR), updating its value with the 2's complement result.

	    // Set the condition code
	    conditionCodeNZP(destBS); 
	    // Calls the `conditionCodeNZP()` method to update the condition codes (N, Z, P) based on the value in the destination register (DR).
	}

	/**
	 * Performs the load operation by placing the data from PC
	 * + PC offset9 bits [8:0]
	 * into DR - bits [11:9]
	 * then sets CC.
	 */
	public void executeLoad() {
		// Extract the DR (destination register) bits [11:9]
		BitString destRegBits = mIR.substring(4, 3);
		// This line is extracting bits from positions 9 to 11 in the instruction (mIR),
		// which represent the destination register (DR) to which the result will be loaded.

		int destReg = destRegBits.getUnsignedValue();
		// Here, the bits extracted in the previous step are converted to an unsigned integer value,
		// which indicates which register (out of 8 possible registers) will hold the result.

		// Extract the PCoffset9 field (bits [8:0])
		BitString offsetBits = mIR.substring(7, 9);
		// This line is extracting the next bits, positions 0 to 8, from the instruction (mIR),
		// which represent the offset used in calculating the memory address to be accessed.

		int offset = offsetBits.get2sCompValue();
		// The extracted offset value is interpreted as a 2's complement number (for signed offsets),
		// which allows for negative values to handle jumps both forward and backward in memory.
		 
		// Calculate the memory address: PC + offset
		// Note: PC is incremented before this method is called in the execute method
		int memAddress = mPC.getUnsignedValue() + offset;
		// The memory address is calculated by subtracting 1 from the current Program Counter (PC),
		// since the PC has already been incremented, and adding the signed offset to this value.
		// This determines the memory location that will be accessed next.
		 
		// Load the value from memory into the destination register
		BitString valueToLoad = mMemory[memAddress].copy();
		// Here, the value at the memory address calculated above (memAddress) is loaded into the valueToLoad.
		// A copy of the BitString at that memory location is created to avoid directly modifying memory.

		mRegisters[destReg].set2sCompValue(valueToLoad.get2sCompValue());
		// This line sets the value of the destination register (as identified by destReg)
		// by copying the 2's complement value from the memory into the register. 
		// The register now holds the value loaded from the memory address calculated previously.


		// Set the condition code based on the value loaded
		conditionCodeNZP(destRegBits);
		// This function (conditionCodeNZP) updates the condition codes (N, Z, P) based on the value
		// loaded into the destination register (destReg). The condition codes indicate whether the 
		// value is negative (N), zero (Z), or positive (P) and can affect branching decisions later.

	}
	
	/**
	 * Store the contents of the register specified by SR
	 * in the memory location whose address is computed by sign-extending bits [8:0] to 16 bits
	 * and adding this value to the incremented PC.
	 */
	public void executeStore() {
		// Extract the SR (source register) bits [11:9]
		BitString sourceRegBits = mIR.substring(4, 3);
		// This line is extracting bits from positions 9 to 11 in the instruction (mIR), 
		// which represent the source register (SR) from which a value will be stored into memory.

		int sourceReg = sourceRegBits.getUnsignedValue();
		// The extracted bits are converted to an unsigned integer value, 
		// which determines which register (out of 8 possible registers) contains the value 
		// that will be stored into memory.

		// Extract the PCoffset9 field (bits [8:0])
		BitString offsetBits = mIR.substring(7, 9);
		// This line is extracting bits from positions 0 to 8 in the instruction (mIR), 
		// which represent the offset used in calculating the memory address where the value will be stored.

		int offset = offsetBits.get2sCompValue();
		// The extracted offset value is interpreted as a 2's complement number, 
		// which allows for both positive and negative offsets when calculating the memory address.
		 
		// Calculate the memory address: PC + offset
		// PC is already incremented in the execute method
		int memAddress = mPC.getUnsignedValue() + offset;
		// The memory address is calculated by adding the offset (which could be positive or negative) to the current Program Counter (PC) value. 
		// Since the PC has already been incremented in the execute method, no further adjustment is needed.
		 
		// Store the value from the source register to memory
		mMemory[memAddress] = mRegisters[sourceReg].copy();
		// This line stores the value from the source register (identified by sourceReg) into memory.
		// The value is copied from the register to avoid modifying the register value directly.
		// The value is stored at the memory address calculated earlier (memAddress).


		// Note: ST does not update the condition code
		// The Store instruction (ST) does not affect the condition codes (N, Z, P), so no condition code update is performed here.

	}
	
	/**
	 * op   dr  sr1      sr2
	 * 0101 000 000 0 00 000
	 * 
	 * OR
	 * 
	 * op   dr  sr1   imm5
	 * 0101 000 000 1 00000
	 * 
	 * If bit [5] is 0, the second source operand is obtained from SR2.
	 * If bit [5] is 1, the second source operand is obtained by sign-extending the imm5 field to 16 bits.
	 * In either case, the second source operand and the contents of SR1 are bitwise ANDed
	 * and the result stored in DR.
	 * The condition codes are set, based on whether the binary value produced, taken as a 2’s complement integer,
	 * is negative, zero, or positive.
	 */
	public void executeAnd() {
		
		BitString destBS = mIR.substring(4, 3); // DR = destBS. 4= index on array (opcode DR first)and the order is from left to right. 3= length of DR
		BitString sourceBS1 = mIR.substring(7, 3); // SR = sourceBS. 7 = index on array. 3=length.
		BitString bitFive = mIR.substring(10, 1); // neither 0 or 1
		BitString x = mRegisters[sourceBS1.getUnsignedValue()]; //the contents of SR1
		BitString y; // this is for SR2 or imm5 
		
		// Check if bitFive indicates an immediate value or a second register operand
		if (bitFive.getBits()[0] == '0') {
		    // If bitFive is 0, then we are dealing with a second source register.
		    BitString sourceBS2 = mIR.substring(13, 3); // Extract the second source register bits
		    y = mRegisters[sourceBS2.getUnsignedValue()]; // Retrieve the contents of the second source register
		} else {
		    // If bitFive is 1, we are dealing with an immediate value (imm5).
		    BitString imm5 = mIR.substring(11, 5); // Extract the immediate value (imm5) bits
		    y = imm5; // Set y to the immediate value
		    BitString z = new BitString(); // Create a new BitString to ensure proper length (16 bits)
		    z.setBits(new char[] {'0','0','0','0','0','0','0','0','0','0','0'}); // Set padding to ensure correct length
		    y = z.append(y); // Append the immediate value to the padding to make it a 16-bit value
		}

		// Perform the bitwise AND operation between the two operands
		for (int i = 0; i < x.getLength(); i++) {
		    // Iterate over each bit in the operands.
		    if (x.getBits()[i] == '1' && y.getBits()[i] == '1') {
		        // If both bits are 1, set the corresponding bit in the destination register to 1.
		        mRegisters[destBS.getUnsignedValue()].getBits()[i] = '1';
		    } else {
		        // Otherwise, set the corresponding bit to 0.
		        mRegisters[destBS.getUnsignedValue()].getBits()[i] = '0';
		    }
		}
		// Performs the AND operation on each bit of the source registers (SR1 and SR2 or imm5) 
		// and stores the result in the destination register (DR).

		// mRegisters[destBS.getUnsignedValue().setUnsignedValue(x.getUnsignedValue & y.getUnsignedValue);
		conditionCodeNZP(destBS);  // Call helper method from condition code.	
	}

	/**
	 * Performs not operation by using the data from the source register (bits[8:6]) 
	 * and inverting and storing in the destination register (bits[11:9]).
	 * Then sets CC.
	 */
	public void executeNot() {
		BitString destBS = mIR.substring(4, 3); // DR = destBS. 4= index on array (opcode DR first)and the order is from left to right. 3= length of DR
		BitString sourceBS = mIR.substring(7, 3); // SR = sourceBS. 7 = index on array. 3=length.
		mRegisters[destBS.getUnsignedValue()] = mRegisters[sourceBS.getUnsignedValue()].copy(); // R2 = R5, that mean R2 copy the value from R5
		mRegisters[destBS.getUnsignedValue()].invert(); // R2 = ~R2 and R2 = negative R5 value. 
		//mRegisters = [R0, R1, R2, R3,R4,R5,R6,R7]
		
		conditionCodeNZP(destBS); // Call helper method from condition code. 
		}
	
	/**
	 * Executes the trap operation by checking the vector (bits [7:0]
	 * 
	 * vector x21 - OUT
	 * vector x25 - HALT
	 * 
	 * @return true if this Trap is a HALT command; false otherwise.
	 */
	public boolean executeTrap() {
		// The halt is initially set to true (meaning stop), 
		//but it might change based on the instructions that follow.
		//boolean halt = true;

		// trap vector (bits [7:0])
		//trapVector stores the value, and vectorValue holds the final result as a number.
	    BitString trapVector = mIR.substring(8, 8);
	    int vectorValue = trapVector.getUnsignedValue();
	    
	    // If the ID (vectorValue) matches 0x21, we know it’s a request to output a character
	    //(like a signal asking you to print something on a screen).
	    if (vectorValue == 0x21) {
	        // OUT: Output the character in R0
	        // Get the character from R0 (only the lower 8 bits matter for ASCII)
	        char outputChar = (char)(mRegisters[0].getUnsignedValue() & 0xFF);
	        System.out.print(outputChar);
	        return false; // Not a HALT, not to stop the execution,printed something, and the program should keep running
	    } else if (vectorValue == 0x25) {
	        // HALT: to stop executing
	        return true; // Signal to stop execution
	    } else {
	        // Unsupported trap vector
	        System.err.println("trap vector not Match: x" + Integer.toHexString(vectorValue));
	        return true; // Better to halt than continue with unsupported trap
	    }		
//		//return halt;

	}
	
	

	/**
	 * This method will execute all the instructions starting at address 0 
	 * until a HALT instruction is encountered. 
	 */
	public void execute() {
		BitString opCodeStr;
		int opCode;
		boolean halt = false;

		while (!halt) {
			
			// Fetch the next instruction
			mIR = mMemory[mPC.getUnsignedValue()];
			// increment the PC
			mPC.addOne();

			// Decode the instruction's first 4 bits 
			// to figure out the opcode
			opCodeStr = mIR.substring(0, 4);
			opCode = opCodeStr.getUnsignedValue();

			// What instruction is this?
			if (opCode == 0) { // BR
				executeBranch();
			} else if (opCode == 1) {  // ADD    0001
				executeAdd();
			} else if (opCode == 2) {  // LD     0010
				executeLoad();
			} else if (opCode == 3) {  // ST     0011
				executeStore();
			} else if (opCode == 5) {  // AND    0101
				executeAnd();
			} else if (opCode == 9) {  // NOT    1001
				executeNot();
			} else if (opCode == 15) { // TRAP   1111
				halt = executeTrap();
			} else {
				throw new UnsupportedOperationException("Illegal opCode: " + opCode);
			}
		}
	}

	/**
	 * Displays the computer's state
	 */
	public void display() {
		System.out.println();
		System.out.print("PC ");
		mPC.display(true);
		System.out.print("   ");

		System.out.print("IR ");
		mIR.display(true);
		System.out.print("   ");

		System.out.print("CC ");
		mCC.display(true);
		System.out.println("   ");
		for (int i = 0; i < MAX_REGISTERS; i++) {
			System.out.printf("R%d ", i);
			mRegisters[i].display(true);
			if (i % 3 == 2) {
				System.out.println();
			} else {
				System.out.print("   ");
			}
		}
		System.out.println();
		for (int i = 0; i < MAX_MEMORY; i++) {
			System.out.printf("%3d ", i);
			mMemory[i].display(true);
			if (i % 3 == 2) {
				System.out.println();
			} else {
				System.out.print("   ");
			}
		}
		System.out.println();
		System.out.println();
	}
}
