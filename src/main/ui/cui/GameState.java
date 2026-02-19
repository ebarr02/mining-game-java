package ui.cui;

import model.gameinfo.*;
import model.mines.Board;

import java.util.Scanner;

// Class represents the menu and interface the player interacts with while in the mine
public class GameState {
    private int currentRow;
    private int currentCol;
    private TrackedGame trackedGame;
    private boolean shopOpened;
    private Scanner scanner;

    // Constructor: Creates a new GameBoard with an empty of gameBoards, set current
    // board
    // sets user to give user, sets leaderboard to given leaderboard
    // sets the currentRow (denotes player selecter row) to 0 and currentCol to 0
    // sets Shop Opened to false
    // calls updateBoard()
    public GameState(User user, TrackedGame trackedGame) {
        this.trackedGame = trackedGame;
        this.trackedGame.setCurrentUser(user);
        this.trackedGame.getCurrentUser().setInGame(true);

        this.currentCol = 0;
        this.currentRow = 0;
        this.shopOpened = false;
        if (user.getInMineMenu()) {
            handleMenu();
        } else {
            updateBoard();
        }
    }

    // MODIFIES: THIS, BOARD, USER
    // EFFECTS: Prints the mining grid, asks user for input for tile, reveals the
    // entered tile, adds gem to player
    // Or kills player (starting a new user) if bomb is found.
    public void updateBoard() {
        displayMiningGridTitle();
        printBoard();
        getValidTile();
        this.trackedGame.getCurrentUser().getCurrentBoard().addItem(this.currentCol, this.currentRow);
        int newItem = this.trackedGame.getCurrentUser().getCurrentBoard().getCurrentItem();
        if (newItem != -1) {
            this.trackedGame.getCurrentUser().addGems(newItem);
            displayMiningGridTitle();
            printBoard();
            handleNextMove();
        } else {
            killPlayer();
        }
    }

    // MODIFIES: This
    // EFFECTS: determines if the user wants to leave the board to contiune mining
    public void handleNextMove() {
        String inputtedMove = determineNextMove();
        if (inputtedMove.equals("L")) {
            handleMenu();
        } else {
            updateBoard();
        }
    }

    // MODIFIES: This
    // EFFECTS: Prompts user to choose between mining on the current board, or going
    // to mine menu
    public String determineNextMove() {
        String input = "";
        displayInBoardMenu();
        while (!input.equals("L") && !input.equals("M")) {
            scanner = new Scanner(System.in);
            input = scanner.nextLine();
            if (!input.equals("L") && !input.equals("M")) {
                displayInvalidInput();
                displayInBoardMenu();
            }
        }
        return input;
    }

    // MODIFIES: This
    // EFFECTS: Changes the current row/col to user input. If user enters invalid
    // position, requires them
    // to keep entering until a valid position is entered
    public void getValidTile() {
        this.currentRow = getInputRow();
        this.currentCol = getInputCol();
        boolean validPos = this.trackedGame.getCurrentUser().getCurrentBoard().emptyTile(this.currentCol,
                this.currentRow);
        while (!validPos) {
            displayAlreadyMinedTile();
            printBoard();
            this.currentRow = getInputRow();
            this.currentCol = getInputCol();
            validPos = this.trackedGame.getCurrentUser().getCurrentBoard().emptyTile(this.currentCol, this.currentRow);
        }
    }

    // MODIFIES: This
    // EFFECTS: runs until user enters an integer in column bounds,
    // returns that integer.
    public int getInputCol() {
        int inputNumCol = -1;
        Scanner colNum;
        Boolean cond = true;
        while (cond) {
            System.out.println("");
            System.out.println("Please enter a row number between 1 and "
                    + this.trackedGame.getCurrentUser().getCurrentBoard().getCols());
            colNum = new Scanner(System.in);
            if (colNum.hasNextInt()) {
                inputNumCol = colNum.nextInt() - 1;
                if (inputNumCol < this.trackedGame.getCurrentUser().getCurrentBoard().getCols() && inputNumCol >= 0) {
                    cond = false;
                } else {
                    System.out.println("");
                    System.out.println("INPUT OUT OF BOUNDS");
                }
            } else {
                displayInvalidInput();
            }
        }
        return inputNumCol;
    }

    // MODIFIES: This
    // EFFECTS: runs until user enters an integer in Row bounds,
    // returns that integer.
    public int getInputRow() {
        int inputNumRow = -1;
        Scanner rowNum;
        Boolean cond = true;
        while (cond) {
            System.out.println("");
            System.out.println("Please enter a column number between 1 and "
                    + this.trackedGame.getCurrentUser().getCurrentBoard().getRows());
            rowNum = new Scanner(System.in);
            if (rowNum.hasNextInt()) {
                inputNumRow = rowNum.nextInt() - 1;
                if (inputNumRow < this.trackedGame.getCurrentUser().getCurrentBoard().getRows() && inputNumRow >= 0) {
                    cond = false;
                } else {
                    System.out.println("");
                    System.out.println("INPUT OUT OF BOUNDS");
                }
            } else {
                displayInvalidInput();
            }
        }
        return inputNumRow;
    }

