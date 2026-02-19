package model.gameinfo;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import model.logging.Event;
import model.logging.EventLog;
import model.mines.AdvancedBoard;
import model.mines.BasicBoard;
import model.mines.Board;
import model.mines.IntermediateBoard;
import persistence.Writable;

// Referenced from the JsonSerialization Demo
// https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo
// Reference used for data persistnce methods.
// Class represents a player for the game. Player object contains a name, keeps track of the players gems and 
// accounts for if the player has died. Also contains a list of the users boards.
public class User implements Writable {
    private String name;
    private int gems;
    private ArrayList<Board> boards;
    private Board currentBoard;
    private Boolean inGame;
    private boolean inMineMenu;

    // Constructor
    public User(String player) {
        this.name = player;
        this.gems = 30;
        this.boards = new ArrayList<Board>();
        this.currentBoard = null;
        this.inGame = false;
        this.inMineMenu = false;
    }

    // GETTERS
    public int getGems() {
        return this.gems;
    }

    public String getName() {
        return this.name;
    }

    public ArrayList<Board> getBoards() {
        return this.boards;
    }

    public Board getCurrentBoard() {
        if (this.currentBoard == null) {
            return null;
        } else {
            return this.currentBoard;
        }
    }

    public Boolean getInGame() {
        return this.inGame;
    }

    public Boolean getInMineMenu() {
        return this.inMineMenu;
    }

    // Requires: Integer
    // MODIFIES: This; specifically this.gems.
    // Effects: Adds given number of gems to users existing number of gems
    public void addGems(int gems) {
        this.gems = this.gems + gems;
        EventLog.getInstance().logEvent(new Event(this.getName() + " gem count increased by " + gems));
    }

    public void setGems(int g) {
        this.gems = g;
    }

    public void setCurrentBoard(Board board) {
        this.currentBoard = board;
    }

    // MODIFIES: THIS
    // EFFECTS: adds given board to list of boards, if board is not in list of
    // boards already.
    public void addBoard(Board board) {
        if (!this.boards.contains(board)) {
            this.boards.add(board);
        }
    }

    public void setInMineMenu(Boolean b) {
        this.inMineMenu = b;
    }

    // MODIFIES: This
    // EFFECTS; returns user with given inGame status
    public void setInGame(Boolean b) {
        this.inGame = b;
    }

    // REQUIRES: shop Option string = "E", "B", "I" or "A",
    // EFFECTS: returns true if the user has enough gems for given shopOption
    public Boolean canPay(String shopOption) {
        if (shopOption.equals("E")) {
            return true;
        } else if (shopOption.equals("B")) {
            return (this.gems >= Board.basicBoardPrice);
        } else if (shopOption.equals("I")) {
            return (this.gems >= Board.intermediateBoardPrice);
        } else {
            return (this.gems >= Board.advancedBoardPrice);
        }
    }

    // REQUIRES: CanPay to return true
    // MODIFIES: This;
    // EFFECTS: Subtracts price of purchase from user, returns a new board of the
    // indicated type.
    public Board handleTransaction(String shopOption) {
        if (shopOption.equals("B")) {
            this.gems = this.gems - Board.basicBoardPrice;
            EventLog.getInstance().logEvent(new Event(this.getName() + " bought a new Basic Mine"));
            return new BasicBoard();
        } else if (shopOption.equals("I")) {
            this.gems = this.gems - Board.intermediateBoardPrice;
            EventLog.getInstance().logEvent(new Event(this.getName() + " bought a new Intermediate Mine"));
            return new IntermediateBoard();
        } else if (shopOption.equals("A")) {
            this.gems = this.gems - Board.advancedBoardPrice;
            EventLog.getInstance().logEvent(new Event(this.getName() + " bought a new Advanced Mine"));
            return new AdvancedBoard();
        } else {
            return null;
        }
    }

    @Override
    //EFFECTS: converts the object to a JSONobject
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("name", this.name);
        json.put("gems", this.gems);
        json.put("inGame", this.inGame);
        json.put("inMineMenu", this.inMineMenu);
        json.put("boards", boardsToJson());
        json.put("currentBoard", this.currentBoard.toJson());
        return json;
    }

    // EFFECTS: Helper, converts a board to a JSON object
    private JSONArray boardsToJson() {
        JSONArray jsonArray = new JSONArray();
        for (Board board : boards) {
            jsonArray.put(board.toJson());
        }
        return jsonArray;
    }
    
    //EFFECTS: Returns a user from the JSON
    public static User fromJson(JSONObject jsonObject) {

        String name = jsonObject.getString("name");
        int gems = jsonObject.getInt("gems");
        Boolean inGame = jsonObject.getBoolean("inGame");
        Boolean inMineMenu = jsonObject.getBoolean("inMineMenu");

        User user = new User(name);
        user.setGems(gems);
        user.setInGame(inGame);
        user.setInMineMenu(inMineMenu);

        user.setCurrentBoard(Board.fromJson(jsonObject.getJSONObject("currentBoard")));

        JSONArray boardsArray = jsonObject.getJSONArray("boards");
        for (int i = 0; i < boardsArray.length(); i++) {
            Board board = Board.fromJson(boardsArray.getJSONObject(i));
            user.addBoard(board); // Ensure board is added to the list
        }

        return user;
    }
}