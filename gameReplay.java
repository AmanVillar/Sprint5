package solitaire;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class gameReplay {
	public enum StepType {
		MOVE, AUTOPLAY_MOVE, RANDOMIZE, GAME_OVER
	}

	public static class ReplayStep {
		public final StepType type;
		public final int fromRow, fromCol, toRow, toCol;
		public final int pegsLeft;
		public final int stepNumber;

		// move constructor
		ReplayStep(StepType type, int stepNumber, int fromRow, int fromCol, int toRow, int toCol, int pegsLeft) {
			this.type = type;
			this.stepNumber = stepNumber;
			this.fromRow = fromRow;
			this.fromCol = fromCol;
			this.toRow = toRow;
			this.toCol = toCol;
			this.pegsLeft = pegsLeft;
		}

		// event constructor
		ReplayStep(StepType type, int pegsLeft) {
			this(type, 0, -1, -1, -1, -1, pegsLeft);
		}

		@Override
		public String toString() {
			if (type == StepType.RANDOMIZE)
				return "RANDOMIZE pegsLeft=" + pegsLeft;
			if (type == StepType.GAME_OVER)
				return "GAME OVER pegsLeft=" + pegsLeft;
			return String.format("%s %d (%d,%d)->(%d,%d) pegsLeft=%d", type, stepNumber, fromRow, fromCol, toRow, toCol,
					pegsLeft);
		}
	}

	public static class ReplayHeader {
		public final BoardType boardType;
		public final int size;
		public final gameMode gameMode;

		ReplayHeader(BoardType boardType, int size, gameMode gameMode) {
			this.boardType = boardType;
			this.size = size;
			this.gameMode = gameMode;
		}
	}

	private final String filePath;
	private final List<ReplayStep> steps = new ArrayList<>();
	private ReplayHeader header = null;
	private int cursor = 0; //next step index

	public gameReplay(String filePath) {
		this.filePath = filePath;
	}

	public void load() throws IOException {
		steps.clear();
		cursor = 0;
		header = null;

		List<String> lines = Files.readAllLines(Paths.get(filePath));
		if (lines.isEmpty())
			throw new IllegalArgumentException("Log file is empty: " + filePath);

		for (String raw : lines) {
			String line = raw.trim();
			if (line.isEmpty())
				continue;

			if (line.startsWith("GAME START")) {
				header = parseHeader(line);
			} else if (line.startsWith("AUTOPLAY MOVE")) {
				steps.add(parseMove(line, StepType.AUTOPLAY_MOVE));
			} else if (line.startsWith("MOVE")) {
				steps.add(parseMove(line, StepType.MOVE));
			} else if (line.startsWith("RANDOMIZE")) {
				steps.add(parseRandomize(line));
			} else if (line.startsWith("GAME OVER")) {
				steps.add(parseGameOver(line));
			}
		}
		if (header == null)
			throw new IllegalArgumentException("No GAME START line found in: " + filePath);
	}
	//step by step replay
	public boolean hasNext() {
		return cursor < steps.size();
	}

	public ReplayStep next() {
		if (!hasNext())
			throw new IllegalStateException("No more replay steps.");
		return steps.get(cursor++);
	}

	public void rewind() {
		cursor = 0;
	}

	public ReplayHeader getHeader() {
		return header;
	}

	public int getTotalSteps() {
		return steps.size();
	}

	public int getCursor() {
		return cursor;
	}

	public List<ReplayStep> getSteps() {
		return new ArrayList<>(steps);
	}

	public String getFilePath() {
		return filePath;
	}

	//parsers
	private ReplayHeader parseHeader(String line) {
		BoardType type = BoardType.ENGLISH;
		int size = 7;
		gameMode mode = gameMode.MANUAL;

		for (String token : line.split("\\s+")) {
			if (token.startsWith("boardType=")) {
				type = BoardType.fromDisplayName(token.substring("boardType=".length()));
			} else if (token.startsWith("size=")) {
				size = Integer.parseInt(token.substring("size=".length()));
			} else if (token.startsWith("mode=")) {
				String m = token.substring("mode=".length());
				mode = "Autoplay".equalsIgnoreCase(m) ? gameMode.AUTOPLAY : gameMode.MANUAL;
			}
		}
		return new ReplayHeader(type, size, mode);
	}

	private ReplayStep parseMove(String line, StepType type) {
		int stepNum = 0;
		int fromRow = -1, fromCol = -1, toRow = -1, toCol = -1, pegsLeft = 0;
		//parse coords from pattern (r,c)->(r,c)
		int arrowIdx = line.indexOf("->(");
		if (arrowIdx >= 0) {
			int fromOpen = line.lastIndexOf('(', arrowIdx);
			int fromClose = line.indexOf(')', fromOpen);
			String[] from = line.substring(fromOpen + 1, fromClose).split(",");
			fromRow = Integer.parseInt(from[0].trim());
			fromCol = Integer.parseInt(from[1].trim());

			int toOpen = arrowIdx + 2;
			int toClose = line.indexOf(')', toOpen);
			String[] to = line.substring(toOpen + 1, toClose).split(",");
			toRow = Integer.parseInt(to[0].trim());
			toCol = Integer.parseInt(to[1].trim());
		}

		//parse pegsLeft
		int pegIdx = line.indexOf("pegsLeft=");
		if (pegIdx >= 0) {
			String rest = line.substring(pegIdx + "pegsLeft=".length()).trim();
			pegsLeft = Integer.parseInt(rest.split("\\s+")[0]);
		}

		String[] tokens = line.trim().split("\\s+");
		int numIdx = (type == StepType.AUTOPLAY_MOVE) ? 2 : 1;
		if (tokens.length > numIdx) {
			try {
				stepNum = Integer.parseInt(tokens[numIdx]);
			} catch (NumberFormatException ignored) {
			}
		}

		return new ReplayStep(type, stepNum, fromRow, fromCol, toRow, toCol, pegsLeft);
	}

	//parses randomize
	private ReplayStep parseRandomize(String line) {
		int pegsLeft = extractPegsLeft(line);
		return new ReplayStep(StepType.RANDOMIZE, pegsLeft);
	}

	//game over
	private ReplayStep parseGameOver(String line) {
		int pegsLeft = extractPegsLeft(line);
		return new ReplayStep(StepType.GAME_OVER, pegsLeft);
	}

	private int extractPegsLeft(String line) {
		int idx = line.indexOf("pegsLeft=");
		if (idx < 0)
			return 0;
		String rest = line.substring(idx + "pegsLeft=".length()).trim();
		return Integer.parseInt(rest.split("\\s+")[0]);
	}
}
