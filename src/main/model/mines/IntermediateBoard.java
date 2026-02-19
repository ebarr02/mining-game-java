package model.mines;

// Subclass of Board. Represents a medium board with the medium-tier odds

public class IntermediateBoard extends Board {
    private static final int IntermediateBoardRows = 7;
    private static final int IntermediateBoardCols = 7;
    private static final int IntermediateBoardBombPercentage = 15;
    private static final int IntermediateBoardBestPercentage = 19;
    private static final int IntermediateBoardMidPercentage = 21;
    private static final String intermedidateboardquality = "intermedidate";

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
