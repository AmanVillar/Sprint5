package solitaire;

//game modes
public enum gameMode {
    MANUAL("Manual"),
    AUTOPLAY("Autoplay");

    private final String displayName;

    gameMode(String displayName) { 
    	this.displayName = displayName; 
    	}

    public String getDisplayName() { 
    	return displayName; 
    	}
    
}
