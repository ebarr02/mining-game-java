package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.mines.*;
import model.mines.IntermediateBoard;

import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {
    Board testBasicBoard;
    Board testIntermediateBoard;
    Board testAdvancedBoard;

    @BeforeEach
    public void runbefore() {
        testBasicBoard = new BasicBoard();
        testIntermediateBoard = new IntermediateBoard();
        testAdvancedBoard = new AdvancedBoard();
    }

    @Test
    public void testConstructor() {
        assertEquals(5, testBasicBoard.getCols());
        assertEquals(5, testBasicBoard.getRows());
        assertEquals(0, testBasicBoard.getCurrentItem());
        assertEquals(10, testBasicBoard.getBombPercentage());
        assertEquals(15, testBasicBoard.getBestPercentage());
        assertEquals(16, testBasicBoard.getMidPercentage());
        assertArrayEquals(new int[5][5], testBasicBoard.getVisible());
        assertTrue(testBasicBoard.getQuality().equals("basic"));

        assertEquals(7, testIntermediateBoard.getCols());
        assertEquals(7, testIntermediateBoard.getRows());
        assertEquals(0, testIntermediateBoard.getCurrentItem());
        assertEquals(15, testIntermediateBoard.getBombPercentage());
        assertEquals(19, testIntermediateBoard.getBestPercentage());
        assertEquals(21, testIntermediateBoard.getMidPercentage());
        assertArrayEquals(new int[7][7], testIntermediateBoard.getVisible());
        assertTrue(testIntermediateBoard.getQuality().equals("intermedidate"));

        assertEquals(10, testAdvancedBoard.getCols());
        assertEquals(10, testAdvancedBoard.getRows());
        assertEquals(0, testAdvancedBoard.getCurrentItem());
        assertEquals(19, testAdvancedBoard.getBombPercentage());
        assertEquals(32, testAdvancedBoard.getBestPercentage());
        assertEquals(23, testAdvancedBoard.getMidPercentage());
        assertArrayEquals(new int[10][10], testAdvancedBoard.getVisible());
        assertTrue(testAdvancedBoard.getQuality().equals("advanced"));

    }

    @Test
    public void testFillEmptyBoard() {
        testBasicBoard.fillEmptyBoard();
        testAdvancedBoard.fillEmptyBoard();
        testAdvancedBoard.fillEmptyBoard();
        int[][] basicBoardTest = {
                { 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0 },
        };
        int[][] IntermediateBoardTest = {
                { 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0 },
        };
        int[][] AdvancedBoardTest = {
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
        };

        assertArrayEquals(basicBoardTest, testBasicBoard.getVisible());
        assertArrayEquals(IntermediateBoardTest, testIntermediateBoard.getVisible());
        assertArrayEquals(AdvancedBoardTest, testAdvancedBoard.getVisible());
    }

    @Test
    public void testGenerageItem() {
        int item;
        int numBomb = 0;
        int numTier1 = 0;
        int numTier2 = 0;
        int numTier3 = 0;

        for (int r = 0; r < 321; r++) {
            item = testBasicBoard.generateItem();
            if (item == -1) {
                numBomb++;
            } else if (item == 9) {
                numTier3++;
            } else if (item == 3) {
                numTier2++;
            } else if (item == 1) {
                numTier1++;
            }
        }
        assertTrue(numBomb > 0);
        assertTrue(numTier1 > 0);
        assertTrue(numTier2 > 0);
        assertTrue(numTier3 > 0);
        assertEquals(321, numBomb + numTier1 + numTier2 + numTier3);
    }

    @Test
    public void testAddItem() {
        testBasicBoard.addItem(3, 4);
        assertFalse(testBasicBoard.emptyTile(3, 4));
        assertTrue(testBasicBoard.emptyTile(4, 3));
        assertTrue(testBasicBoard.emptyTile(2, 2));

        testAdvancedBoard.addItem(5, 6);
        assertFalse(testAdvancedBoard.emptyTile(5, 6));
        assertTrue(testAdvancedBoard.emptyTile(1, 4));
        assertTrue(testAdvancedBoard.emptyTile(2, 5));

        testIntermediateBoard.addItem(3, 1);
        assertFalse(testIntermediateBoard.emptyTile(3, 1));
        assertTrue(testIntermediateBoard.emptyTile(1, 3));
        assertTrue(testIntermediateBoard.emptyTile(5, 2));

    }
}
