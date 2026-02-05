import java.security.SecureRandom;
import java.util.Scanner;

public class SimulationInterface {
	
	private static int successfulAllocations;
	private static int failedAllocations;
	
	public static void main(String[] args) {
		
		Scanner input = new Scanner(System.in);
		
		System.out.print("Enter Space: ");
		// Reads the inputted line, and saves only the first token.
		String[] userInput = input.nextLine().split(" ");
		Memory memory = new Memory( Integer.parseInt(userInput[0]) );
		
		String test = String.format("%s%s%s%s%s%s%s%s", 
									"A 1 130\n",
									"A 2 60\n",
									"A 3 200\n",
									"D 2\n",
									"A 4 50\n",
									"A 5 300\n",
									"D 1\n",
									"A 6 120");

		readCommands(test, memory);

		System.out.print("Enter Number of Processes: ");
		// Reads the inputted line, and saves only the first token.
		userInput = input.nextLine().split(" ");
		int numOfProcesses = Integer.parseInt(userInput[0]);

		System.out.println("Range 10-50: \n");
		String commands = generateProcesses(numOfProcesses, 10, 50);
		readCommands(commands, memory);

		System.out.println("Range 50-150: \n");
		commands = generateProcesses(numOfProcesses, 10, 50);
		readCommands(commands, memory);

		input.close();

	}

	// This function parses a list of String commands and calls the functions they
	// refer to, with the appropriate parameters, for each algorithm.
	private static void readCommands(String commands, Memory memory) {

		// This enhanced for loop goes through all the enum values in Algorithms class.
		for ( Algorithms algo : Algorithms.values() ) {
			
			System.out.println(String.format("Algorithm in use: %s", algo.getName()));

			for ( String line : commands.split("\n") ) {
				
				readCommand(algo, memory, line);
				
			}
			
			System.out.println(String.format("Successful Allocations: %d", successfulAllocations));
			System.out.println(String.format("Failed Allocations: %d", failedAllocations));
			System.out.println(String.format("Total Allocated Space: %d", memory.getAllocatedSpace()));
			System.out.println(String.format("Total Free Space: %d", memory.getFreeSpace()));
			System.out.println();
			System.out.println(memory);
			System.out.println();
			
			// After each algorithm usage, the counter and memory is reset.
			resetCount();
			memory.resetMemory();
			
		}

	}
	
	// Parses the string command given and calls the appropriate function from Algorithms class.
	private static void readCommand(Algorithms algo, Memory memory, String command) {
		
		String[] tokens = command.split("\s");
		
		if ( tokens[0].equals("A") ) {
			
			incrementCount( algo.allocate(memory, 
										  Integer.parseInt(tokens[1]), 
										  Integer.parseInt(tokens[2])) );
			
		} else if ( tokens[0].equals("D") ) {
			
			algo.deallocate(memory, Integer.parseInt(tokens[1]));
			
		} else {
			
			throw new IllegalArgumentException("Unknown Command.");
			
		}
		
	}
	
	private static void resetCount() {
		
		successfulAllocations = 0;
		failedAllocations = 0;
		
	}
	
	private static void incrementCount(boolean result) {
		
		if ( result ) {
			
			successfulAllocations++;
			
		} else {
			
			failedAllocations++;
			
		}
		
	}

	// Used to generate a String of random allocation commands.
	private static String generateProcesses(int n, int startRange, int endRange) {

		StringBuilder commands = new StringBuilder();
		SecureRandom rand = new SecureRandom();

		for (int i = 0; i < n-1; i++) {

			int space = rand.nextInt(endRange - startRange) + startRange;
			commands.append(String.format("A %d %d\n", i + 1, space));

		}
		int space = rand.nextInt(endRange - startRange) + startRange;
		commands.append(String.format("A %d %d", n, space));

		return commands.toString();

	}
 	
}