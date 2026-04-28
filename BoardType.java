package solitaire;

//board layout
public enum BoardType {
    ENGLISH("English"),
    HEXAGON("Hexagon"),
    DIAMOND("Diamond");
    private final String displayName;
    
    BoardType(String displayName) { 
    	this.displayName = displayName; 
    	}

    public String getDisplayName() { 
    	return displayName; 
    	}

    public static BoardType fromDisplayName(String name) {
        for (BoardType t : values()) {
            if (t.displayName.equalsIgnoreCase(name)) return t;
        }
        return ENGLISH;
    }
}
