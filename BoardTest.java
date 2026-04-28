package solitaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

	private Board english;
	private Board hexagon;

	@BeforeEach
	void setUp() {
		english = new Board(7, BoardType.ENGLISH);
		hexagon = new Board(7, BoardType.HEXAGON);
	}

	// board initialization
	@Test
	void testEnglishCentreEmpty() {
		assertEquals(Board.EMPTY, english.getCell(3, 3));
	}

	@Test
	void testEnglishInitialPegs() {
		assertEquals(32, english.getPegCount());
	}

	@Test
	void testEnglishCornerInvalid() {
		assertEquals(Board.INVALID, english.getCell(0, 0));
	}

	@Test
	void testHexagonCentreEmpty() {
		assertEquals(Board.EMPTY, hexagon.getCell(3, 3));
	}

	@Test
	void testHexagonCornerInvalid() {
		assertEquals(Board.INVALID, hexagon.getCell(0, 0));
	}

	@Test
	void testHexagonHasPegs() {
		assertTrue(hexagon.getPegCount() > 0);
	}

	@Test
	void testDefaultConstructorEnglish7() {
		Board b = new Board();
		assertEquals(7, b.getSize());
		assertEquals(BoardType.ENGLISH, b.getBoardType());
	}

	@Test
	void testFactoryCreate() {
		Board b = Board.create(5, BoardType.ENGLISH);
		assertEquals(5, b.getSize());
		assertEquals(BoardType.ENGLISH, b.getBoardType());
	}

	@Test
	void testConstantsDistinct() {
		assertNotEquals(Board.INVALID, Board.EMPTY);
		assertNotEquals(Board.INVALID, Board.PEG);
		assertNotEquals(Board.EMPTY, Board.PEG);
	}

	// valid move detection
	@Test
	void testValidMoveRight() {
		assertTrue(english.isValidMove(3, 1, 3, 3));
	}

	@Test
	void testValidMoveLeft() {
		assertTrue(english.isValidMove(3, 5, 3, 3));
	}

	@Test
	void testValidMoveDown() {
		assertTrue(english.isValidMove(1, 3, 3, 3));
	}

	@Test
	void testValidMoveUp() {
		assertTrue(english.isValidMove(5, 3, 3, 3));
	}

	@Test
	void testDiagonalInvalid() {
		assertFalse(english.isValidMove(2, 2, 4, 4));
	}

	@Test
	void testOneCellInvalid() {
		assertFalse(english.isValidMove(3, 2, 3, 3));
	}

	@Test
	void testOccupiedDestInvalid() {
		assertFalse(english.isValidMove(3, 0, 3, 2));
	}

	// move execute
	@Test
	void testMakeMoveDecreasesCount() {
		int before = english.getPegCount();
		english.makeMove(3, 1, 3, 3);
		assertEquals(before - 1, english.getPegCount());
	}

	@Test
	void testMakeMoveUpdatesGrid() {
		english.makeMove(3, 1, 3, 3);
		assertEquals(Board.EMPTY, english.getCell(3, 1));
		assertEquals(Board.EMPTY, english.getCell(3, 2));
		assertEquals(Board.PEG, english.getCell(3, 3));
	}

	@Test
	void testMakeMoveThrowsIfInvalid() {
		assertThrows(IllegalArgumentException.class, () -> english.makeMove(0, 0, 0, 2));
	}

	// game over
	@Test
	void testFreshBoardNotGameOver() {
		assertFalse(english.isGameOver());
	}

	@Test
	void testSize3ImmediatelyOver() {
		assertTrue(new Board(3).isGameOver());
	}

	// getAllValidMoves
	@Test
	void testGetAllValidMovesNotEmptyOnFreshBoard() {
		List<int[]> moves = english.getAllValidMoves();
		assertFalse(moves.isEmpty(), "Fresh board must have valid moves");
		assertEquals(4, moves.size(), "Only 4 moves possible from centre hole initially");
	}

	// randomization
	@Test
	void testRandomiseChangesBoard() {
		int before = english.getPegCount();
		english.randomise(new Random(42));
		// after randomization pegs should be fewer
		assertTrue(english.getPegCount() < before, "Randomisation must reduce peg count by making moves");
	}

	@Test
	void testRandomiseDeterministic() {
		Board b1 = new Board(7, BoardType.ENGLISH);
		Board b2 = new Board(7, BoardType.ENGLISH);
		b1.randomise(new Random(99));
		b2.randomise(new Random(99));
		assertEquals(b1.getPegCount(), b2.getPegCount(), "Same seed must produce same peg count");
	}

	@Test
	void testRandomiseKeepsBoardValid() {
		english.randomise(new Random(7));
		for (int r = 0; r < english.getSize(); r++)
			for (int c = 0; c < english.getSize(); c++) {
				int v = english.getCell(r, c);
				assertTrue(v == Board.INVALID || v == Board.EMPTY || v == Board.PEG);
			}
	}
}
