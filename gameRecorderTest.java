package solitaire;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class gameRecorderTest {
	private static final String TMP = System.getProperty("java.io.tmpdir");
	private gameRecorder recorder;

	@BeforeEach
	void setUp() {
		recorder = new gameRecorder(TMP, "test_game_log.txt");
	}

	@AfterEach
	void tearDown() {
		new File(TMP + File.separator + "test_game_log.txt").delete();
	}

	// life cycle
	@Test
	void testNotActiveBeforeStart() {
		assertFalse(recorder.isActive(), "Recorder must not be active before startGame()");
	}

	@Test
	void testActiveAfterStart() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		assertTrue(recorder.isActive());
	}

	@Test
	void testNotActiveAfterEnd() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.endGame(5);
		assertFalse(recorder.isActive(), "Recorder must not be active after endGame()");
	}

	@Test
	void testNotActiveAfterAbort() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.abort();
		assertFalse(recorder.isActive());
	}

	// line content
	@Test
	void testStartGameLine() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		List<String> lines = recorder.getLines();
		assertEquals(1, lines.size());
		String line = lines.get(0);
		assertTrue(line.startsWith("GAME START"), "First line must start with GAME START.");
		assertTrue(line.contains("English"), "Must contain board type.");
		assertTrue(line.contains("size=7"), "Must contain size.");
		assertTrue(line.contains("Manual"), "Must contain mode.");
	}

	@Test
	void testRecordManualMove() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.recordMove(3, 1, 3, 3, 31, false);
		List<String> lines = recorder.getLines();
		assertEquals(2, lines.size());
		String line = lines.get(1);
		assertTrue(line.startsWith("MOVE"), "Manual move must start with MOVE.");
		assertTrue(line.contains("(3,1)->(3,3)"), "Must contain from->to.");
		assertTrue(line.contains("pegsLeft=31"), "Must contain peg count.");
	}

	@Test
	void testRecordAutoplayMove() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.AUTOPLAY);
		recorder.recordMove(1, 3, 3, 3, 31, true);
		String line = recorder.getLines().get(1);
		assertTrue(line.startsWith("AUTOPLAY MOVE"), "Autoplay move must start with AUTOPLAY MOVE.");
	}

	@Test
	void testMoveNumberIncrementsPerMove() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.recordMove(3, 1, 3, 3, 31, false);
		recorder.recordMove(1, 3, 3, 3, 30, false);
		assertEquals(2, recorder.getMoveCount());
		assertTrue(recorder.getLines().get(1).contains("  1  "));
		assertTrue(recorder.getLines().get(2).contains("  2  "));
	}

	@Test
	void testRecordRandomise() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.recordRandomise(28);
		String line = recorder.getLines().get(1);
		assertTrue(line.startsWith("RANDOMIZE"), "Randomise line must start with RANDOMIZE");
		assertTrue(line.contains("pegsLeft=28"), "Must contain peg count");
	}

	@Test
	void testEndGameLine() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.endGame(5);
		List<String> lines = recorder.getLines();
		String last = lines.get(lines.size() - 1);
		assertTrue(last.startsWith("GAME OVER"), "Last line must be GAME OVER");
		assertTrue(last.contains("pegsLeft=5"), "Must contain final peg count");
	}

	@Test
	void testAbortClearsLines() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.recordMove(3, 1, 3, 3, 31, false);
		recorder.abort();
		assertTrue(recorder.getLines().isEmpty(), "Abort must clear recorded lines");
	}

	@Test
	void testIgnoresCallsWhenInactive() {
		// no startGame
		recorder.recordMove(3, 1, 3, 3, 31, false);
		recorder.recordRandomise(28);
		recorder.endGame(5);
		assertTrue(recorder.getLines().isEmpty());
		assertEquals(0, recorder.getMoveCount());
	}

	// file input & output
	@Test
	void testFlushWritesFile() throws IOException {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.recordMove(3, 1, 3, 3, 31, false);
		recorder.endGame(5);

		File f = new File(recorder.getFilePath());
		assertTrue(f.exists(), "Log file must exist after endGame()");
		List<String> written = Files.readAllLines(f.toPath());
		assertEquals(3, written.size(), "File must have 3 lines: START, MOVE, GAME OVER");
	}

	@Test
	void testFileContainsCorrectContent() throws IOException {
		recorder.startGame(BoardType.HEXAGON, 5, gameMode.AUTOPLAY);
		recorder.recordMove(2, 1, 2, 3, 11, true);
		recorder.endGame(11);
		List<String> written = Files.readAllLines(Paths.get(recorder.getFilePath()));
		assertTrue(written.get(0).contains("Hexagon"), "File must contain board type");
		assertTrue(written.get(0).contains("size=5"), "File must contain size");
		assertTrue(written.get(1).contains("AUTOPLAY MOVE"), "File must contain autoplay move");
		assertTrue(written.get(2).contains("GAME OVER"), "File must end with GAME OVER");
	}

	@Test
	void testStartGameResetsState() {
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.recordMove(3, 1, 3, 3, 31, false);
		// start a new game
		recorder.startGame(BoardType.HEXAGON, 5, gameMode.AUTOPLAY);
		assertEquals(1, recorder.getLines().size(), "Restart must clear old lines (only START line)");
		assertEquals(0, recorder.getMoveCount(), "Restart must reset move counter");
	}

	@Test
	void testDisabledRecorderDoesNotRecord() {
		recorder.setEnabled(false);
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		recorder.recordMove(3, 1, 3, 3, 31, false);
		recorder.endGame(5);
		assertTrue(recorder.getLines().isEmpty(), "Disabled recorder must not store any lines.");
		assertFalse(new File(recorder.getFilePath()).exists(), "Disabled recorder must not write a file.");
	}

	@Test
	void testEnabledByDefault() {
		assertTrue(recorder.isEnabled(), "Recorder must be enabled by default.");
	}

	@Test
	void testCanBeReEnabledAfterDisable() {
		recorder.setEnabled(false);
		recorder.setEnabled(true);
		recorder.startGame(BoardType.ENGLISH, 7, gameMode.MANUAL);
		assertTrue(recorder.isActive(), "Re-enabled recorder must be active after startGame().");
	}

}
