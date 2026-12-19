package test;

import dataset.WtbExtractor;
import othellobeta.OthelloEngine;

import java.io.File;
import java.util.Scanner;

public class Main {
	
	public static void main(String[] args) {
		
		System.out.println("******************************");
		System.out.println("******** OTHELLO BETA ********");
		System.out.println("******************************\n");

		System.out.println("What would you like to do?");
		System.out.println("1. Generate a new dataset");
		System.out.println("2. Play a game");
		
		System.out.print("\nEnter your response: ");
		
		Scanner scanner = new Scanner(System.in);
		
		int response = scanner.nextInt();
		
		if (response == 1) {
			handleDatasetInput(scanner);
		} else if (response == 2) {
			handleGameInput(scanner);
		}
		
	}

	private static void handleGameInput(Scanner scanner) {
		
		OthelloEngine engine = new OthelloEngine();
		
		engine.printBoard();
		
		//String[] moves = {"f5","d6","c3","d3","c4","f4","c5","b3","c2","e3","d2","c1","d1","e1","e2","g6","a3","e6","f3","b5","g5","f1","b4","a4","a6","a5","c6","b6","d7","e7","g4","f2","c7","c8","b2","d8","e8","f8","b1","f7","f6","h3","h5","a1","a2","h6","h4","g3","g8","b7","b8","a8","a7","h8","g1","h1","h7","g7","h2","g2"};
		
		String[] moves = {"c4","e3","f4","c5","e6","d6","c3","d3","f3","f5","g6","g5","b6","b5","d7","e7","a5","d8","h6","b4","a4","b3","a3","g4","g3","h4","h5","h7","f8","h3","c7","c6","g7","h2","f7","f6","e8","c8","b8","h8","b7","g8","a8","a7","a6","f2","g1","e1","g2","h1","f1","e2","d2","d1","c1","c2","b2","b1","a1","a2"};
		for (String move : moves) {
			
			boolean success = engine.makeMove(move);
			
			System.out.println(success);
			
			engine.printBoard();
			
		}
		
	}

	private static void handleDatasetInput(Scanner scanner) {
		
		WtbExtractor extractor = new WtbExtractor(new File("WTH_2026.wtb"), "dataset.jsonl");
		
		extractor.writeToOutFile();
		
	}

}
