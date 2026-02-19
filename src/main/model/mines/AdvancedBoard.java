package model.mines;

// Subclass of Board. Represents a Large board with the best odds

public class AdvancedBoard extends Board {
    private static final int IntermediateBoardRows = 10;
    private static final int IntermediateBoardCols = 10;
    private static final int IntermediateBoardBombPercentage = 25;
    private static final int IntermediateBoardBestPercentage = 25;
    private static final int IntermediateBoardMidPercentage = 25;
    private static final String intermedidateboardquality = "advanced";

    // sets the boards qualities
    public Board setBoardDetails() {
        this.rows = IntermediateBoardRows;
        this.cols = IntermediateBoardCols;
        this.bombPercentage = IntermediateBoardBombPercentage;
        this.bestPercentage = IntermediateBoardBestPercentage;
        this.midPercentage = IntermediateBoardMidPercentage;
        this.quality = intermedidateboardquality;
        return this;
    }
}