    // MODIFIES: This, user
    // EFFECTS: Restarts game, not adding player to leaderboard. Sets player alive
    // status to false
    public void killPlayer() {
        printGameOver();
        this.trackedGame.getCurrentUser().setInGame(false);
        this.trackedGame.setCurrentUser(null);
        new MainMenu(trackedGame);
    }

    // REQUIRES inputMenu must return an "E", "S", "B", or "R"
    // MODIFIES: GameState
    // EFFECTS: Handles the menu inputs, allowing player to leave the mine with the
    // gems collects,
    // Access shop, See all purchases mines, or return to the selected mine
    public void handleMenu() {
        this.trackedGame.getCurrentUser().setInMineMenu(true);
        String storeInput = inputMenu();
        if (storeInput.equals("E")) {
            this.trackedGame.getCurrentUser().setInGame(false);
            addUserToLeaderboard();
            displayUserLeft();
            trackedGame.setCurrentUser(null);
            new MainMenu(trackedGame);

        } else if (storeInput.equals("S")) {
            handleShop();
        } else if (storeInput.equals("R")) {
            updateBoard();
        } else if (storeInput.equals("B")) {
            handleBoards();
        } else {
            try {
                this.trackedGame.userSideSaveGame(HandleFiles.JSON_STORE);
            } catch (Exception e) {
                System.err.println("Error in file save");
            }
        }
    }

    // EFFECTS this, leaderboard;
    // EFFECTS: adds user to leaderboard
    public void addUserToLeaderboard() {
        trackedGame.addToLeaderBoard(trackedGame.getCurrentUser());
    }

    // REQUIRES: boards to contain at lease one board
    // MODIFIES: This (currentBoard)
    // EFFECTS: re-selects the currentBoard from the players list of owned boards
    public void handleBoards() {
        addCurrentBoardtoBoards();
        printVisibleCurrentBoards();
        int selectedIndex = userSelectBoardIndex();
        trackedGame.getCurrentUser().setCurrentBoard(this.trackedGame.getCurrentUser().getBoards().get(selectedIndex));
        this.trackedGame.getCurrentUser().getBoards().remove(selectedIndex);
        System.out.println("Mine Selected!");
        handleMenu();
    }

    // MODIFIES: this
    // EFFECTS: Returns the index number of the board the player wants to select
    public int userSelectBoardIndex() {
        int tempBoardSelect = -1;
        boolean cond = true;
        while (cond) {
            System.out.println("");
            System.out.println("Enter the mine number you would like to access");
            scanner = new Scanner(System.in);
            if (!scanner.hasNextInt()) {
                System.out.println("ENTER A VALID NUMBER");
            } else {
                tempBoardSelect = scanner.nextInt();
                if (tempBoardSelect < 1 || tempBoardSelect > this.trackedGame.getCurrentUser().getBoards().size()) {
                    System.out.println("ENTER A NUMBER IN RANGE");
                } else {
                    cond = false;
                }
            }
        }
        return tempBoardSelect - 1;
    }

    // MODIFIES: this
    // EFFECTS: Displays the shop menu and returns user input for purchase (or exit)
    public String inputShop() {
        String input = "";
        while (!input.equals("B") && !input.equals("I")
                &&
                !input.equals("A") && !input.equals("E")) {
            if (!shopOpened) {
                shopDiagloue();
            }
            printShopMenu();
            this.shopOpened = true;
            scanner = new Scanner(System.in);
            input = scanner.nextLine();
        }
        return input;
    }

    // MODIFIES: this
    // EFFECTS: Deals with the input from inputShop. Allows user to purchase 3
    // differnt types of mines or exit
    public void handleShop() {
        String inputString = inputShop();
        if (this.trackedGame.getCurrentUser().canPay(inputString) && !inputString.equals("E")) {
            addCurrentBoardtoBoards();
            this.trackedGame.getCurrentUser()
                    .setCurrentBoard(this.trackedGame.getCurrentUser().handleTransaction(inputString));
            addCurrentBoardtoBoards();
            handleMenu();
        } else if (!inputString.equals("E")) {
            System.out.println("=================================");
            System.out.println("... Does that look like enough to you?");
            System.out.println("");
            handleShop();
        } else {
            handleMenu();
        }
    }

    // MODIFIES: this
    // EFFECTS: Adds current board to boards only if its not already on the list.
    public void addCurrentBoardtoBoards() {
        this.trackedGame.getCurrentUser().addBoard(this.trackedGame.getCurrentUser().getCurrentBoard());
    }

