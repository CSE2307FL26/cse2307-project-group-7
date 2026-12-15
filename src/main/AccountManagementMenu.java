
package main;

import java.util.ArrayList;
import java.util.Scanner;

public class AccountManagementMenu extends Menu {

    private final Customer currentCustomer;

    public AccountManagementMenu(Customer customer, Scanner input,
                                 CustomerDirectory directory) {
        super(input, directory);
        this.currentCustomer = customer;
    }

    public void performCreateAccount() {
        BankAccount account = new BankAccount();
        currentCustomer.addAccount(account);
        System.out.println("Account created successfully!");
        System.out.println("Account ID: " + account.getAccountID());
    }

    public void performCloseAccount() {
        ArrayList<BankAccount> accounts = currentCustomer.listAccounts();

        if (accounts.isEmpty()) {
            System.out.println("No accounts available to close.");
            return;
        }

        BankAccount account = selectAccount();
        if (account == null) {
            return;
        }

        int index = accounts.indexOf(account);
        String message = currentCustomer.removeAccount(index)
                ? "Account closed" : "Unable to close account.";
        System.out.println(message);
    }

    public void performViewAllAccounts() {
        ArrayList<BankAccount> accounts = currentCustomer.listAccounts();

        if (accounts.isEmpty()) {
            System.out.println("No accounts available.");
            return;
        }

        displayAccounts(accounts);
    }

    public BankAccount selectAccount() {
        ArrayList<BankAccount> accounts = currentCustomer.listAccounts();

        if (accounts.isEmpty()) {
            System.out.println("No accounts available.");
            return null;
        }

        displayAccounts(accounts);
        return findAccountById(accounts, promptForAccountId());
    }

    public void performRenameAccount() {
        BankAccount account = selectAccount();
        if (account == null) {
            return;
        }

        keyboardInput.nextLine();
        System.out.print("Enter a nickname: ");

        try {
            account.setNickname(keyboardInput.nextLine());
            System.out.println("Account renamed to " + account.getNickname() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performMergeAccounts() {
        if (currentCustomer.listAccounts().size() < 2) {
            System.out.println("You need at least two accounts to merge.");
            return;
        }

        BankAccount source = selectMergeAccount("source");
        if (source == null) {
            return;
        }

        BankAccount destination = selectMergeAccount("destination");
        if (destination == null) {
            return;
        }

        executeAccountMerge(source, destination);
    }

    private void displayAccounts(ArrayList<BankAccount> accounts) {
        System.out.println("Your accounts:");

        for (BankAccount account : accounts) {
            String nickname = account.getNickname();
            String suffix = nickname.isEmpty() ? "" : " | " + nickname;

            System.out.println(
                "Account ID: " + account.getAccountID()
                + suffix
                + " | Balance: $" + account.getBalance()
            );
        }
    }

    private int promptForAccountId() {
        System.out.print("Enter your account ID: ");
        return keyboardInput.nextInt();
    }

    private BankAccount findAccountById(
            ArrayList<BankAccount> accounts, int accountId) {

        for (BankAccount account : accounts) {
            if (account.getAccountID() == accountId) {
                return account;
            }
        }

        System.out.println("Account not found.");
        return null;
    }

    private BankAccount selectMergeAccount(String accountType) {
        System.out.println("Select " + accountType + " account:");
        return selectAccount();
    }

    private void executeAccountMerge(
            BankAccount source, BankAccount destination) {

        try {
            currentCustomer.mergeAccounts(source, destination);
            System.out.println("Accounts merged successfully.");
            System.out.println(
                "Remaining account ID: " + destination.getAccountID()
            );
            System.out.println(
                "New balance: $" + destination.getBalance()
            );
        } catch (IllegalArgumentException e) {
            System.out.println("Unable to merge accounts: " + e.getMessage());
        }
    }

    public void displayOptions() {
        System.out.println("""
            Account Management

            0. Back to Main Menu
            1. Create new account
            2. Close existing account
            3. View all accounts
            4. Merge two accounts
            5. Rename account
            """);
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1 -> performCreateAccount();
            case 2 -> performCloseAccount();
            case 3 -> performViewAllAccounts();
            case 4 -> performMergeAccounts();
            case 5 -> performRenameAccount();
            default -> System.out.println("Invalid selection.");
        }
    }

    public void run() {
        int selection = -1;

        while (selection != 0) {
            displayOptions();
            selection = getUserSelection(5);

            if (selection != 0) {
                processInput(selection);
            }
        }
    }
}
