package ui.cui;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;
import model.gameinfo.*;
import persistence.JsonReader;
import persistence.JsonWriter;

//Class deals with loading and saving files.
// Referenced from the JsonSerialization Demo
// https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo
public class HandleFiles {
    public static final String JSON_STORE = "./data/trackedgame.json";
    private Scanner scanner;
    private TrackedGame trackedGame;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    // CONSTRUCTOR
    public HandleFiles() throws FileNotFoundException {
        this.jsonReader = new JsonReader(JSON_STORE);
        this.jsonWriter = new JsonWriter(JSON_STORE);
        handleUserInput(obtainUserInput());

    }

    // EFFECTS: DEALS WITH SAVING THE GAME
    public void saveGame() {
        try {
            jsonWriter.open();
            jsonWriter.write(trackedGame);
            jsonWriter.close();
            System.out.println("Saved to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            System.out.println("Unable to write to file: " + JSON_STORE);
        }
    }

    // EFFECTS: DEALS WITH LOADING THE GAME
    public void loadGame() {
        try {
            trackedGame = jsonReader.read();
            System.out.println("Loaded from " + JSON_STORE);
        } catch (IOException e) {
            System.out.println("Unable to read from file: " + JSON_STORE);
        }
    }

    // MODIFIES: this.
    // EFFECTS: HANDLES USER INPUT FOR CHOOSING TO START A NEW GAME
    private void handleUserInput(String imp) {
        if (imp.equals("A")) {
            trackedGame = new TrackedGame();
        } else {
            loadGame();
        }
        beginGame();
    }

    // EFFECTS: STARTS THE GAME WITH THE 'trackedGame' provided via class
    private void beginGame() {
        new MainMenu(trackedGame);
    }

    // EFFECTS: Obtains a user input for choosing to load a file or start a new
    // game.
    private String obtainUserInput() {
        String input = "";
        displayLoadOptions();
        while (!input.equals("A") && !input.equals("B")) {
            scanner = new Scanner(System.in);
            input = scanner.nextLine();
            if (!input.equals("A") && !input.equals("B")) {
                displayLoadOptions();
            }
        }
        return input;
    }

    // EFFECTS: prints the menu for choosing to start a game
    private void displayLoadOptions() {
        System.out.println("Would you like to load last game");
        System.out.println(" 'A'       No");
        System.out.println(" 'B'       yes");
    }
}