package ui.cui;

import java.util.Scanner;

import model.mines.*;
import model.gameinfo.*;

// Clas represnts the main menu while a player is out of the mine
public class MainMenu {

    private TrackedGame trackedGame;
    private Scanner scanner;
    private User player;

    // REQUIRES: non-null leaderboard
    // CONSTRUCTOR; creates a game with a a new user;
    public MainMenu(TrackedGame trackedGame) {
        this.trackedGame = trackedGame;
        getLastPlayer();
    }

    // EFFECTS: If there was no recent player/previous save, creates a new user with
    // a new currentBoard.
    // If there was a last player, then it directs the player to where they left off
    // (menu or in mines)
    public void getLastPlayer() {
        if (trackedGame.getCurrentUser() == null) {
            player = new User(introduction());
            this.trackedGame.setCurrentUser(player);
            player.setCurrentBoard(new BasicBoard());
            handleMainMenu(mainMenu());
        } else {
            player = this.trackedGame.getCurrentUser();
            if (this.trackedGame.getCurrentUser().getInGame()) {
                startGame();
            } else {
                handleMainMenu(mainMenu());
            }
        }
    }

    // EFFECTS: Returns the users inputted name and ouputs some initial narration
    public String introduction() {
        printIntroductionDiaglouge1();
        scanner = new Scanner(System.in);
        String name = scanner.nextLine();
        return name;
    }

    // EFFECTS: Retruns the user inputted option for main menu as a string
    public String mainMenu() {
        String menuSelect;
        do {
            printMainMenu();
            scanner = new Scanner(System.in);
            menuSelect = scanner.nextLine();
        } while (!menuSelect.equals("A") && !menuSelect.equals("B")
                && !menuSelect.equals("S"));
        return menuSelect;
    }

    // REQUIRES: A valid input from mainMenu (made robust!)
    // EFFECTS: Directs terminal leaderboard or a game, depending on user input
    public void handleMainMenu(String menuInput) {
        if (menuInput.equals("A")) {
            printLeaderBoard();
        } else if (menuInput.equals("B")) {
            startGame();
        } else {
            try {
                this.trackedGame.userSideSaveGame(HandleFiles.JSON_STORE);
            } catch (Exception e) {
                System.err.println("Error in file save");
            }
        }
    }

    // EFFECTS: displays leaderboard in terminal and calls menu;
    public void printLeaderBoard() {
        this.trackedGame.sortLeaderBoard();
        System.out.println("");
        System.out.println("    SURVIVORS");
        System.out.println("==================");
        if (trackedGame.getLeaderboard().size() == 0) {
            System.out.println("No one has escaped...");
            System.out.println("Will you be the first?");
            System.out.println("");
        } else {
            for (int i = 0; i < trackedGame.getLeaderboard().size(); i++) {
                User useri = trackedGame.getLeaderboard().get(i);
                String useriName = useri.getName();
                String useriGems = Integer.toString(useri.getGems());
                System.out.println(useriGems + " Gems     " + useriName);
                System.out.println("");
            }
        }
        handleMainMenu(mainMenu());
    }

    public void startGame() {
        if (!player.getInGame()) {
            goodLuck(trackedGame.getCurrentUser().getName());
        }
        new GameState(player, this.trackedGame);
    }

    // EFFECTS: Print the stated dialouge
    public void printIntroductionDiaglouge1() {
        System.out.println("");
        System.out.println("Before we get started I will need to know who you are...");
        System.out.println("");
        System.out.println("Please enter name:");
        System.out.println("");
        System.out.println("You know these mines... they are... UNUSUAL...");
        System.out.println("");
        System.out.println("Not very many make it out alive");
        System.out.println("");
    }

    public void printMainMenu() {
        System.out.println("    MAIN MENU");
        System.out.println("==================");
        System.out.println("'A'   SEE PAST MINERS");
        System.out.println("'B'   DESCEND MINE");
        System.out.println("'S'   SAVE GAME");
    }

    public void goodLuck(String name) {
        System.out.println("Well, it was nice knowing you " + name + "... This is likely the last time we'll speak.");
        System.out.println("\033[3m You descend down the mine...\033[0m");
    }
}
