package solitaire;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class gameRecorder {

	private static final DateTimeFormatter TIMESTAMP_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	private static final DateTimeFormatter FILE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

	private final List<String> lines = new ArrayList<>();
	private final String filePath;
	private int moveNumber = 0;
	private boolean active = false;
	private boolean enabled = true; 

	public gameRecorder(String directory) {
		String ts = LocalDateTime.now().format(FILE_FMT);
		this.filePath = directory + File.separator + "game_log_" + ts + ".txt";
	}

	gameRecorder(String directory, String filename) {
		this.filePath = directory + File.separator + filename;
	}

	//enables/disables recording
	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isEnabled() {
		return enabled;
	}
	
	//starts a new recording
	public void startGame(BoardType boardType, int size, gameMode mode) {
		lines.clear();
		moveNumber = 0;
		active = enabled; //only activate if recording is enabled
		if (!active)
			return;
		lines.add(String.format("GAME START  boardType=%s  size=%d  mode=%s  %s", boardType.getDisplayName(), size,
				mode.getDisplayName(), LocalDateTime.now().format(TIMESTAMP_FMT)));
	}
	//records either manual or autoplay
	public void recordMove(int fromRow, int fromCol, int toRow, int toCol, int pegsLeft, boolean autoplay) {
		if (!active)
			return;
		moveNumber++;
		String prefix = autoplay ? "AUTOPLAY MOVE" : "MOVE";
		lines.add(String.format("%s  %d  (%d,%d)->(%d,%d)  pegsLeft=%d", prefix, moveNumber, fromRow, fromCol, toRow,
				toCol, pegsLeft));
	}
	//records random moves
	public void recordRandomise(int pegsLeft) {
		if (!active)
			return;
		lines.add(String.format("RANDOMIZE  pegsLeft=%d", pegsLeft));
	}
	//records game over
	public void endGame(int pegsLeft) {
		if (!active)
			return;
		lines.add(String.format("GAME OVER  pegsLeft=%d  %s", pegsLeft, LocalDateTime.now().format(TIMESTAMP_FMT)));
		active = false;
		flush();
	}

	public void abort() {
		active = false;
		lines.clear();
	}

	//file i/o
	public void flush() {
		if (lines.isEmpty())
			return;
		try (PrintWriter pw = new PrintWriter(new FileWriter(filePath, false))) {
			for (String line : lines)
				pw.println(line);
		} catch (IOException e) {
			System.err.println("[GameRecorder] Could not write log: " + e.getMessage());
		}
	}


	public String getFilePath() {
		return filePath;
	}

	public List<String> getLines() {
		return new ArrayList<>(lines);
	}

	public int getMoveCount() {
		return moveNumber;
	}

	public boolean isActive() {
		return active;
	}
}
