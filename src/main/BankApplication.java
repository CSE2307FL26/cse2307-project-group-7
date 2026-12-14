
package main;

import java.io.IOException;
import java.util.Scanner;

public class BankApplication {

    private static final String DATA_FILE = "bank-data.ser";

    public static void run() {
        try (Scanner keyboardInput = new Scanner(System.in)) {
            CustomerDirectory directory = loadDirectory();
            runLoginLoop(directory, keyboardInput);
            saveDirectory(directory);
        }
    }

    private static CustomerDirectory loadDirectory() {
        try {
            return DataStorage.load(DATA_FILE);
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Unable to load bank data.", e);
        }
    }

    private static void runLoginLoop(
            CustomerDirectory directory, Scanner keyboardInput) {

        LoginMenu loginMenu = new LoginMenu(directory, keyboardInput);
        boolean running = true;

        while (running) {
            Customer customer = loginMenu.run();

            if (customer == null) {
                break;
            }

            MainMenu bankApp = new MainMenu(customer, keyboardInput, directory);
            running = bankApp.run();

            saveDirectory(directory);
        }
    }

    private static void saveDirectory(CustomerDirectory directory) {
        try {
            DataStorage.save(directory, DATA_FILE);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save bank data.", e);
        }
    }
}
