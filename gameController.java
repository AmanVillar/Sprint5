package solitaire;

import javax.swing.Timer;
import java.io.IOException;

public class gameController {

	private AbstractGame game;
	private gameListener listener;
	private int boardSize = 7;
	private BoardType boardType = BoardType.ENGLISH;
	private gameMode GameMode = gameMode.MANUAL;

	//autoplay timer
	private static final int AUTOPLAY_DELAY = 400;
	private Timer autoplayTimer;
	
	//replay state 
	private static final int REPLAY_DELAY = 600;
	private gameReplay replayer = null;
	private Timer replayTimer;

	public gameController() {
		game = new ManualGame(boardSize, boardType);
		game.newGame();
	}

	public void setListener(gameListener listener) {
		this.listener = listener;
		game.setListener(listener);
	}

	public void setBoardSize(int size) {
		this.boardSize = size;
	}

	public void setBoardType(BoardType t) {
		this.boardType = t;
	}

	public void setGameMode(gameMode m) {
		this.GameMode = m;
	}

	public void setRecordingEnabled(boolean enabled) {
		game.setRecordingEnabled(enabled);
	}

	//new game with current settings and records
	public void newGame() {
		stopAutoplay();
		stopReplay();
		if (GameMode == gameMode.AUTOPLAY) {
			game = new AutoplayGame(boardSize, boardType);
		} else {
			game = new ManualGame(boardSize, boardType);
		}
		game.setListener(listener);
		game.newGame();
	}

	public void handleCellClick(int row, int col) {
		if (GameMode == gameMode.MANUAL && replayer == null) {
			game.makeMove(row, col);
		}
	}
	//reandomizes the board state
	public void randomise() {
		if (!game.isGameOver() && replayer == null)
			game.randomise();
	}
	//starts autoplay
	public void startAutoplay() {
		if (autoplayTimer != null && autoplayTimer.isRunning())
			return;
		autoplayTimer = new Timer(AUTOPLAY_DELAY, e -> {
			if (game.isGameOver()) {
				stopAutoplay();
				return;
			}
			game.makeMove(0, 0);
		});
		autoplayTimer.start();
	}
	//stops autoplay
	public void stopAutoplay() {
		if (autoplayTimer != null)
			autoplayTimer.stop();
	}

	//load file and replay
	public void loadReplay(String filePath) throws IOException {
		stopAutoplay();
		stopReplay();

		replayer = new gameReplay(filePath);
		replayer.load();

		gameReplay.ReplayHeader h = replayer.getHeader();
		boardSize = h.size;
		boardType = h.boardType;
		GameMode = h.gameMode;

		if (GameMode == gameMode.AUTOPLAY) {
			game = new AutoplayGame(boardSize, boardType);
		} else {
			game = new ManualGame(boardSize, boardType);
		}
		game.setListener(listener);
		game.setRecordingEnabled(false); //don't re-record the replay
		game.newGame();

		if (listener != null)
			listener.onBoardChanged();
	}

	public void startReplay() {
		if (replayer == null || !replayer.hasNext())
			return;
		if (replayTimer != null && replayTimer.isRunning())
			return;

		replayTimer = new Timer(REPLAY_DELAY, e -> {
			if (replayer == null || !replayer.hasNext()) {
				stopReplay();
				return;
			}
			applyNextReplayStep();
		});
		replayTimer.start();
	}

	public void stopReplay() {
		if (replayTimer != null)
			replayTimer.stop();
	}

	public void cancelReplay() {
		stopReplay();
		replayer = null;
	}

	private void applyNextReplayStep() {
		gameReplay.ReplayStep step = replayer.next();
		Board board = game.getBoard();

		switch (step.type) {
		case MOVE:
		case AUTOPLAY_MOVE:
			// Apply the recorded move directly to the board
			if (board.isValidMove(step.fromRow, step.fromCol, step.toRow, step.toCol)) {
				board.makeMove(step.fromRow, step.fromCol, step.toRow, step.toCol);
			}
			if (listener != null)
				listener.onBoardChanged();
			if (listener != null)
				listener.onReplayStep(replayer.getCursor(), replayer.getTotalSteps());
			break;

		case RANDOMIZE:
			// Cannot replay exact randomise positions; skip to last recorded pegs
			// by applying moves until peg count matches (or just notify board changed)
			if (listener != null)
				listener.onBoardChanged();
			break;

		case GAME_OVER:
			stopReplay();
			if (listener != null)
				listener.onGameOver(step.pegsLeft);
			break;
		}

		// If replayer exhausted, fire game over
		if (!replayer.hasNext() && step.type != gameReplay.StepType.GAME_OVER) {
			stopReplay();
			if (listener != null)
				listener.onGameOver(board.getPegCount());
		}
	}

	public Board getBoard() {
		return game.getBoard();
	}

	public int getBoardSize() {
		return boardSize;
	}

	public BoardType getBoardType() {
		return boardType;
	}

	public gameMode getGameMode() {
		return GameMode;
	}

	public boolean hasSelection() {
		return game.hasSelection();
	}

	public int getSelectedRow() {
		return game.getSelectedRow();
	}

	public int getSelectedCol() {
		return game.getSelectedCol();
	}

	public boolean isGameOver() {
		return game.isGameOver();
	}

	public boolean isReplaying() {
		return replayTimer != null && replayTimer.isRunning();
	}

	public boolean hasReplayLoaded() {
		return replayer != null;
	}

	public int getReplayStep() {
		return replayer != null ? replayer.getCursor() : 0;
	}

	public int getReplayTotal() {
		return replayer != null ? replayer.getTotalSteps() : 0;
	}

	public String getLastLogPath() {
		return game.getLastLogPath();
	}
}
