package solitaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class AutoplayGameTest {

	private AutoplayGame game;
	private TestListener listener;

	static class TestListener implements gameListener {
		int boardChangedCount = 0, gameOverCount = 0, autoplayStepCount = 0;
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
		}

		@Override
		public void onAutoplayStep() {
			autoplayStepCount++;
		}
	}

	@BeforeEach
	void setUp() {
		game = new AutoplayGame(7, BoardType.ENGLISH, new Random(42));
		listener = new TestListener();
		game.setListener(listener);
		game.newGame();
	}

	// game mode
	@Test
	void testGameModeIsAutoplay() {
		assertEquals(gameMode.AUTOPLAY, game.getGameMode());
	}

	@Test
	void testBoardTypeIsEnglish() {
		assertEquals(BoardType.ENGLISH, game.getBoardType());
	}

	// new game
	@Test
	void testNewGameStarts32Pegs() {
		assertEquals(32, game.getBoard().getPegCount());
	}

	@Test
	void testNewGameFiresBoardChanged() {
		assertTrue(listener.boardChangedCount > 0);
	}

	// autoplay move
	@Test
	void testMakeMoveDecreasesCount() {
		int before = game.getBoard().getPegCount();
		game.makeMove(0, 0); // row/col ignored
		assertEquals(before - 1, game.getBoard().getPegCount());
	}

	@Test
	void testMakeMoveFiresBoardChanged() {
		int before = listener.boardChangedCount;
		game.makeMove(0, 0);
		assertTrue(listener.boardChangedCount > before);
	}

	@Test
	void testMakeMoveFiresAutoplayStep() {
		game.makeMove(0, 0);
		assertEquals(1, listener.autoplayStepCount);
	}

	@Test
	void testMakeMoveDoesNothingWhenGameOver() {
		// repeat calling makeMove until no move left
		for (int i = 0; i < 200; i++) {
			if (game.isGameOver())
				break;
			game.makeMove(0, 0);
		}
		assertTrue(game.isGameOver(), "Game must end eventually");
		int pegsBeforeExtra = game.getBoard().getPegCount();
		game.makeMove(0, 0); // should be no-op
		assertEquals(pegsBeforeExtra, game.getBoard().getPegCount());
	}

	// autoplay game over
	@Test
	void testGameEventuallyEnds() {
		for (int i = 0; i < 200; i++) {
			if (game.isGameOver())
				break;
			game.makeMove(0, 0);
		}
		assertTrue(game.isGameOver(), "Autoplay game must eventually have no moves");
		assertEquals(1, listener.gameOverCount, "onGameOver must be fired exactly once");
	}

	@Test
	void testDeterministicWithSameSeed() {
		AutoplayGame g1 = new AutoplayGame(7, BoardType.ENGLISH, new Random(77));
		AutoplayGame g2 = new AutoplayGame(7, BoardType.ENGLISH, new Random(77));
		g1.newGame();
		g2.newGame();
		for (int i = 0; i < 10; i++) {
			g1.makeMove(0, 0);
			g2.makeMove(0, 0);
		}
		assertEquals(g1.getBoard().getPegCount(), g2.getBoard().getPegCount());
	}
}
