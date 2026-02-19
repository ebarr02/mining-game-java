package model.mines;

import java.util.Random;
import persistence.Writable;

import org.json.JSONArray;
import org.json.JSONObject;

import model.logging.Event;
import model.logging.EventLog;

// Referenced from the JsonSerialization Demo
// https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo
// Reference used for data persistnce methods.

// Class represents a Mining board; a 2D array with a random selection of bombs and gems.
public abstract class Board implements Writable {

    public static final int basicBoardPrice = 10;
    public static final int intermediateBoardPrice = 15;
    public static final int advancedBoardPrice = 20;

    protected int rows;
    protected int cols;
    protected int bombPercentage;
    protected int bestPercentage;
    protected int midPercentage;
    protected String quality;

    protected int[][] visible;
    protected int currentItem;

    // Constructor, creates an empty board and sets up default values
    public Board() {
        this.setBoardDetails();
        this.visible = new int[rows][cols];
        this.currentItem = 0;
        fillEmptyBoard();
    }

    // Abstract method that subclasses will use to set board-specific details
    public abstract Board setBoardDetails();

    // Getters
    public int[][] getVisible() {
        return this.visible;
    }

    public int getRows() {
        return this.rows;
    }

    public int getCols() {
        return this.cols;
    }

    public int getCurrentItem() {
        return this.currentItem;
    }

    public int getBombPercentage() {
        return this.bombPercentage;
    }

    public int getBestPercentage() {
        return this.bestPercentage;
    }

    public int getMidPercentage() {
        return this.midPercentage;
    }

    public String getQuality() {
        return this.quality;
    }

    // EFFECTS: Generates a random item (bomb or any tiered gem) based on the
    // board's item probabilities
    public int generateItem() {
        Random randomNum = new Random();
        int number = randomNum.nextInt(100) + 1;
        if (number <= this.bombPercentage) {
            return -1;
        } else if (number <= this.bestPercentage + this.bombPercentage) {
            return 9;
        } else if (number <= this.bestPercentage + this.bombPercentage + this.midPercentage) {
            return 3;
        } else {
            return 1;
        }
    }

    // MODIFIES: This
    // EFFECTS: Fills the entire board with 0 (empty tiles)
    public void fillEmptyBoard() {
        for (int r = 0; r < this.rows; r++) {
            for (int c = 0; c < this.cols; c++) {
                this.visible[r][c] = 0;
            }
        }
    }

    // REQUIRES: Valid row and col
    // MODIFIES: This
    // EFFECTS: Adds a random item to the board at the specified row and column,
    // returns updated board
    public Board addItem(int row, int col) {
        currentItem = this.generateItem();
        this.visible[row][col] = currentItem;
        if (currentItem != -1) {
            EventLog.getInstance().logEvent(new Event(currentItem + " Gems were found on in " + getQuality()
                    + " Mine at position (" + row + "," + col + ")"));
        } else {
            EventLog.getInstance()
                    .logEvent(new Event("Miner blew up while mining at position (" + row + "," + col + ")"));
        }
        return this;
    }

    // REQUIRES: Valid row and col (both integers in bounds)
    // EFFECTS: Returns true if the tile has not been unveiled (i.e., is empty)
    public boolean emptyTile(int row, int col) {
        return (this.visible[row][col] == 0);
    }

    // EFFECTS: Converts the board to a JSON object representation
    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("quality", quality);
        json.put("rows", rows);
        json.put("cols", cols);
        json.put("bombPercentage", bombPercentage);
        json.put("bestPercentage", bestPercentage);
        json.put("midPercentage", midPercentage);
        JSONArray visibleArray = new JSONArray();
        for (int r = 0; r < rows; r++) {
            JSONArray rowArray = new JSONArray();
            for (int c = 0; c < cols; c++) {
                rowArray.put(visible[r][c]);
            }
            visibleArray.put(rowArray);
        }
        json.put("visible", visibleArray);

        return json;
    }

    // EFFECTS: returns a board from the JSON
    public static Board fromJson(JSONObject json) {
        Board tempBoard;
        String quality = json.getString("quality");

        if (quality.equals("basic")) {
            tempBoard = new BasicBoard();
        } else if (quality.equals("intermedidate")) {
            tempBoard = new IntermediateBoard();
        } else {
            tempBoard = new AdvancedBoard();
        }
        JSONArray visibleArray = json.getJSONArray("visible");
        for (int r = 0; r < tempBoard.rows; r++) {
            JSONArray rowArray = visibleArray.getJSONArray(r);
            for (int c = 0; c < tempBoard.cols; c++) {
                tempBoard.visible[r][c] = rowArray.getInt(c);
            }
        }
        return tempBoard;
    }
}