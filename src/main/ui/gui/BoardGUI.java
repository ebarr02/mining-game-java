package ui.gui;

import javax.swing.*;

import model.mines.Board;

import java.awt.*;

// GUI for representing the board
public class BoardGUI {

    private JPanel boardPanel;
    private JPanel gridPanel;
    private JButton[][] buttons;
    private int lastRevealedValue;
    private JLabel gemCountLabel;
    private Central central;

    public BoardGUI(Central central) {
        this.central = central;
        this.lastRevealedValue = 0;
        initializePanels();
        createGemCountLabel();
        initializeBoard();
        createBackButton();
    }

    // REQUIRES: trackedGame is non-null and has a current board
    // MODIFIES: this
    // EFFECTS: Initialzies the entire board (all labels and buttons)
    private void initializePanels() {
        boardPanel = new JPanel(new BorderLayout());
        gridPanel = new JPanel(new GridLayout(
                central.getTrackedGame().getCurrentUser().getCurrentBoard().getRows(),
                central.getTrackedGame().getCurrentUser().getCurrentBoard().getCols()));
        buttons = new JButton[central.getTrackedGame().getCurrentUser().getCurrentBoard().getRows()][
            central.getTrackedGame().getCurrentUser().getCurrentBoard().getCols()];
    }

    // REQUIRES: boardPanel to be valid JPanel
    // MODIFIES: this
    // EFFECTS: Creates updatable gem-count label at the top of the screen
    private void createGemCountLabel() {
        gemCountLabel = new JLabel("Gems: " + getCurrentGems(), SwingConstants.CENTER);
        gemCountLabel.setForeground(Color.BLACK);
        gemCountLabel.setBackground(new Color(210, 180, 140));
        gemCountLabel.setOpaque(true);
        boardPanel.add(gemCountLabel, BorderLayout.NORTH);
    }

    // REQUIRES: boardPanel to be valid JPanel
    // MODIFIES: this
    // EFFECTS: initializes the back button (styles and adds action)
    private void createBackButton() {
        JButton backButton = new JButton("Back To Tunnels");
        styleBackButton(backButton);
        backButton.addActionListener(e -> central.replacePanel(central.inMinePanel()));
        JPanel buttonPanel = createButtonPanel(backButton);
        boardPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    // REQUIRES: valid backButton
    // MODIFIES; given backButton
    // EFFECTS: styles the backbutton
    private void styleBackButton(JButton backButton) {
        backButton.setPreferredSize(new Dimension(250, 50));
        backButton.setForeground(Color.BLACK);
        backButton.setFocusPainted(false);
    }

    // REQUIRES: given backButton to be valid back button
    // EFFECTS: initializes the panel to contain the buttons
    private JPanel createButtonPanel(JButton backButton) {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.add(backButton);
        return buttonPanel;
    }

   // REQUIRES: getCurrentBoard() to return a valud board
   // MODIFIES: This
   // EFFECTS: Goes through cells of mining grid
   //           and initizlizes each cell based on cell value
    private void initializeBoard() {
        Board currentBoard = getCurrentBoard();
        for (int row = 0; row < currentBoard.getRows(); row++) {
            for (int col = 0; col < currentBoard.getCols(); col++) {
                initializeCell(currentBoard, row, col);
            }
        }
        boardPanel.add(gridPanel, BorderLayout.CENTER);
    }

    // REQUIRES: board to be initalized, and row, col and valid tiles
    // MODIFIES: this
    // EFFECTS: initialzes the individual cells
    //          if tile was already revealed, displays that value (no button)
    //          otherwise, creates a button
    private void initializeCell(Board currentBoard, int row, int col) {
        int cellValue = currentBoard.getVisible()[row][col];
        if (cellValue == 0) {
            createButtonForCell(row, col);
        } else {
            createLabelForCell(cellValue);
        }
    }

    // MODIFIES: this
    // EFFECTS: Creates the buttons for the cells of the mining grid
    private void createButtonForCell(int row, int col) {
        JButton button = new JButton();
        buttons[row][col] = styleButton(button);
        button.addActionListener(e -> handleButtonClick(row, col));
        gridPanel.add(button);
    }

    // EFFECTS: creates a grey button not in focus
    private JButton styleButton(JButton button) {
        button.setBackground(Color.LIGHT_GRAY);
        button.setFocusable(false);
        return button;
    }

    // MODIFIES: this
    // EFFECTS: adds given value as the label for revealed tile.
    private void createLabelForCell(int cellValue) {
        JLabel label = new JLabel(String.valueOf(cellValue), SwingConstants.CENTER);
        label.setForeground(Color.BLACK); 
        gridPanel.add(label); 
    }

    // MODIFIES; this
    // EFFECTS: updates the board with the the updated tile and gem count
    //          when a tile is clicked
    private void handleButtonClick(int row, int col) {
        Board currentBoard = getCurrentBoard();
        processCellClick(row, col, currentBoard);
        updateButtonAfterClick(row, col);
        updateGems();
    }
    
    // MODIFIES: this;
    // EFFECTS: allows user to click on an empty tile. If the item is a bomb, kills the player
    private void processCellClick(int row, int col, Board currentBoard) {
        if (currentBoard.emptyTile(row, col)) {
            currentBoard.addItem(row, col);
        }
        lastRevealedValue = currentBoard.getVisible()[row][col];
        if (lastRevealedValue == -1) {
            handlePlayerDeath();
        }
    }

    // MODIFIES: this
    // EFFECTS: reveals the number beneath the clicked tile
    private void updateButtonAfterClick(int row, int col) {
        JButton button = buttons[row][col];
        button.setEnabled(false);
        button.setText(String.valueOf(lastRevealedValue));
        button.setForeground(Color.BLACK);
        button.setBackground(Color.WHITE);
    }

    // MODIFIES: tracked game
    // EFFECTS: updates the gem count (on screen, an in tracked game)
    public void updateGems() {
        int newItem = getCurrentBoard().getCurrentItem();
        if (newItem != -1) {
            central.getTrackedGame().getCurrentUser().addGems(newItem);
        }
        gemCountLabel.setText("Gems: " + getCurrentGems());
    }

    private void handlePlayerDeath() {
        central.killPlayer();
    }

    private Board getCurrentBoard() {
        return central.getTrackedGame().getCurrentUser().getCurrentBoard();
    }

    private int getCurrentGems() {
        return central.getTrackedGame().getCurrentUser().getGems();
    }

    public JPanel getBoardPanel() {
        return boardPanel;
    }

    public int getLastRevealedValue() {
        return lastRevealedValue;
    }
}