package othellobeta;

enum State {
	BLACK,
	WHITE,
	EMPTY
}

public class OthelloEngine {
	private long blackTiles;
	private long whiteTiles;
	private final int SIZE = 8;
	private State turn;
	private int move;
	
	public OthelloEngine() {
		
		this.reset();
		
	}
	
	public long getBlackTiles() {
		return blackTiles;
	}
	
	public long getWhiteTiles( ) {
		return whiteTiles;
	}

	public void reset() {
		
		this.move = 1;
		this.turn = State.BLACK;
		
		blackTiles = 0;
		whiteTiles = 0;
		
		placeTile(3, 3, State.WHITE);
		placeTile(3, 4, State.BLACK);
		placeTile(4, 4, State.WHITE);
		placeTile(4, 3, State.BLACK);
		
		//System.out.println("******************************");
		//System.out.println("********** NEW GAME **********");
		//System.out.println("******************************\n\n");
		
		
	}
	
	/**
	 * Prints the entire board to the console in a readable format
	 */
	public void printBoard() {
		
		System.out.println("Turn #" + move + ". " + (turn == State.BLACK ? "Black" : "White") + " to play.");
		System.out.println("   A  B  C  D  E  F  G  H");
		
		long legalMoves = findLegalMoves(
					turn == State.BLACK ? blackTiles : whiteTiles,
					turn == State.BLACK ? whiteTiles : blackTiles
				);
		
		for (int x = 0; x < SIZE; x++) {
			System.out.print(x+1 + " ");
			for (int y = 0; y < SIZE; y++) {
				
				State state = getState(y, x);
				
				if (state == State.WHITE) {
					System.out.print("\u001B[37m o \u001B[0m");
				} else if (state == State.BLACK) {
					System.out.print("\u001B[30m o \u001B[0m");
				} else if (((long) 1 << toIndex(y, x) & legalMoves) != 0) {
					System.out.print(" - ");
				} else {
					System.out.print("   ");
				}
			}
			System.out.print("\n");
		}
		
	}

	/**
	 * Maps a square at a given column and row to its position in the bit board
	 * @param row
	 * @param column
	 * @return An integer ranging from 0-63 representing its index
	 */
	private int toIndex(int row, int column) {
		return (row * this.SIZE) + column;
	}
	
	/**
	 * Returns the state of any square at a row and column
	 * @param row
	 * @param column
	 * @return The state of the square
	 */
	private State getState(int row, int column) {
		long position = (long) 1 << toIndex(row, column);
		
		if ((blackTiles & position) != 0) {
			return State.BLACK;
		} else if ((whiteTiles & position) != 0) {
			return State.WHITE;
		} else {
			return State.EMPTY;
		}
		
	}
	
	/**
	 * Places a Black or White tile at the given space
	 * @param row
	 * @param column
	 * @param side
	 */
	private void placeTile(int row, int column, State side) {
		long tile = ((long) 1) << toIndex(row, column);
		
		if (side == State.BLACK) {
			blackTiles |= tile;
		} else {
			whiteTiles |= tile;
		}
	}
	
	/**
	 * Shifts a bitboard in a given direction
	 * @param tiles
	 * @param direction
	 * @return
	 */
	private long shift(long tiles, int direction) {
		
		/*final long EXCLUDE_LEFT_COLUMN = 0xfefefefefefefefeL;
		final long EXCLUDE_RIGHT_COLUMN = 0x7F7F7F7F7F7F7F7FL;
		final long EXCLUDE_TOP_ROW = 0xFFFFFFFFFFFFFFL;
		final long EXCLUDE_BOTTOM_ROW = 0xFFFFFFFFFFFFFF00L;*/
		
		final long[] MASKS = {
			0x7F7F7F7F7F7F7F7Fl, // Right
			0x007F7F7F7F7F7F7Fl, // Down-right
			0xFFFFFFFFFFFFFFFFl, // Down
			0x00FEFEFEFEFEFEFEl, // Down-left
			0xFEFEFEFEFEFEFEFEl, // Left
			0xFEFEFEFEFEFEFE00l, // Up-left
			0xFFFFFFFFFFFFFFFFl, // Up
			0x7F7F7F7F7F7F7F00l, // Up-right
		};
		
		final int[] DIRECTIONS = {
          1, // Shift left or right a column
          9, // Shift up or down a row
          8, // Shift diagonally along \
          7  // Shift diagonally along /
		};
		
		if (direction > 3) {
            return tiles << DIRECTIONS[direction % 4] & MASKS[direction];
        } else {
            return tiles >>> DIRECTIONS[direction] & MASKS[direction];
        }
		
	}
	
