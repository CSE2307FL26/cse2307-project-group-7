package main;

import java.util.Scanner;

public class MainMenu extends Menu {

    private static final int EXIT_SELECTION = 5;
    private static final int LOGOUT_SELECTION = 0;
    private static final int MAX_SELECTION = 5;

    private final AccountManagementMenu accountMenu;
    private final TransactionMenu transactionMenu;
    private final ClientMenu clientMenu;
    private final AdminMenu adminMenu;

    public MainMenu(Customer customer, Scanner keyboardInput, CustomerDirectory directory) {
        super(keyboardInput, directory);

        this.accountMenu = new AccountManagementMenu(
            customer, keyboardInput, directory
        );
        this.transactionMenu = new TransactionMenu(customer, accountMenu);
        this.clientMenu = new ClientMenu(customer, accountMenu);
        this.adminMenu = new AdminMenu(accountMenu);
    }

    public void displayOptions() {
        System.out.println("""
            Welcome to the 237 Bank App!

            0. Log out
            1. Transactions
            2. Account Management
            3. Account & Profile Settings
            4. Admin Operations
            5. Exit the app
            """);
    }

    public void processInput(int selection) {
        switch (selection) {
            case LOGOUT_SELECTION ->
                System.out.println("Successfully logged out.");
            case 1 -> transactionMenu.run();
            case 2 -> accountMenu.run();
            case 3 -> clientMenu.run();
            case 4 -> adminMenu.run();
            case EXIT_SELECTION -> { }
            default -> System.out.println("Invalid selection.");
        }
    }

    public BankAccount selectAccount() {
        return accountMenu.selectAccount();
    }

    public void performViewAllAccounts() {
        accountMenu.performViewAllAccounts();
    }

    public boolean run() {
        int selection = -1;

        while (selection != EXIT_SELECTION &&
               selection != LOGOUT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
        }

        return selection == LOGOUT_SELECTION;
    }

    public static void main(String[] args) {
        BankApplication.run();
    }
}
