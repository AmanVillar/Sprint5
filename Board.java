package solitaire;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Board {
    public static final int INVALID = 2;
    public static final int EMPTY = 0;
    public static final int PEG = 1;

    private final int size;
    private final BoardType boardType;
    private final int[][] grid;
    private int pegCount;
    //board construction
    public Board(int size, BoardType boardType) {
        if (size < 3 || size % 2 == 0)
            throw new IllegalArgumentException("Board size must be an odd number >= 3");
        this.size = size;
        this.boardType = boardType;
        this.grid = new int[size][size];
        init();
    }
    public Board() { 
    	this(7, BoardType.ENGLISH); 
    	}
    public Board(int size) { 
    	this(size, BoardType.ENGLISH); 
    	}

    public static Board create(int size, BoardType type) { 
    	return new Board(size, type); 
    	}
    //initialization
    private void init() {
        switch (boardType) {
            case HEXAGON: initHexagon(); break;
            default: initEnglish(); break;
        }
    }

    private void initEnglish() {
        int arm = size / 3, center = size / 2;
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++) {
                boolean inCol = (c >= arm && c < size - arm);
                boolean inRow = (r >= arm && r < size - arm);
                grid[r][c] = (inCol || inRow) ? PEG : INVALID;
            }
        grid[center][center] = EMPTY;
        countPegs();
    }
    //hexagon layout
    private void initHexagon() {
        int center = size / 2;
        for (int r = 0; r < size; r++) {
            int offset   = Math.abs(r - center);
            int colStart = offset;
            int colEnd   = size - offset;
            for (int c = 0; c < size; c++)
                grid[r][c] = (c >= colStart && c < colEnd) ? PEG : INVALID;
        }
        grid[center][center] = EMPTY;
        countPegs();
    }

    private void countPegs() {
        pegCount = 0;
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                if (grid[r][c] == PEG) pegCount++;
    }
    
    public int getSize() { 
    	return size; 
    	}
    public BoardType getBoardType() { 
    	return boardType; 
    	}
    public int getPegCount() {
    	return pegCount; 
    	}
    public int getCell(int r, int c) { 
    	return grid[r][c]; 
    	}
    
    public int[][] getGridCopy() {
        int[][] copy = new int[size][size];
        for (int r = 0; r < size; r++) copy[r] = grid[r].clone();
        return copy;
    }
    //move logic
    public boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!inBounds(fromRow, fromCol) || !inBounds(toRow, toCol)) return false;
        if (grid[fromRow][fromCol] != PEG)   return false;
        if (grid[toRow][toCol] != EMPTY) return false;
        int dr = toRow - fromRow, dc = toCol - fromCol;
        if (!((Math.abs(dr)==2 && dc==0) || (Math.abs(dc)==2 && dr==0))) return false;
        return grid[fromRow + dr/2][fromCol + dc/2] == PEG;
    }

    public void makeMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!isValidMove(fromRow, fromCol, toRow, toCol))
            throw new IllegalArgumentException(
                String.format("Invalid move: (%d,%d)->(%d,%d)", fromRow, fromCol, toRow, toCol));
        int midRow = (fromRow + toRow) / 2, midCol = (fromCol + toCol) / 2;
        grid[fromRow][fromCol] = EMPTY;
        grid[midRow][midCol] = EMPTY;
        grid[toRow][toCol] = PEG;
        pegCount--;
    }
    //random
    public void randomise(Random rng) {
        int steps = size * 3;
        for (int i = 0; i < steps; i++) {
            List<int[]> moves = getAllValidMoves();
            if (moves.isEmpty()) break;
            int[] m = moves.get(rng.nextInt(moves.size()));
            makeMove(m[0], m[1], m[2], m[3]);
        }
    }

    public void randomise() { 
    	randomise(new Random()); 
    	}
    //valid moves
    public List<int[]> getAllValidMoves() {
        List<int[]> moves = new ArrayList<>();
        int[][] dirs = {{-2,0},{2,0},{0,-2},{0,2}};
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                if (grid[r][c] == PEG)
                    for (int[] d : dirs)
                        if (isValidMove(r, c, r+d[0], c+d[1]))
                            moves.add(new int[]{r, c, r+d[0], c+d[1]});
        return moves;
    }

    public boolean isGameOver() { 
    	return getAllValidMoves().isEmpty(); 
    	}

    private boolean inBounds(int r, int c) { 
    	return r >= 0 && r < size && c >= 0 && c < size; 
    	}

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++)
                switch (grid[r][c]) {
                    case PEG:   sb.append(" O"); break;
                    case EMPTY: sb.append(" ."); break;
                    default:    sb.append("  "); break;
                }
            sb.append("\n");
        }
        return sb.toString();
    }
}
