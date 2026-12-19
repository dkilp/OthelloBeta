package dataset;

import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import othellobeta.OthelloEngine;


/**
 * Class that read a .wtb file and turns the games into positions for the dataset.
 * Very messy and can be improved, but it works
 */
public class WtbExtractor {
	private FileInputStream inputStream;
	private BufferedInputStream bufferedStream;
	private DataInputStream dataStream;
	BufferedWriter writer;
	OthelloEngine engine = new OthelloEngine();
	int numberOfGames;
	int numBytesRead = 0;
	boolean hasNext = true;
	

	public WtbExtractor(File wtbFile, String outFile) {
		
		try {
			writer = new BufferedWriter(new FileWriter(outFile));
			inputStream = new FileInputStream(wtbFile);
			bufferedStream = new BufferedInputStream(inputStream);
			dataStream = new DataInputStream(bufferedStream);

			dataStream.skip(4);
			numberOfGames = Integer.reverseBytes(dataStream.readInt());
			dataStream.skip(8);
			numBytesRead += 16;
			
		} catch (FileNotFoundException e) {
			System.out.println("File " + wtbFile + " was not found");
		} catch (IOException e) {
			
		}
	}

	public void writeToOutFile() {
		
		for (int j = 0; j < 100; j++) {
		
		engine.reset();
		
		try {
			int tournID = Short.reverseBytes((short)dataStream.readUnsignedShort());
			int blackID = Short.reverseBytes((short)dataStream.readUnsignedShort());
			int whiteID = Short.reverseBytes((short)dataStream.readUnsignedShort());
			
			dataStream.skip(2);
			
			
			for (int i = 0; i < 60; i++) {
				int move = dataStream.read();
				
				if (move == 0)
					break;
				//System.out.println(move);
				boolean v =engine.makeMove(move % 10 - 1, move / 10 - 1);
				
				writer.write("{\"tournID\":" + tournID + ",");
				writer.write("\"blackID\":" + blackID + ",");
				writer.write("\"whiteID\":" + whiteID + ",");
				writer.write("\"turn\":" + (i+1)+ ",");
				writer.write("\"move\":" + (char) (move % 10 + 96) + "" + move / 10 + ",");
				writer.write("\"blackTiles\":" + Long.toUnsignedString(engine.getBlackTiles())+",");
				writer.write("\"whiteTiles\":" + Long.toUnsignedString(engine.getWhiteTiles())+"}");
				
			}
			
		} catch (IOException e) {
			System.out.println(e);
		}
		
		}
		
		try {
			writer.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
}
