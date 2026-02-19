package model.mines;

// Subclass of Board. Represents a small board with the worst odds

public class BasicBoard extends Board {
    private static final int basicBoardRows = 5;
    private static final int basicBoardCols = 5;
    private static final int basicBombPercentage = 10;
    private static final int basicBestPercentage = 15;
    private static final int basicMidPercentage = 16;
    private static final String boardquality = "basic";

    // sets the boards qualities
    public Board setBoardDetails() {
        this.rows = basicBoardRows;
        this.cols = basicBoardCols;
        this.bombPercentage = basicBombPercentage;
        this.bestPercentage = basicBestPercentage;
        this.midPercentage = basicMidPercentage;
        this.quality = boardquality;
        return this;
    }
}