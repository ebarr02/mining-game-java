package model;

import model.mines.*;
import model.gameinfo.*;
import model.mines.IntermediateBoard;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

public class UserTest {
    User testUser1;
    User testUser2;
    User testUser3;

    @BeforeEach
    public void runbefore() {
        testUser1 = new User("Tester");
        testUser2 = new User("Partner");
        testUser3 = new User("Yodie");
    }

    @Test
    public void testConstructor() {
        assertEquals("Tester", testUser1.getName());
        assertEquals(0, testUser1.getGems());
        assertNull(testUser1.getCurrentBoard());
        assertEquals(new ArrayList<Board>(), testUser1.getBoards());
        assertEquals(testUser2.getName(), "Partner");
        assertEquals(testUser2.getGems(), 0);
    }

    @Test
    public void testaddGems() {
        testUser1.addGems(1);
        assertEquals(1, testUser1.getGems());
        testUser1.addGems(1);
        assertEquals(2, testUser1.getGems());
        testUser2.addGems(1);
        assertEquals(1, testUser2.getGems());
        testUser1.addGems(9);
        assertEquals(11, testUser1.getGems());
        testUser2.addGems(-1);
        assertEquals(0, testUser2.getGems());
    }

    @Test
    public void testAddBoard() {
        ArrayList<Board> boards = new ArrayList<>();
        Board boardSet = new BasicBoard();
        Board board0 = new AdvancedBoard();
        Board board1 = new BasicBoard();
        testUser1.setCurrentBoard(boardSet);
        assertEquals(boardSet, testUser1.getCurrentBoard());
        testUser1.addBoard(board0);
        boards.add(board0);
        assertEquals(boards, testUser1.getBoards());
        testUser1.addBoard(board0);
        assertEquals(boards, testUser1.getBoards());
        testUser1.addBoard(board1);
        boards.add(board1);
        assertEquals(boards, testUser1.getBoards());
    }

    @Test
    public void testCanPay() {
        testUser1.addGems(1);
        assertFalse(testUser1.canPay("I"));
        assertFalse(testUser1.canPay("A"));
        assertFalse(testUser1.canPay("B"));
        assertTrue(testUser1.canPay("E"));

        testUser1.addGems(8);
        assertFalse(testUser1.canPay("A"));
        assertFalse(testUser1.canPay("I"));
        assertFalse(testUser1.canPay("B"));
        assertTrue(testUser1.canPay("E"));

        testUser1.addGems(1);
        assertTrue(testUser1.canPay("B"));
        assertFalse(testUser1.canPay("A"));
        assertFalse(testUser1.canPay("I"));
        assertTrue(testUser1.canPay("E"));

        testUser1.addGems(9);
        assertFalse(testUser1.canPay("A"));
        assertTrue(testUser1.canPay("I"));
        assertTrue(testUser1.canPay("E"));
        assertTrue(testUser1.canPay("B"));
        testUser1.addGems(1);
        assertTrue(testUser1.canPay("A"));
    }

    @Test
    /// ONLY RUNS WHEN CAN PAY IS TRUE
    public void testHandleTransaction() {
        testUser1.addGems(200);
        assertTrue(testUser1.handleTransaction("B") instanceof BasicBoard);
        assertTrue(testUser1.handleTransaction("I") instanceof IntermediateBoard);
        assertTrue(testUser1.handleTransaction("A") instanceof AdvancedBoard);
        assertNull(testUser1.handleTransaction("E"));
    }
}