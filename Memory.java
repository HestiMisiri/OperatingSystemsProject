import java.lang.StringBuilder;
import java.util.List;
import java.util.ListIterator;
import java.util.LinkedList;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map;
import java.util.HashMap;

public class Memory {
	
	// A constant that sets the default space of the Memory object.
	private static final int DEFAULT_SPACE = 1000;
	
	// We split holes and processes into different data structures:
	// We assign holes to a List object which we can iterate through.
	private List<MemoryBlock> holeList;
	// The Map object allows us to call processes at constant time using their id.
	private Map<Integer, MemoryBlock> processTable;
	
	private int totalSpace;
	private int freeSpace;
	
	public Memory() {
		
		this.totalSpace = DEFAULT_SPACE;
		
		this.resetMemory();
		
	}

	public Memory(int allocatedSpace) {
		
		this.totalSpace = allocatedSpace;
		
		this.resetMemory();
		
	}

	public void resetMemory() {
		
		this.freeSpace = totalSpace;
		
		this.holeList = new LinkedList<MemoryBlock>();
		this.holeList.add( new MemoryBlock(0, freeSpace) );
		this.processTable = new HashMap<Integer, MemoryBlock>();
		
	}

	public int getFreeSpace() { return this.freeSpace; }
	public int getAllocatedSpace() {return this.totalSpace - this.freeSpace; }
	public int getTotalSpace() {  return this.totalSpace; };
	public ListIterator<MemoryBlock> getHoleIterator() { 
		
		return this.holeList.listIterator(); 
	
	}
	public ListIterator<MemoryBlock> getHoleIterator(int index) { 
		
		return this.holeList.listIterator(index);
	
	}
	
	// Simply puts a MemoryBlock with a slotted process into the table.
	public void allocate(int pid, MemoryBlock process) {
		
		this.processTable.put(pid, process);
		this.freeSpace = this.freeSpace - process.getSpace();
		
	}
	
	// Removes the process from the table using its pid,
	// and then sets the block into a hole block and returns it.
	public MemoryBlock deallocate(int pid) {
		
		MemoryBlock allocatedHole = processTable.remove(pid);
		allocatedHole.killProcess();
		this.freeSpace = this.freeSpace + allocatedHole.getSpace();
		
		return allocatedHole;
		
	}
	
	// Outputs the entire stored memory in order.
	@Override
	public String toString() {
		
		StringBuilder memory = new StringBuilder();
		
		Set<MemoryBlock> blocks = new TreeSet<>(); 
		blocks.addAll(holeList);
		blocks.addAll(processTable.values());
		
		for ( MemoryBlock block : blocks ) {
			
			memory.append(block.toString());
			memory.append("\n");
			
		}
		
		return memory.toString();
		
	}
	
}