package solitaire;

import java.util.List;
import java.util.Random;

//the computer plays random valid moves
public class AutoplayGame extends AbstractGame {
	private final Random rng;

	public AutoplayGame(int boardSize, BoardType boardType) {
		this(boardSize, boardType, new Random());
	}

	//constructor
	public AutoplayGame(int boardSize, BoardType boardType, Random rng) {
		super(boardSize, boardType, solitaire.gameMode.AUTOPLAY);
		this.rng = rng;
	}

	//selects and executes a random move
	@Override
	public void makeMove(int row, int col) {
		List<int[]> moves = board.getAllValidMoves();
		if (moves.isEmpty())
			return;

		int[] m = moves.get(rng.nextInt(moves.size()));
		board.makeMove(m[0], m[1], m[2], m[3]);
		recorder.recordMove(m[0], m[1], m[2], m[3], board.getPegCount(), true);
		notifyBoardChanged();
		notifyAutoplayStep();

		if (board.isGameOver()) {
			recorder.endGame(board.getPegCount());
			notifyGameOver();
		}
	}
}
