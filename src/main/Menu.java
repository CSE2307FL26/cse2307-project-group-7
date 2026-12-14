
package main;

import java.util.Scanner;

public abstract class Menu {

    protected final Scanner keyboardInput;
    protected final CustomerDirectory directory;

    public Menu(Scanner keyboardInput, CustomerDirectory directory) {
        this.keyboardInput = keyboardInput;
        this.directory = directory;
    }

    protected int getUserSelection(int max) {
        int selection = -1;

        while (selection < 0 || selection > max) {
            System.out.print("Please make a selection: ");
            selection = keyboardInput.nextInt();
        }

        return selection;
    }
}
