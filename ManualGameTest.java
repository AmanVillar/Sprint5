package solitaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ManualGameTest {
	private ManualGame game;
	private TestListener listener;

	static class TestListener implements gameListener {
		int boardChangedCount = 0, gameOverCount = 0, invalidCount = 0;
		int lastPegsLeft = -1;

		@Override
		public void onBoardChanged() {
			boardChangedCount++;
		}

		@Override
		public void onGameOver(int pegs) {
			gameOverCount++;
			lastPegsLeft = pegs;
		}

		@Override
		public void onInvalidMove() {
			invalidCount++;
		}
	}

	@BeforeEach
	void setUp() {
		game = new ManualGame(7, BoardType.ENGLISH);
		listener = new TestListener();
		game.setListener(listener);
		game.newGame();
	}

	// new game
	@Test
	void testNewGameResets32Pegs() {
		assertEquals(32, game.getBoard().getPegCount());
	}

	@Test
	void testNewGameClearsSelection() {
		assertFalse(game.hasSelection());
	}

	@Test
	void testNewGameFiresBoardChanged() {
		assertTrue(listener.boardChangedCount > 0);
	}

	// selection and moves
	@Test
	void testClickPegSelectsIt() {
		game.makeMove(3, 1);
		assertTrue(game.hasSelection());
		assertEquals(3, game.getSelectedRow());
		assertEquals(1, game.getSelectedCol());
	}

	@Test
	void testClickEmptyDoesNotSelect() {
		game.makeMove(3, 3); // center is empty
		assertFalse(game.hasSelection());
	}

	@Test
	void testSameCellDeselects() {
		game.makeMove(3, 2);
		assertTrue(game.hasSelection());
		game.makeMove(3, 2);
		assertFalse(game.hasSelection());
	}

	@Test
	void testValidMoveExecuted() {
		game.makeMove(3, 1);
		game.makeMove(3, 3);
		assertEquals(31, game.getBoard().getPegCount());
		assertFalse(game.hasSelection());
	}

	@Test
	void testValidMoveFiresBoardChanged() {
		int before = listener.boardChangedCount;
		game.makeMove(3, 1);
		game.makeMove(3, 3);
		assertTrue(listener.boardChangedCount > before);
	}

	@Test
	void testInvalidMoveClearsSelection() {
		// valid move
		game.makeMove(3, 1);
		game.makeMove(3, 3);
		// invalid
		game.makeMove(3, 3);
		game.makeMove(3, 1);
		assertTrue(listener.invalidCount > 0);
		assertFalse(game.hasSelection());
	}

	// game over
	@Test
	void testFreshGameNotOver() {
		assertFalse(game.isGameOver());
	}

	// game mode
	@Test
	void testGameModeIsManual() {
		assertEquals(gameMode.MANUAL, game.getGameMode());
	}

	@Test
	void testBoardTypeIsEnglish() {
		assertEquals(BoardType.ENGLISH, game.getBoardType());
	}
}
