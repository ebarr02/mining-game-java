package ui;

import java.io.FileNotFoundException;
import java.util.Scanner;

import ui.cui.HandleFiles;
import ui.gui.Central;

// Class handles initial startup; allowing user to choose between CUI and GUI
public class DecideBetweenUserInterface {

    Scanner scanner;

    public DecideBetweenUserInterface() throws Exception {
        int choice = obtainUserInput();
        if (choice == 1) {
            try {
                new HandleFiles();
            } catch (FileNotFoundException e) {
                System.out.println("Unable to run application: file not found");
            }
        } else {
            new Central();
        }
    }

    private int obtainUserInput() {
        int input = 0;
        displayOptions();
        while (input != 1 && input != 2) {
            scanner = new Scanner(System.in);
            input = scanner.nextInt();
            if (input != 1 && input != 2) {
                displayOptions();
            }
        }
        return input;
    }

    private void displayOptions() {
        System.out.println("Would you like to play in CUI or GUI?");
        System.out.println("(1)     CUI");
        System.out.println("(2)     GUI");
    }
}