	/**
	 * 
	 * @param row
	 * @param column
	 * @return If the move was successful or not
	 */
	public long findLegalMoves(long playerTiles, long opponentTiles) {
		long legalMoves = 0;
		
		for (int i = 0; i < 8; i++) {
            long possibleMoves = this.shift(playerTiles, i) & opponentTiles;

            for (int j = 0; j < 5; j++) {

                possibleMoves |= this.shift(possibleMoves, i) & opponentTiles;

            }

            legalMoves |= this.shift(possibleMoves,i) & ~(playerTiles | opponentTiles);
        }
		
		return legalMoves;
	}
	
	/**
	 * 
	 */
	private boolean isValidMove(int row, int column, State perspective) {
		if (row >= 8 || row < 0 || column >= 8 || column < 0)
			return false;
		
		long legalMoves = findLegalMoves(perspective == State.BLACK ? blackTiles : whiteTiles, perspective == State.BLACK ? whiteTiles : blackTiles);
		
		return (legalMoves & ((long) 1 << toIndex(row, column))) != 0;
	}
	
	/**
	 * 
	 */
	public boolean makeMove(int row, int column) {
		if (!isValidMove(row, column, turn))
			return false;
		
		if (turn == State.BLACK) {
			blackTiles |= (long) 1 << toIndex(row, column);
			updateBoard(turn, row, column);
			turn = State.WHITE;
			
			// An additional check for passes
			
			if (findLegalMoves(whiteTiles, blackTiles) == 0)
				turn = State.BLACK;
		} else {
			whiteTiles |= (long) 1 << toIndex(row, column);
			updateBoard(turn, row, column);
			turn = State.BLACK;
			
			// An additional check for passes
			
			if (findLegalMoves(blackTiles, whiteTiles) == 0)
				turn = State.WHITE;
		}
		
		move++;
		
		return true;
	}
	
	public boolean makeMove(String move) {
		System.out.println(this.move + ": " + move);
		if (move.length() != 2)
			return false;
		
		String[] split = move.split("");
		
		return makeMove(((int) split[0].charAt(0)) - 97, Integer.parseInt(split[1])-1);
	}
	
	/**
	 * Flips any sandwhiched tiles. Called after a move has been made
	 * @param perspective
	 * @param row
	 * @param column
	 */
	private void updateBoard(State perspective, int row, int column) {
		
		if (perspective == State.EMPTY)
			return;
		
		long playerTiles;
		long opponentTiles;
		long newTile = (long) 1 << toIndex(row, column);
		long sandwhichedTiles = 0;
		
		if (perspective == State.BLACK) {
			playerTiles = blackTiles;
			opponentTiles = whiteTiles;
		} else {
			playerTiles = whiteTiles;
			opponentTiles = blackTiles;
		}
		
		for (int i = 0; i < 8; i++) {
            long possiblySandwhiched = this.shift(newTile, i) & opponentTiles;

            // Smear the new tile across the board
            for (int j = 0; j < 6; j++) {
                // When it overlaps an opponent tile, mark it as potentially sandwhiched
                possiblySandwhiched |= this.shift(possiblySandwhiched, i) & opponentTiles;
            }

            // If by the end there's an overlap with the playerTiles, there was one to complete the sandwhich
            if ((this.shift(possiblySandwhiched, i) & playerTiles) != 0) {
            	sandwhichedTiles |= possiblySandwhiched;
            }
        }
		
		playerTiles |= sandwhichedTiles;
		opponentTiles &= ~sandwhichedTiles;
		
		
		if (perspective == State.BLACK) {
			blackTiles = playerTiles;
			whiteTiles = opponentTiles;
		} else {
			whiteTiles = playerTiles;
			blackTiles = opponentTiles;
		}
		
	}

}
