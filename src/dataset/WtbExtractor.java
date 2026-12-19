package dataset;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Iterator;

public class WtbExtractor implements Iterator<Game> {
	private FileInputStream inputStream;
	private BufferedInputStream bufferedStream;
	private DataInputStream dataStream;
	int numberOfGames;
	int numBytesRead = 0;
	boolean hasNext = true;
	

	public WtbExtractor(File wtbFile) {
		try {
			inputStream = new FileInputStream(wtbFile);
			bufferedStream = new BufferedInputStream(inputStream);
			dataStream = new DataInputStream(bufferedStream);
			
			try {
				dataStream.skip(4);
				numberOfGames = Integer.reverseBytes(dataStream.readInt());
				dataStream.skip(8);
				numBytesRead += 16;
			} catch (IOException e) {
				hasNext = false;
			}
			
			
		} catch (FileNotFoundException e) {
			System.out.println("File " + wtbFile + " was not found");
		}
	}

	@Override
	public boolean hasNext() {
		return numBytesRead < (16 + 68 * numberOfGames);
	}

	@Override
	public Game next() {
		
		try {
			int tournID = Integer.reverseBytes(dataStream.readUnsignedShort());
			int blackID = Integer.reverseBytes(dataStream.readUnsignedShort());
			int whiteID = Integer.reverseBytes(dataStream.readUnsignedShort());
			
			dataStream.skip(2);
			
			Game game = new Game(tournID, blackID, whiteID);
			
			for (int i = 0; i < 60; i++) {
				game.addMove(dataStream.read());
			}
			
			return game;
			
		} catch (IOException e) {
			return null;
		}
	}
	
}
