package ui.gui;

import java.io.FileNotFoundException;
import java.io.IOException;
import model.gameinfo.*;
import persistence.JsonReader;
import persistence.JsonWriter;

//Class deals with loading and saving files.
// Referenced from the JsonSerialization Demo
// https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo
public class HandleFilesGUI {
    public static final String JSON_STORE = "./data/trackedgame.json";
    private TrackedGame trackedGame;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    // CONSTRUCTOR; sets the Json reader and writer
    public HandleFilesGUI() throws FileNotFoundException {
        this.jsonReader = new JsonReader(JSON_STORE);
        this.jsonWriter = new JsonWriter(JSON_STORE);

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
    public TrackedGame loadGame() {
        try {
            trackedGame = jsonReader.read();
            return trackedGame;
        } catch (IOException e) {
            return null;
        }
    }
}
