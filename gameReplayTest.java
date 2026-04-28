package solitaire;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class gameReplayTest {
	private static final String TMP = System.getProperty("java.io.tmpdir");
	private static final String LOG = TMP + File.separator + "test_replay.txt";

	// helpers
	private void writeLog(String... lines) throws IOException {
		try (PrintWriter pw = new PrintWriter(new FileWriter(LOG, false))) {
			for (String l : lines)
				pw.println(l);
		}
	}

	@AfterEach
	void cleanup() {
		new File(LOG).delete();
	}

	// header parsing
	@Test
	void testHeaderEnglishManual() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00",
				"GAME OVER  pegsLeft=5  2024-01-01 10:05:00");
		gameReplay r = new gameReplay(LOG);
		r.load();
		assertEquals(BoardType.ENGLISH, r.getHeader().boardType);
		assertEquals(7, r.getHeader().size);
		assertEquals(gameMode.MANUAL, r.getHeader().gameMode);
	}

	@Test
	void testHeaderHexagonAutoplay() throws IOException {
		writeLog("GAME START  boardType=Hexagon  size=5  mode=Autoplay  2024-01-01 10:00:00",
				"GAME OVER  pegsLeft=3  2024-01-01 10:02:00");
		gameReplay r = new gameReplay(LOG);
		r.load();
		assertEquals(BoardType.HEXAGON, r.getHeader().boardType);
		assertEquals(5, r.getHeader().size);
		assertEquals(gameMode.AUTOPLAY, r.getHeader().gameMode);
	}

	// step parsing
	@Test
	void testParsesManualMove() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00",
				"MOVE  1  (3,1)->(3,3)  pegsLeft=31", "GAME OVER  pegsLeft=31  2024-01-01 10:01:00");
		gameReplay r = new gameReplay(LOG);
		r.load();

		assertTrue(r.hasNext());
		gameReplay.ReplayStep step = r.next();
		assertEquals(gameReplay.StepType.MOVE, step.type);
		assertEquals(1, step.stepNumber);
		assertEquals(3, step.fromRow);
		assertEquals(1, step.fromCol);
		assertEquals(3, step.toRow);
		assertEquals(3, step.toCol);
		assertEquals(31, step.pegsLeft);
	}

	@Test
	void testParsesAutoplayMove() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Autoplay  2024-01-01 10:00:00",
				"AUTOPLAY MOVE  2  (1,3)->(3,3)  pegsLeft=30", "GAME OVER  pegsLeft=30  2024-01-01 10:01:00");
		gameReplay r = new gameReplay(LOG);
		r.load();

		gameReplay.ReplayStep step = r.next();
		assertEquals(gameReplay.StepType.AUTOPLAY_MOVE, step.type);
		assertEquals(2, step.stepNumber);
		assertEquals(1, step.fromRow);
		assertEquals(3, step.fromCol);
		assertEquals(3, step.toRow);
		assertEquals(3, step.toCol);
		assertEquals(30, step.pegsLeft);
	}

	@Test
	void testParsesRandomize() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00", "RANDOMIZE  pegsLeft=28",
				"GAME OVER  pegsLeft=5  2024-01-01 10:02:00");
		gameReplay r = new gameReplay(LOG);
		r.load();

		gameReplay.ReplayStep step = r.next();
		assertEquals(gameReplay.StepType.RANDOMIZE, step.type);
		assertEquals(28, step.pegsLeft);
	}

	@Test
	void testParsesGameOver() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00",
				"GAME OVER  pegsLeft=5  2024-01-01 10:05:00");
		gameReplay r = new gameReplay(LOG);
		r.load();

		gameReplay.ReplayStep step = r.next();
		assertEquals(gameReplay.StepType.GAME_OVER, step.type);
		assertEquals(5, step.pegsLeft);
	}

	// step and count
	@Test
	void testTotalStepsCount() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00",
				"MOVE  1  (3,1)->(3,3)  pegsLeft=31", "MOVE  2  (5,3)->(3,3)  pegsLeft=30", "RANDOMIZE  pegsLeft=27",
				"GAME OVER  pegsLeft=5  2024-01-01 10:05:00");
		gameReplay r = new gameReplay(LOG);
		r.load();
		assertEquals(4, r.getTotalSteps());
	}

	@Test
	void testHasNextFalseAfterExhausted() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00",
				"GAME OVER  pegsLeft=5  2024-01-01 10:05:00");
		gameReplay r = new gameReplay(LOG);
		r.load();
		r.next(); // game over
		assertFalse(r.hasNext());
	}

	@Test
	void testNextThrowsWhenExhausted() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00",
				"GAME OVER  pegsLeft=5  2024-01-01 10:05:00");
		gameReplay r = new gameReplay(LOG);
		r.load();
		r.next();
		assertThrows(IllegalStateException.class, r::next);
	}

	@Test
	void testRewindResetsToStart() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00",
				"MOVE  1  (3,1)->(3,3)  pegsLeft=31", "GAME OVER  pegsLeft=31  2024-01-01 10:01:00");
		gameReplay r = new gameReplay(LOG);
		r.load();
		r.next();
		r.next();
		assertFalse(r.hasNext());
		r.rewind();
		assertTrue(r.hasNext());
		assertEquals(0, r.getCursor());
	}

	@Test
	void testCursorAdvancesCorrectly() throws IOException {
		writeLog("GAME START  boardType=English  size=7  mode=Manual  2024-01-01 10:00:00",
				"MOVE  1  (3,1)->(3,3)  pegsLeft=31", "MOVE  2  (5,3)->(3,3)  pegsLeft=30",
				"GAME OVER  pegsLeft=30  2024-01-01 10:01:00");
		gameReplay r = new gameReplay(LOG);
		r.load();
		assertEquals(0, r.getCursor());
		r.next();
		assertEquals(1, r.getCursor());
		r.next();
		assertEquals(2, r.getCursor());
		r.next();
		assertEquals(3, r.getCursor());
	}

	// error handling
	@Test
	void testLoadThrowsForMissingFile() {
		gameReplay r = new gameReplay("/nonexistent/path/file.txt");
		assertThrows(IOException.class, r::load);
	}

	@Test
	void testLoadThrowsForEmptyFile() throws IOException {
		writeLog(); // empty
		gameReplay r = new gameReplay(LOG);
		assertThrows(IllegalArgumentException.class, r::load);
	}

	@Test
	void testLoadThrowsWhenNoGameStartLine() throws IOException {
		writeLog("MOVE  1  (3,1)->(3,3)  pegsLeft=31");
		gameReplay r = new gameReplay(LOG);
		assertThrows(IllegalArgumentException.class, r::load);
	}

	// gameRecorder writes, gameReplay reads
	@Test
	void testRoundTripRecordAndReplay() throws IOException {
		gameRecorder rec = new gameRecorder(TMP, "test_replay.txt");
		rec.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		rec.recordMove(3, 1, 3, 3, 31, false);
		rec.recordMove(5, 3, 3, 3, 30, false);
		rec.recordRandomise(27);
		rec.endGame(5);

		gameReplay rep = new gameReplay(LOG);
		rep.load();

		assertEquals(BoardType.ENGLISH, rep.getHeader().boardType);
		assertEquals(7, rep.getHeader().size);
		assertEquals(4, rep.getTotalSteps()); // 2 moves, randomize, game over

		gameReplay.ReplayStep s1 = rep.next();
		assertEquals(gameReplay.StepType.MOVE, s1.type);
		assertEquals(3, s1.fromRow);
		assertEquals(1, s1.fromCol);
		assertEquals(3, s1.toRow);
		assertEquals(3, s1.toCol);
		assertEquals(31, s1.pegsLeft);

		gameReplay.ReplayStep s2 = rep.next();
		assertEquals(gameReplay.StepType.MOVE, s2.type);
		assertEquals(30, s2.pegsLeft);

		gameReplay.ReplayStep s3 = rep.next();
		assertEquals(gameReplay.StepType.RANDOMIZE, s3.type);
		assertEquals(27, s3.pegsLeft);

		gameReplay.ReplayStep s4 = rep.next();
		assertEquals(gameReplay.StepType.GAME_OVER, s4.type);
		assertEquals(5, s4.pegsLeft);

		assertFalse(rep.hasNext());
	}
}
