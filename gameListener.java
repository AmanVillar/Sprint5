package solitaire;

public interface gameListener {
    void onBoardChanged();
    //game ends no valid moves left
    void onGameOver(int pegsLeft);
    //when player makes a invalid move
    void onInvalidMove();
    
    default void onAutoplayStep() {
    	
    }
    
    default void onReplayStep(int current, int total) {
    	
    }
}
