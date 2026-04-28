package solitaire;

public abstract class AbstractGame {
	protected Board board;
	protected final int boardSize;
	protected final BoardType boardType;
	protected final gameMode gameMode;
	protected gameListener listener;
	protected gameRecorder recorder;

	protected AbstractGame(int boardSize, BoardType boardType, gameMode gameMode) {
		this.boardSize = boardSize;
		this.boardType = boardType;
		this.gameMode = gameMode;
		this.board = Board.create(boardSize, boardType);
		this.recorder = new gameRecorder(".");
	}

	//listener
	public void setListener(gameListener listener) {
		this.listener = listener;
	}

	protected void notifyBoardChanged() {
		if (listener != null)
			listener.onBoardChanged();
	}

	protected void notifyGameOver() {
		if (listener != null)
			listener.onGameOver(board.getPegCount());
	}

	protected void notifyInvalidMove() {
		if (listener != null)
			listener.onInvalidMove();
	}

	protected void notifyAutoplayStep() {
		if (listener != null)
			listener.onAutoplayStep();
	}

	//enables or disable recording
	public void setRecordingEnabled(boolean enabled) {
		recorder.setEnabled(enabled);
	}

	public boolean isRecordingEnabled() {
		return recorder.isEnabled();
	}

	public String getLastLogPath() {
		return recorder.getFilePath();
	}

	//resets board
	public void newGame() {
		recorder.abort();
		board = Board.create(boardSize, boardType);
		recorder.startGame(boardType, boardSize, gameMode);
		notifyBoardChanged();
	}

	//randomizes
	public void randomise() {
		board.randomise();
		recorder.recordRandomise(board.getPegCount());
		notifyBoardChanged();
		if (board.isGameOver()) {
			recorder.endGame(board.getPegCount());
			notifyGameOver();
		}
	}

	//performs a move, autoplay picks a random move
	public abstract void makeMove(int row, int col);

	public Board getBoard() {
		return board;
	}

	public BoardType getBoardType() {
		return boardType;
	}

	public gameMode getGameMode() {
		return gameMode;
	}

	public int getBoardSize() {
		return boardSize;
	}

	public boolean isGameOver() {
		return board.isGameOver();
	}

	//default
	public boolean hasSelection() {
		return false;
	}

	public int getSelectedRow() {
		return -1;
	}

	public int getSelectedCol() {
		return -1;
	}
}
