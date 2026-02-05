import java.util.ListIterator;
import java.util.Optional;

// We use an enum class to have an easier time of switching between 
// different algorithms which have the same function names.
public enum Algorithms {
		
		FIRST_FIT("FIRST_FIT") {
			
			@Override
			public boolean allocate(Memory memory, 
									int pid, 
									int space) {
				
				// Iterates through the holeList to find the first available hole to allocate.
				ListIterator<MemoryBlock> itr = memory.getHoleIterator();
				while ( itr.hasNext() ) {
					
					MemoryBlock hole = itr.next();
					if ( hole.getSpace() > space ) {
						
						Optional<MemoryBlock> newHole = hole.slotProcess(pid, space);
						memory.allocate(pid, hole);
						// Depending on whether 'allocate' returns an object, we set the new
						// hole on the same position, or simply remove it from the list.
						if ( newHole.isPresent() ) {
							
							itr.set( newHole.get() );
							
						} else {
							
							itr.remove();
							
						}
						
						return true;
						
					}
					
				}
				
				return false;
				
			}
			
		},
		
		BEST_FIT("BEST_FIT") {
			
			@Override
			public boolean allocate(Memory memory, 
									int pid, 
									int space) {
				
				ListIterator<MemoryBlock> itr = memory.getHoleIterator();
				MemoryBlock chosenHole = null;
				// For this algorithm, we require an index integer as it
				// will be used later on to set or remove the node in the list.
				int index = 0;
				while ( itr.hasNext() ) {
					
					MemoryBlock hole = itr.next();
					if ( hole.getSpace() > space ) {
						
						if ( chosenHole == null ) {
							
							chosenHole = hole;
							index = itr.previousIndex();
							
						}
						
						if ( chosenHole.getSpace() > hole.getSpace() 
							 && hole.getSpace() > space) {
							
							chosenHole = hole;
							index = itr.previousIndex();
							
						}
						
					}
					
				}
				
				// After finding the best hole, we can then proceed with allocating
				// the process into it.
				if ( chosenHole != null ) {
					
					Optional<MemoryBlock> hole = chosenHole.slotProcess(pid, space);
					memory.allocate(pid, chosenHole);
					itr = memory.getHoleIterator(index);
					if ( hole.isPresent() ) {
						
						itr.next();
						itr.set( hole.get() );
						
					} else {
						
						itr.remove();
						
					}
					
					return true;
					
				} else {
					
					return false;
					
				}
				
			}
			
		},
		
		WORST_FIT("WORST_FIT") {
			
			@Override
			public boolean allocate(Memory memory, 
									int pid, 
									int space) {
				
				ListIterator<MemoryBlock> itr = memory.getHoleIterator();
				MemoryBlock chosenHole = null;
				// For this algorithm, we require an index integer as it
				// will be used later on to set or remove the node in the list.
				int index = 0;
				while ( itr.hasNext() ) {
					
					MemoryBlock hole = itr.next();
					if ( hole.getSpace() > space ) {
						
						if ( chosenHole == null ) {
							
							chosenHole = hole;
							index = itr.previousIndex();
							
						}
						
						if ( chosenHole.getSpace() < hole.getSpace() ) {
							
							chosenHole = hole;
							index = itr.previousIndex();
							
						}
						
					}
					
				}

				// After finding the worst hole, we can then proceed with allocating
				// the process into it.
				if ( chosenHole != null ) {
					
					Optional<MemoryBlock> newHole = chosenHole.slotProcess(pid, space);
					memory.allocate(pid, chosenHole);
					
					itr = memory.getHoleIterator(index);
					if ( newHole.isPresent() ) {
						
						itr.next();
						itr.set( newHole.get() );
						
					} else {
						
						itr.remove();
						
					}
					
					return true;
					
				} else {
					
					return false;
					
				}
				
			}
			
		};

		private final String name;
		
		private Algorithms(String name) {
			
			this.name = name;
			
		}
		
		public String getName() { return this.name; }
		
		// This function changes logic depending on the enum value selected.
		public boolean allocate(Memory memory, 
								int pid, 
								int space) { 
			
			return false; 
			
		}
		
		// Deallocation logic is the same for all three algorithms.
		public void deallocate(Memory memory, int pid) {
			
			MemoryBlock hole = memory.deallocate(pid);
			
			ListIterator<MemoryBlock> itr = memory.getHoleIterator();
			while ( itr.hasNext() ) {
				
				MemoryBlock nextHole = itr.next();
				
				if ( !hole.combineHoles(nextHole) ) {
					
					if ( nextHole.getStart() > hole.getEnd() ) {
				
						itr.set(hole);
						itr.add(nextHole);
						
					} else {
						
						itr.add(hole);
						
					}
					
				} else {

					itr.remove();

				}
				
			}
			
		}
		
	}