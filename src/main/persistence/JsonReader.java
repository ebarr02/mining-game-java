package persistence;

import model.gameinfo.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;
import org.json.JSONArray;
import org.json.JSONObject;

// Referenced from the JsonSerialization Demo
// https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo
// Represents a reader that reads TrackedGame from JSON data stored in a file
public class JsonReader {
    private String source;

    // EFFECTS: constructs a reader to read from the source file
    public JsonReader(String source) {
        this.source = source;
    }

    // EFFECTS: reads TrackedGame from file and returns it;
    // throws IOException if an error occurs reading data from file
    public TrackedGame read() throws IOException {
        String jsonData = readFile(source);
        JSONObject jsonObject = new JSONObject(jsonData);
        return parseTrackedGame(jsonObject);
    }

    // EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(contentBuilder::append);
        }
        return contentBuilder.toString();
    }

    // EFFECTS: parses TrackedGame from JSON object and returns it
    private TrackedGame parseTrackedGame(JSONObject jsonObject) {
        TrackedGame trackedGame = new TrackedGame();
        addLeaderBoard(trackedGame, jsonObject);
        addCurrentUser(trackedGame, jsonObject.getJSONObject("user"));
        return trackedGame;
    }

    // MODIFIES: trackedGame
    // EFFECTS: parses leaderboard from JSON object and adds it to TrackedGame
    private void addLeaderBoard(TrackedGame trackedGame, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("leaderboard");
        for (Object json : jsonArray) {
            JSONObject nextUser = (JSONObject) json;
            addUserToLeaderboard(trackedGame, nextUser);
        }
    }

    // MODIFIES: trackedGame
    // EFFECTS: parses a user from JSON object and adds it to the leaderboard
    private void addUserToLeaderboard(TrackedGame trackedGame, JSONObject jsonObject) {
        User leaderboardUser = User.fromJson(jsonObject);
        trackedGame.addToLeaderBoard(leaderboardUser);
    }

    // MODIFIES: trackedGame
    // EFFECTS: parses the current user from JSON object and sets it in TrackedGame
    private void addCurrentUser(TrackedGame trackedGame, JSONObject jsonObject) {
        User user = User.fromJson(jsonObject);
        trackedGame.setCurrentUser(user);
    }
}