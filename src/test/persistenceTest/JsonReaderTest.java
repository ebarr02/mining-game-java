package persistenceTest;

import model.mines.*;
import model.gameinfo.*;
import persistence.JsonReader;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

// Referenced from the JsonSerialization Demo
// https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo
class JsonReaderTest {
    @Test
    void testReaderNonExistentFile() {
        JsonReader reader = new JsonReader("./data/fortnite.json");
        try {
        reader.read();
            fail("IOException expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    void testReaderEmptyTrackedGame() {
        JsonReader reader = new JsonReader("./data/ReaderEmptyTest.json");
        try {
            TrackedGame tg = reader.read();
            assertEquals(new ArrayList<User>(), tg.getLeaderboard());
            assertTrue(tg.getCurrentUser() instanceof User);
            User user = tg.getCurrentUser();
            assertEquals(new ArrayList<Board>(), user.getBoards());
            assertTrue(user.getName().equals(""));
            assertFalse(user.getInGame());
            assertFalse(user.getInMineMenu());
            assertEquals(0, user.getGems());
            assertTrue(user.getCurrentBoard() instanceof BasicBoard);
            Board board = user.getCurrentBoard();
            assertEquals(5, board.getCols());
            assertEquals(5, board.getRows());
            assertEquals(0, board.getCurrentItem());
            assertEquals(10, board.getBombPercentage());
            assertEquals(15, board.getBestPercentage());
            assertEquals(16, board.getMidPercentage());
            assertArrayEquals(new int[5][5], board.getVisible());
            assertTrue(board.getQuality().equals("basic"));

        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

    @Test
    void testReaderGeneralWorkRoom() {
        JsonReader reader = new JsonReader("./data/JsonReaderTest.json");
        try {
            TrackedGame tg = reader.read();
            ArrayList<User> lb = tg.getLeaderboard();
            User us = tg.getCurrentUser();
            Board storedBoard = us.getBoards().get(0);
            User firstUser = lb.get(0);
            User secondUser = lb.get(1);
            assertEquals(2, lb.size());
            assertTrue(us instanceof User);
            assertEquals(1, us.getBoards().size());
            assertTrue(us.getCurrentBoard() instanceof AdvancedBoard);
            assertFalse(us.getCurrentBoard().emptyTile(0, 0));
            assertTrue(us.getCurrentBoard().emptyTile(1, 0));
            assertFalse(storedBoard.emptyTile(4, 4));
            assertTrue(storedBoard.emptyTile(0, 0));
            assertEquals(14, firstUser.getGems());
            assertTrue(firstUser.getName().equals("Evan"));
            assertEquals(5, secondUser.getGems());
            assertTrue(secondUser.getName().equals("Jordy"));

        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }
}