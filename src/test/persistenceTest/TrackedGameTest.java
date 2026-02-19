package persistenceTest;

import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import model.gameinfo.*;

import static org.junit.jupiter.api.Assertions.*;

public class TrackedGameTest {
    TrackedGame trackedGame;
    User u1;
    User u2;
    User u3;
    User u4;
    User u5;
    User u6;
    ArrayList<User> sorted;

    @BeforeEach
    public void runbefore() {
        trackedGame = new TrackedGame();
        User u1 = new User("1");
        User u2 = new User("2");
        User u3 = new User("3");
        User u4 = new User("4");
        User u5 = new User("5");
        User u6 = new User("6");
        u1.addGems(1);
        u2.addGems(1);
        u3.addGems(9);
        u4.addGems(3);
        u5.addGems(7);
        u6.addGems(0);
        trackedGame.addToLeaderBoard(u1);
        trackedGame.addToLeaderBoard(u2);
        trackedGame.addToLeaderBoard(u3);
        trackedGame.addToLeaderBoard(u4);
        trackedGame.addToLeaderBoard(u5);
        trackedGame.addToLeaderBoard(u6);
        sorted = new ArrayList<>();
        sorted.add(u3);
        sorted.add(u5);
        sorted.add(u4);
        sorted.add(u1);
        sorted.add(u2);
        sorted.add(u6);
    }

    @Test
    public void testLeaderboardSort() {
        trackedGame.sortLeaderBoard();
        assertEquals(sorted, trackedGame.getLeaderboard());
    }

    @Test
    public void testGetCurrentUser() {
        trackedGame.setCurrentUser(u1);
        assertEquals(u1, trackedGame.getCurrentUser());
    }
}
