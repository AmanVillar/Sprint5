package solitaire;

public class ManualGame extends AbstractGame {
	private int selectedRow = -1;
	private int selectedCol = -1;

	public ManualGame(int boardSize, BoardType boardType) {
		super(boardSize, boardType, solitaire.gameMode.MANUAL);
	}

	@Override
	public void makeMove(int row, int col) {
		if (!hasSelection()) {
			// no peg selected yet, try to select this cell
			if (board.getCell(row, col) == Board.PEG) {
				selectedRow = row;
				selectedCol = col;
				notifyBoardChanged();
			}
			return;
		}
		// de-select selected cell
		if (row == selectedRow && col == selectedCol) {
			clearSelection();
			notifyBoardChanged();
			return;
		}
		// attempt the move
		if (board.isValidMove(selectedRow, selectedCol, row, col)) {
			board.makeMove(selectedRow, selectedCol, row, col);
			recorder.recordMove(selectedRow, selectedCol, row, col, board.getPegCount(), false);
			clearSelection();
			notifyBoardChanged();
			if (board.isGameOver()) {
				recorder.endGame(board.getPegCount());
				notifyGameOver();
			}
		} else {
			// re-select if the player clicked a different peg, otherwise invalid
			if (board.getCell(row, col) == Board.PEG) {
				selectedRow = row;
				selectedCol = col;
				notifyBoardChanged();
			} else {
				clearSelection();
				notifyInvalidMove();
				notifyBoardChanged();
			}
		}
	}

	@Override
	public boolean hasSelection() {
		return selectedRow >= 0;
	}

	@Override
	public int getSelectedRow() {
		return selectedRow;
	}

	@Override
	public int getSelectedCol() {
		return selectedCol;
	}

	private void clearSelection() {
		selectedRow = -1;
		selectedCol = -1;
	}
}
