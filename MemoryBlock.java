import java.util.Optional;

public class MemoryBlock implements Comparable<MemoryBlock> {
	
	private int start;
	private int end;
	private int pid; // A pid of 0 signifies a hole block.
	
	public MemoryBlock(int start, int end) {
		
		this.start = start;
		this.end = end;
		this.pid = 0;
		
	}
	
	public MemoryBlock(int start, int end, int pid) {
		
		this.start = start;
		this.end = end;
		this.pid = pid;
		
	}
	
	public int getStart() { return this.start; }
	public int getEnd() { return this.end; }
	public int getPid() { return this.pid; }
	
	public int getSpace() { return this.end - this.start; }
	
	public void setStart(int start) { this.start = start; }
	public void setEnd(int end) { this.end = end; }
	public void setPid(int pid) { this.pid = pid; }
	
	// A hole block slots a process in its space, and returns a new
	// Optional object, as there are situations when the block has
	// more space than what the process needs.
	public Optional<MemoryBlock> slotProcess(int pid, int space) {
		
		this.setPid(pid);
		
		if ( this.getSpace() > space ) {
			
			MemoryBlock newHole = new MemoryBlock(this.start + space, this.end);
			this.setEnd(this.start + space);
			
			return Optional.of(newHole);
			
		}
		
		return Optional.empty();
		
	}
	
	// The block is turned back into a hole block by resetting its pid to 0. 
	public void killProcess() { this.setPid(0); }
	
	// Used only for combining hole memory blocks.
	public boolean combineHoles(MemoryBlock other) { 
	
		if ( this.end == other.getStart() 
			 || this.start == other.getEnd() ) {
			
			this.setEnd(other.getEnd()); 
			return true;
			
		}
		
		return false;
		
	}
	
	@Override
	public int compareTo(MemoryBlock other) {
		
		return this.start - other.getStart();
		
	}
	
	@Override
	public String toString() {
		
		String id = ( this.pid == 0) ? "HOLE" : String.format("P%d", this.pid);
		
		return String.format("%s	Space: %d, Slot Position: %d - %d", id, 
																		this.getSpace(),
																		this.start,
																		this.end);
		
	}
	
}