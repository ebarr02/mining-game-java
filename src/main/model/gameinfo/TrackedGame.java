package model.gameinfo;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import org.json.JSONObject;

import model.logging.Event;
import model.logging.EventLog;
import persistence.JsonWriter;
import persistence.Writable;

import org.json.JSONArray;

// Referenced from the JsonSerialization Demo
// https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo
// Reference used for data persistnce methods.

// Class represnts a leaderboard (a list of users). Also saves the current user.
public class TrackedGame implements Writable {

    private ArrayList<User> users;
    private User currentUser;

    // Creates a leaderboard with an empty list of users.
    public TrackedGame() {
        this.users = new ArrayList<>();
        this.currentUser = null;
    }

    public ArrayList<User> getLeaderboard() {
        return this.users;
    }

    public User getCurrentUser() {
        return this.currentUser;
    }

    // MODIFIES: adds a given user to users.
    public void addToLeaderBoard(User u) {
        this.users.add(u);
        EventLog.getInstance()
                .logEvent(new Event(u.getName() + " Was added to the leaderboard with " + u.getGems() + " Gems"));
    }

    // MODIFIES: sets the given user to be the current user;
    public void setCurrentUser(User u) {
        this.currentUser = u;
        EventLog.getInstance().logEvent(new Event("Created new user: " + u.getName()));
    }

    // MODIFIES: sorts the list of users based on gem count (descending)
    // EFFECTS: sorts the leaderboard
    public void sortLeaderBoard() {
        Collections.sort(users, (u1, u2) -> compare(u1, u2));
    }

    // EFFECTS: Comparator method; given 2 users returns an interger to represent
    // what order should be.
    private int compare(User u1, User u2) {
        if (u1.getGems() > u2.getGems()) {
            return -1;
        } else if (u1.getGems() == u2.getGems()) {
            return 0;
        } else {
            return 1;
        }
    }

    // EFFECTS: Writes the game in the JSON
    public void userSideSaveGame(String destination) throws FileNotFoundException {
        EventLog.getInstance().logEvent(new Event("Game saved"));
        JsonWriter writer = new JsonWriter(destination);
        writer.open();
        writer.write(this);
        writer.close();
    }

    @Override
    // EFFECTS: converts the object to a JSONobject
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("leaderboard", leaderboardToJson());
        json.put("user", currentUser.toJson());
        return json;
    }

    private JSONArray leaderboardToJson() {
        JSONArray jsonArray = new JSONArray();
        for (User u : users) {
            jsonArray.put(u.toJson());
        }
        return jsonArray;
    }
}