    // Modifies: this (shopOpened)
    // EFFECTS: Runs until user inputs a valid menu option "E", "S", "B", "R".
    // Returns this input
    public String inputMenu() {
        String input = "";
        this.shopOpened = false;
        while (!input.equals("E") && !input.equals("S")
                && !input.equals("B") && !input.equals("R")
                && !input.equals("X")) {
            displayMenu();
            scanner = new Scanner(System.in);
            input = scanner.nextLine();
            if (!input.equals("E") && !input.equals("S")
                    && !input.equals("B") && !input.equals("R")
                    && !input.equals("X")) {
                displayInvalidInput();
                ;
            }
        }
        return input;
    }

    // MODIFIES: Prints the end screen when the player died
    public void printGameOver() {
        System.out.println("");
        System.out.println("*** **** ***");
        System.out.println("*** BOOOM ***");
        System.out.println("*** *** ****");
        System.out.println("");
        System.out.println("\033[3m     GAME OVER   \033[0m");
        System.out.println("");
        System.out.println("==============================");
        System.out.println("NEW GAME STARTING");
    }

    // EFFECTS: displays main menu
    public void displayMenu() {
        System.out.println("");
        System.out.println("MINE TUNNELS");
        System.out.println("------------");
        System.out.println("'E' to Exit the mine");
        System.out.println("'S' to enter shop");
        System.out.println("'B' to see owned mines");
        System.out.println("'R' to return to current mines");
        System.out.println("'X' to save game");
    }

    // EFFECTS: Error message for invalid input
    public void displayInvalidInput() {
        System.out.println("");
        System.out.println("PLEASE ENTER A VALID INPUT");
        System.out.println("");
    }

    // EFFECTS: Prints the title for the mining grid
    public void displayMiningGridTitle() {
        System.out.println("");
        System.out.println("MINING GRID");
        System.out.println("-----------");
        System.out.println(
                trackedGame.getCurrentUser().getName() + " Has " + trackedGame.getCurrentUser().getGems() + " Gems");
        System.out.println("-----------");
    }

    // EFFECTS: dispalys the menu to ask player if they want to contiune mining
    public void displayInBoardMenu() {
        System.out.println("");
        System.out.println("Feeling Lucky?");
        System.out.println("===============");
        System.out.println("'L' to leave this mine");
        System.out.println("'M' to contiune mining");
    }

    // EFFECTS: prints that the player has already mined that tile
    public void displayAlreadyMinedTile() {
        System.out.println("");
        System.out.println("==============================");
        System.out.println("You Already Mined This Tile!!");
        System.out.println("Please choose a valid tile...");
        System.out.println("==============================");
        System.out.println(
                trackedGame.getCurrentUser().getName() + " Has " + trackedGame.getCurrentUser().getGems() + " Gems");
        System.out.println("");
    }

    // EFFECTS: prints the shop diaglouge
    public void shopDiagloue() {
        System.out.println("");
        System.out.println("======================================");
        System.out.println("\033[3m The creeky wooden door opens just enough for you to enter\033[0m");
        System.out.println("");
        System.out.println("... ARR, YOU'RE STILL ALIVE...?");
        System.out.println("");
        System.out.println("I CAN CHANGE THAT FOR YOU");
        System.out.println("");
    }

    // EFFECTS: prints the shop menu:
    public void printShopMenu() {
        System.out.println("DUSTER'S SHOP");
        System.out.println("==============");
        System.out.println("GEM COUNT   " + trackedGame.getCurrentUser().getGems());
        System.out.println("-------");
        System.out.println(Board.basicBoardPrice + " GEMS     'B' to purchase a Basic Mine");
        System.out.println(Board.intermediateBoardPrice + " GEMS     'I' to purchase a Intermediate Mine");
        System.out.println(Board.advancedBoardPrice + " GEMS     'A' to purchase a Advanced Mine");
        System.out.println("            'E' to Exit the shop");
    }

    // EFFECTS: Prints the list of owned boards
    public void printVisibleCurrentBoards() {
        System.out.println("");
        System.out.println("Owned Mines");
        System.out.println("----------------------------");
        int size = trackedGame.getCurrentUser().getBoards().size();
        for (int i = 1; i <= size; i++) {
            System.out.println("Mine " + Integer.toString(i) + "        "
                    + trackedGame.getCurrentUser().getBoards().get(i - 1).getQuality());
        }
        System.out.println("----------------------------");
    }

    // EFFECTS: Prints the Board into the terminal
    // EFFECTS: Prints the Board into the terminal
    public void printBoard() {
        for (int r = 0; r < this.trackedGame.getCurrentUser().getCurrentBoard().getRows(); r++) {
            for (int c = 0; c < this.trackedGame.getCurrentUser().getCurrentBoard().getCols(); c++) {
                System.out.print(this.trackedGame.getCurrentUser().getCurrentBoard().getVisible()[r][c] + " ");
            }
            System.out.println();
        }
    }

    //Displays Info For user leaving the mine
    public void displayUserLeft() {
        System.out.println("");
        System.out.println("==============================");
        System.out.println(trackedGame.getCurrentUser().getName() + " ESCAPED WITH "
                + trackedGame.getCurrentUser().getGems() + " GEMS");
        System.out.println("NEW GAME STARTING");
    }
}