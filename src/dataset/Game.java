package dataset;

public class Game {
	int tournamnetID;
	int playerBlack;
	int playerWhite;
	int[] moves = new int[60];
	int i = 0;
	
	public Game(int tournamentID, int playerBlack, int playerWhite) {
		this.tournamnetID = tournamentID;
		this.playerBlack = playerBlack;
		this.playerWhite = playerWhite;
	}
	
	public void addMove(int move) {
		if (move == 0)
			return;
		
		moves[i++] = move;
		
		//System.out.println(move / 10 + " " + (char) (move % 10 + 96));
	}

}
