package persistenceTest;

import model.mines.*;
import model.gameinfo.TrackedGame;
import model.gameinfo.User;
import persistence.JsonReader;
import persistence.JsonWriter;
import ui.cui.HandleFiles;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

// Referenced from the JsonSerialization Demo
// https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo

class JsonWriterTest {

    @Test
    void testWriterInvalidFile() {
        try {
            JsonWriter writer = new JsonWriter("./data/my\0illegal:fileName.json");
            writer.open();
            fail("IOException was expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    void testWriterBasic() {
        try {
            TrackedGame tg = new TrackedGame();
            User user = new User("Evan");
            Board board = new BasicBoard();
            user.setCurrentBoard(board);
            tg.setCurrentUser(user);
            tg.userSideSaveGame(HandleFiles.JSON_STORE);
            JsonReader reader = new JsonReader("./data/JsonWriterEmptyTest.json");
            tg = reader.read();
            assertEquals(new ArrayList<User>(), tg.getLeaderboard());
            assertEquals("Evan", tg.getCurrentUser().getName());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    @Test
    void testWriter() {
        try {
            TrackedGame tg = new TrackedGame();
            User user = new User("Evan");
            Board board = new BasicBoard();
            Board board0 = new AdvancedBoard();
            Board board1 = new IntermediateBoard();
            Board boardforuser3 = new BasicBoard();
            board.addItem(0, 0);
            user.setGems(10);
            user.addBoard(board0);
            user.addBoard(board1);
            user.setCurrentBoard(board);
            tg.setCurrentUser(user);
            User user2 = new User("Mike");
            user2.setGems(20);
            user2.setCurrentBoard(boardforuser3);
            User user3 = new User("Jordy");
            user3.setGems(50);
            user3.setCurrentBoard(boardforuser3);
            tg.addToLeaderBoard(user2);
            tg.addToLeaderBoard(user3);
            JsonWriter writer = new JsonWriter("./data/JsonWriterTest.json");
            writer.open();
            writer.write(tg);
            writer.close();

            JsonReader reader = new JsonReader("./data/JsonWriterTest.json");
            ArrayList<User> lbShouldBe = new ArrayList<>();
            lbShouldBe.add(user2);
            lbShouldBe.add(user3);
            tg = reader.read();
            ArrayList<User> lbActual = tg.getLeaderboard();
            User userActual = tg.getCurrentUser();
            assertEquals(2, tg.getLeaderboard().size());
            assertEquals(10, tg.getCurrentUser().getGems());
            ArrayList<Board> boardsActual = userActual.getBoards();
            Board currentBoardActual = userActual.getCurrentBoard();
            assertFalse(currentBoardActual.emptyTile(0, 0));
            assertTrue(currentBoardActual.emptyTile(1, 0));
            assertEquals(2, boardsActual.size());
            assertEquals(50, lbActual.get(1).getGems());

        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }
    @Test
    public void tryCatchTest(){
        TrackedGame tg = new TrackedGame();
        User user = new User("Evan");
        Board board = new BasicBoard();
        Board board0 = new AdvancedBoard();
        Board board1 = new IntermediateBoard();
        Board boardforuser3 = new BasicBoard();
        board.addItem(0, 0);
        user.setGems(10);
        user.addBoard(board0);
        user.addBoard(board1);
        user.setCurrentBoard(board);
        tg.setCurrentUser(user);
        User user2 = new User("Mike");
        user2.setGems(20);
        user2.setCurrentBoard(boardforuser3);
        User user3 = new User("Jordy");
        user3.setGems(50);
        user3.setCurrentBoard(boardforuser3);
        tg.addToLeaderBoard(user2);
        tg.addToLeaderBoard(user3);
        try {
            tg.userSideSaveGame(HandleFiles.JSON_STORE);
           } catch (Exception e) {  
               System.err.println("Error in file save");
           }
}
}