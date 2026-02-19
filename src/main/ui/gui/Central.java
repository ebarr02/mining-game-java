package ui.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;

import model.mines.*;
import model.gameinfo.*;
import model.logging.EventLog;
import ui.cui.HandleFiles;

// Class represents the main frame and state of the application within the GUI section
public class Central {

    private Font cormorantBold;
    private Font cormorantRegular;

    private JFrame frame;
    private JPanel panel;
    private TrackedGame trackedGame;

    public Central() {
        loadCustomFonts();
        this.trackedGame = new TrackedGame();
        this.panel = loadGamePanel();
        this.frame = createFrame();
    }

    // REQUIRES: Font files at specified paths must exist.
    // MODIFIES: this
    // EFFECTS: Loads custom fonts from specified file paths.
    private void loadCustomFonts() {
        try {
            this.cormorantBold = loadFont("data/resources/fonts/Cormorant/static/Cormorant-Bold.ttf", 72f);
            this.cormorantRegular = loadFont("data/resources/fonts/Cormorant/static/Cormorant-Medium.ttf", 36f);
        } catch (IOException | FontFormatException e) {
            handleFontLoadingError(e);
        }
    }

    // REQUIRES: panel is initialized.
    // EFFECTS: Creates and returns the main application JFrame with configured
    // settings.
    private JFrame createFrame() {
        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1366, 768);
        frame.setResizable(false);
        frame.setLayout(new BorderLayout());
        frame.add(createTitlePanel(), BorderLayout.NORTH);
        frame.add(panel, BorderLayout.CENTER);
        frame.getContentPane().setBackground(new Color(59, 33, 15));
        frame.setVisible(true);
        frame = overideQuit(frame);
        return frame;
    }

    //

    // EFFECTS: Adds a custom WindowListener to handle quitting and returns the
    // modified frame.
    private JFrame overideQuit(JFrame frame) {
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quitAction();
            }
        });
        return frame; // Return the frame with the listener attached
    }

    // REQUIRES: cormorantBold font is loaded.
    // EFFECTS: Creates and returns a JPanel containing the application's title.
    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(59, 33, 15));
        JLabel titleLabel = createLabel("Mined Out", cormorantBold, 72, Color.WHITE);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        return titlePanel;
    }

    // EFFECTS: Creates and returns the initial game panel with options to load
    // game, start new game, or quit.
    private JPanel loadGamePanel() {
        JPanel panel = createPanel(new GridLayout(3, 1, 50, 50));
        addButton(panel, "LOAD GAME", e -> loadGameAction());
        addButton(panel, "NEW BEGINNINGS", e -> replacePanel(makeUserPanel()));
        addButton(panel, "TURN BACK", e -> quitAction());
        return panel;
    }

    // EFFECTS: Creates and returns the main menu panel with options
    // to view leaderboard, enter mine, save game, or quit.
    private JPanel mainMenuPanel() {
        JPanel panel = createPanel(new GridLayout(4, 1, 50, 50));
        addButton(panel, "SEE SURVIVORS", e -> replacePanel(chooseLeaderboardPanel()));
        addButton(panel, "DESCEND MINE", e -> replacePanel(inMinePanel()));
        addButton(panel, "SAVE GAME", e -> saveGameAction());
        addButton(panel, "GIVE UP", e -> quitAction());
        return panel;
    }

    // EFFECTS: Creates and returns the leaderboard (of all users) panel displaying
    // survivors and
    // options to return or quit.
    private JPanel leaderboardPanel(String condition) {
        JPanel panel = createPanel(new BorderLayout(50, 50));
        int fontSize = trackedGame.getLeaderboard().isEmpty() ? 40 : 25;

        panel.add(createLabel("SURVIVORS", cormorantBold, fontSize, Color.WHITE), BorderLayout.NORTH);

        JPanel entriesPanel = createLeaderboardEntries(fontSize, condition);
        JScrollPane scrollPane = createScrollPane(entriesPanel);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = createPanel(new GridLayout(1, 2, 50, 50));
        addButton(buttonPanel, "BACK TO MAIN MENU", e -> replacePanel(mainMenuPanel()));
        addButton(buttonPanel, "Quit", e -> quitAction());
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // EFFECTS: Creates and returns a panel prompting the user to choose some subset
    // of the leaderboard
    // or the entire learberboard
    private JPanel chooseLeaderboardPanel() {
        JPanel panel = createPanel(new BorderLayout(50, 50));

        JPanel buttonPanel = createPanel(new GridLayout(2, 2, 50, 50));
        addButton(buttonPanel, "SEE ALL SURVIVORS", e -> replacePanel(leaderboardPanel("none")));
        addButton(buttonPanel, "SEE TOP 5", e -> replacePanel(leaderboardPanel("top5")));
        addButton(buttonPanel, "SEE BOTTOM 5", e -> replacePanel(leaderboardPanel("bot5")));
        addButton(buttonPanel, "BACK TO MAIN MENU", e -> replacePanel(mainMenuPanel()));
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // EFFECTS: Creates and returns the in-mine panel with options for game actions.
    public JPanel inMinePanel() {
        JPanel panel = createPanel(new GridLayout(3, 2, 50, 50));
        addButton(panel, "Enter Current Mine", e -> enterCurrentMineAction());
        addButton(panel, "Enter Shop", e -> replacePanel(shopPanel()));
        addButton(panel, "See All Mines", e -> replacePanel(seeMinesPanel()));
        addButton(panel, "Escape the Mine", e -> escapeMineAction());
        addButton(panel, "Save Game", e -> saveGameAction());
        addButton(panel, "Quit", e -> quitAction());
        return panel;
    }

    // REQUIRES: Image file at specified path must exist.
    // EFFECTS: Creates and returns the death panel displayed when the player dies.
    public JPanel deathPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon icon = new ImageIcon("data/resources/images/deathScreen.png");
                Image image = icon.getImage();
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        };
        panel.setLayout(new BorderLayout());
        JPanel buttonPanel = createPanel(new GridLayout(1, 2, 50, 50));
        addButton(buttonPanel, "REBIRTH", e -> replacePanel(makeUserPanel()));
        addButton(buttonPanel, "GIVE UP", e -> quitAction());
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    // REQUIRES: cormorantRegular font is loaded.
    // EFFECTS: Creates and returns the user creation panel.
    private JPanel makeUserPanel() {
        JPanel panel = createPanel(new BorderLayout(50, 50));
        JTextArea dialogueText = createDialogueText(
                "Well... Before we get started I will need to know who you are...\n\n"
                        + "You know these mines... they are... UNUSUAL...\n\n"
                        + "Not very many make it out alive\n\n");
        Font updatedFont = cormorantRegular.deriveFont(30);
        dialogueText.setFont(updatedFont);
        JScrollPane scrollPane = createScrollPane(dialogueText);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = createPanel(new GridLayout(1, 2, 50, 50));
        addButton(buttonPanel, "Create User", e -> setUpNewRun());
        addButton(buttonPanel, "Quit", e -> quitAction());
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // REQUIRES: fontSize > 0, condition is "none", "top5", or "bot5".
    // EFFECTS: Creates and returns a JPanel containing the leaderboard entries.
    private JPanel createLeaderboardEntries(int fontSize, String condition) {
        JPanel panel = createPanel(BoxLayout.Y_AXIS);
        if (trackedGame.getLeaderboard().isEmpty()) {
            panel.add(
                    createLabel("No one has escaped... Will you be the first?",
                            cormorantBold, fontSize, Color.WHITE));
        } else {
            int startIndex = setLeaderboardStartIndex(condition);
            int endIndex = setLeaderboardEndIndex(condition);
            trackedGame.sortLeaderBoard();
            for (int i = startIndex; i < endIndex; i++) {
                User user = trackedGame.getLeaderboard().get(i);
                panel.add(createLabel((i + 1) + "    " + user.getGems() + " Gems - " + user.getName(),
                        cormorantBold, fontSize, Color.WHITE));
            }
        }
        return panel;
    }

    // EFFECTS: given a condition, returns a starting index for the leaderboard
    // EFFECTS: given a condition, returns a starting index for the leaderboard
    private int setLeaderboardStartIndex(String condition) {
        int startIndex = 0;
        if (condition.equals("bot5")) {
            startIndex = Math.max(0, trackedGame.getLeaderboard().size() - 5);
        }
        return startIndex;
    }

    // EFFECTS: given a condition, returns an ending index for the leaderboard
    private int setLeaderboardEndIndex(String condition) {
        int endIndex = trackedGame.getLeaderboard().size();
        if (condition.equals("top5")) {
            endIndex = Math.min(5, trackedGame.getLeaderboard().size());
        }
        return endIndex;
    }

    // EFFECTS: Creates and returns the panel displaying available mines.
    private JPanel seeMinesPanel() {
        JPanel panel = createPanel(new BorderLayout(20, 20));
        panel.add(createMinesTitlePanel(), BorderLayout.NORTH);
        panel.add(createMinesButtonGrid(), BorderLayout.CENTER);
        return panel;
    }

    // REQUIRES: cormorantBold font is loaded.
    // EFFECTS: Creates and returns the title panel for the shop screen.
    private JPanel createShopTitlePanel() {
        JPanel titlePanel = createPanel(BoxLayout.Y_AXIS);

        JLabel titleLabel = createLabel("DUSTER'S SHOP", cormorantBold, 48, Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(titleLabel);

        JLabel gemCountLabel = createLabel("Gem Count: " + trackedGame.getCurrentUser().getGems(),
                cormorantRegular, 24, Color.WHITE);
        gemCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(gemCountLabel);

        titlePanel.add(Box.createVerticalStrut(20));

        JTextArea dialogueText = createDialogueText(
                "The creaky wooden door opens just enough for you to enter.\n\n"
                        + "... ARR, YOU'RE STILL ALIVE...?\n\n"
                        + "I CAN CHANGE THAT FOR YOU\n\n");
        dialogueText.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(dialogueText);

        return titlePanel;
    }

    // REQUIRES: cormorantBold font is loaded.
    // EFFECTS: Creates and returns the title panel for the mines selection screen.
    private JPanel createMinesTitlePanel() {
        JPanel titlePanel = createPanel(BoxLayout.Y_AXIS);
        JLabel titleLabel = createLabel("Available Mines", cormorantBold, 48, Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(titleLabel);
        return titlePanel;
    }

    // EFFECTS: Creates and returns the shop panel where the user can purchase
    // items.
    private JPanel shopPanel() {
        JPanel panel = createPanel(new BorderLayout(20, 20));
        panel.add(createShopTitlePanel(), BorderLayout.NORTH);
        panel.add(createShopButtonPanel(), BorderLayout.CENTER);

        return panel;
    }

    // EFFECTS: Creates and returns the button panel for the shop screen.
    private JPanel createShopButtonPanel() {
        JPanel buttonPanel = createPanel(new GridLayout(2, 2, 20, 20));

        addButton(buttonPanel, Board.basicBoardPrice + " Gems - Purchase Basic Mine",
                e -> purchaseBoard("B"));
        addButton(buttonPanel, Board.intermediateBoardPrice + " Gems - Purchase Intermediate Mine",
                e -> purchaseBoard("I"));
        addButton(buttonPanel, Board.advancedBoardPrice + " Gems - Purchase Advanced Mine",
                e -> purchaseBoard("A"));
        addButton(buttonPanel, "Return to tunnels", e -> replacePanel(inMinePanel()));

        return buttonPanel;
    }

    // REQUIRES: layout is not null.
    // EFFECTS: Creates and returns a JPanel with the specified layout and default
    // settings.
    private JPanel createPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(new Color(59, 33, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 30, 50));
        return panel;
    }

    // REQUIRES: axis is a valid BoxLayout axis.
    // EFFECTS: Creates and returns a JPanel with BoxLayout on the specified axis.
    private JPanel createPanel(int axis) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, axis));
        panel.setBackground(new Color(59, 33, 15));
        return panel;
    }

    // REQUIRES: component is not null.
    // EFFECTS: Wraps the component in a JScrollPane and returns it.
    private JScrollPane createScrollPane(Component component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(8);
        return scrollPane;
    }

    // REQUIRES: text is not null.
    // EFFECTS: Creates and returns a JTextArea with specified text and default
    // styling.
    private JTextArea createDialogueText(String text) {
        JTextArea textArea = new JTextArea();
        textArea.setText(text);
        textArea.setEditable(false);
        textArea.setBackground(new Color(59, 33, 15));
        textArea.setForeground(Color.WHITE);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        return textArea;
    }

    // REQUIRES: text, font, color are not null; fontSize > 0.
    // EFFECTS: Creates and returns a JLabel with specified text, font, size, and
    // color.
    private JLabel createLabel(String text, Font font, int fontSize, Color color) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(font.deriveFont((float) fontSize));
        label.setForeground(color);
        return label;
    }

    // REQUIRES: panel and text are not null; action is a valid ActionListener.
    // MODIFIES: this
    // EFFECTS: Creates a styled JButton, adds the action listener, and adds it to
    // the panel.
    private void addButton(JPanel panel, String text, ActionListener action) {
        JButton button = createStyledButton(text);
        button.addActionListener(action);
        panel.add(button);
    }

    // REQUIRES: text is not null.
    // EFFECTS: Creates and returns a JButton with custom styling and hover effects.
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.BLACK);
        button.setBackground(new Color(210, 180, 140));
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(200, 200));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(240, 200, 160));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(210, 180, 140));
            }
        });
        return button;
    }

    // MODIFIES: this, tracked game
    // EFFECTS: Attempts to load a saved game; updates the trackedGame and replaces
    // the panel.
    // If Shows an error option Pane if loading fails.
    private void loadGameAction() {
        try {
            HandleFilesGUI handleFilesGUI = new HandleFilesGUI();
            trackedGame = handleFilesGUI.loadGame();
            replacePanel(mainMenuPanel());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Unable to load game.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // EFFECTS: Attempts to save the current game state.
    private void saveGameAction() {
        try {
            this.trackedGame.userSideSaveGame(HandleFiles.JSON_STORE);
            JOptionPane.showMessageDialog(frame, "Game saved successfully!", "Save Game",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Error saving game. Please try again.", "Save Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // EFFECTS: prints the log and exits the application.
    private void quitAction() {
        printLog();
        System.exit(0);
    }

    // EFFECTS: prints out the eventlog in the terminal
    private void printLog() {
        EventLog eventLog = EventLog.getInstance();
        System.out.println("Game Log:");
        for (model.logging.Event event : eventLog) { 
            System.out.println(event);
        }
    }

    // MODIFIES: this
    // EFFECTS: Checks if a user is selected; if so, opens the current mine;
    // otherwise, shows an error dialog.
    private void enterCurrentMineAction() {
        if (trackedGame.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(frame, "No user selected", "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            BoardGUI boardGUI = new BoardGUI(this);
            replacePanel(boardGUI.getBoardPanel());
        }
    }

    // REQUIRES: trackedGame and currentUser are not null.
    // MODIFIES: this, trackedGame
    // EFFECTS: Adds the current user to the leaderboard and replaces the panel with
    // the user creation panel.
    private void escapeMineAction() {
        trackedGame.addToLeaderBoard(trackedGame.getCurrentUser());
        replacePanel(makeUserPanel());
    }

    // MODIFIES: trackedGame, this
    // EFFECTS: Sets up a new game run by creating a new user and replacing the
    // panel with the main menu.
    private void setUpNewRun() {
        String name = getName();
        if (name != null) {
            User user = new User(name);
            user.setCurrentBoard(new BasicBoard());
            trackedGame.setCurrentUser(user);
            replacePanel(mainMenuPanel());
        }
    }

    // EFFECTS: Prompts the user to enter a username; if canceled, offers to quit
    // the application.
    // Returns the entered username.
    private String getName() {
        String name = null;

        while (name == null) {
            name = JOptionPane.showInputDialog(frame, "Please enter a username for the run!",
                    "Name Entry", JOptionPane.PLAIN_MESSAGE);

            if (name == null) {
                int choice = JOptionPane.showConfirmDialog(frame, "Do you want to quit?",
                        "Exit Confirmation", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    quitAction();
                }
            }
        }

        return name;
    }

    // REQUIRES: boardQuality is "B", "I", or "A"
    // MODIFIES: trackedGame, this
    // EFFECTS: Attempts to purchase a board of specified quality; updates user's
    // boards and gems accordingly.
    // Shows Option Pane messages.
    private void purchaseBoard(String boardQuality) {
        if (trackedGame.getCurrentUser().canPay(boardQuality)) {
            addCurrentBoardToBoards();
            trackedGame.getCurrentUser()
                    .setCurrentBoard(trackedGame.getCurrentUser().handleTransaction(boardQuality));
            addCurrentBoardToBoards();
            JOptionPane.showMessageDialog(frame,
                    "The mine can be accessed just down the tunnel to your left. Good luck, You'll be needing it",
                    "Purchase Complete", JOptionPane.INFORMATION_MESSAGE);
            replacePanel(inMinePanel());
        } else {
            JOptionPane.showMessageDialog(frame,
                    "... Does that look like enough to you? Do you want me to kick you out of my store?",
                    "Insufficient Funds", JOptionPane.ERROR_MESSAGE);
            replacePanel(shopPanel());
        }
    }

    // REQUIRES: trackedGame.currentUser is not null.
    // MODIFIES: trackedGame
    // EFFECTS: Adds the current board to the user's list of boards if not already
    // present.
    private void addCurrentBoardToBoards() {
        User currentUser = trackedGame.getCurrentUser();
        if (!currentUser.getBoards().contains(currentUser.getCurrentBoard())) {
            currentUser.getBoards().add(currentUser.getCurrentBoard());
        }
    }

    // EFFECTS: Creates and returns a grid of buttons representing available mines.
    private JPanel createMinesButtonGrid() {
        JPanel buttonGrid = createPanel(new GridLayout(0, 3, 20, 20));
        addCurrentBoardToBoards();

        for (int i = 0; i < trackedGame.getCurrentUser().getBoards().size(); i++) {
            int index = i;
            String boardQuality = trackedGame.getCurrentUser().getBoards().get(i).getQuality();
            JButton button = availableMinesButton(i, 300, 100, boardQuality);
            button.addActionListener(e -> selectBoard(index));
            buttonGrid.add(button);
        }
        return buttonGrid;
    }

    // REQUIRES: i >= 0, width > 0, height > 0, boardQuality is not null.
    // EFFECTS: Creates and returns a JButton representing an available mine.
    private JButton availableMinesButton(int i, int width, int height, String boardQuality) {
        JButton button = new JButton("Mine " + (i + 1) + " - " + boardQuality);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.BLACK);
        button.setBackground(new Color(210, 180, 140));
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(width, height));
        return button;
    }

    // REQUIRES: index >= 0 and less than the size of user's boards.
    // MODIFIES: trackedGame, this
    // EFFECTS: Sets the current board to the selected board and updates the panel.
    private void selectBoard(int index) {
        User currentUser = trackedGame.getCurrentUser();
        currentUser.setCurrentBoard(currentUser.getBoards().get(index));
        JOptionPane.showMessageDialog(frame, "Mine Selected!", "Success", JOptionPane.INFORMATION_MESSAGE);
        replacePanel(inMinePanel());
    }

    // REQUIRES: newPanel is not null.
    // MODIFIES: this
    // EFFECTS: Replaces the current panel with the new panel in the frame.
    void replacePanel(JPanel newPanel) {
        frame.remove(panel);
        panel = newPanel;
        frame.add(panel, BorderLayout.CENTER);
        frame.revalidate();
        frame.repaint();
    }

    // REQUIRES: Font file at the specified path exists.
    // EFFECTS: Loads a font from the specified file path and returns it at the
    // specified size.
    // throws IOException if the file cannot be read.
    // throws FontFormatException if the font file is not in the expected format.
    private Font loadFont(String path, float size) throws IOException, FontFormatException {
        return Font.createFont(Font.TRUETYPE_FONT, new File(path)).deriveFont(size);
    }

    // REQUIRES: exception is not null.
    // EFFECTS: Prints the stack trace and an error message.
    private void handleFontLoadingError(Exception e) {
        e.printStackTrace();
        System.out.println("Error loading custom fonts");
    }

    // REQUIRES: trackedGame.currentUser and current board are not null.
    // MODIFIES: trackedGame
    // EFFECTS: Updates the user's gems based on the current item; if item is -1,
    // calls killPlayer().
    public void updateBoard() {
        int newItem = trackedGame.getCurrentUser().getCurrentBoard().getCurrentItem();
        if (newItem != -1) {
            trackedGame.getCurrentUser().addGems(newItem);
        } else {
            killPlayer();
        }
    }

    // MODIFIES: this
    // EFFECTS: Replaces the current panel with the death panel.
    public void killPlayer() {
        replacePanel(deathPanel());
    }

    public TrackedGame getTrackedGame() {
        return this.trackedGame;
    }
}
