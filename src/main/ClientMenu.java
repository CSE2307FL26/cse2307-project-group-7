package main;

import java.util.ArrayList;
import java.util.Scanner;

public class ClientMenu extends Menu {

    private final Customer currentCustomer;
    private final AccountManagementMenu accountMenu;

    public ClientMenu(Customer customer, Scanner keyboardInput,
                      CustomerDirectory directory) {
        this(customer, new AccountManagementMenu(
            customer, keyboardInput, directory
        ));
    }

    public ClientMenu(Customer customer,
                      AccountManagementMenu accountMenu) {
        super(accountMenu.keyboardInput, accountMenu.directory);
        this.currentCustomer = customer;
        this.accountMenu = accountMenu;
    }

    public void performCheckBalance() {
        BankAccount account = accountMenu.selectAccount();

        if (account == null) {
            return;
        }

        double balance = currentCustomer.checkAccountBalance(account);
        int accountID = account.getAccountID();

        System.out.println(
            "Your balance for account " + accountID + " is: $" + balance
        );
    }

    public void performCheckTotalBalance() {
        ArrayList<BankAccount> accounts = currentCustomer.listAccounts();

        if (accounts.isEmpty()) {
            System.out.println("No accounts available");
            return;
        }

        System.out.println(
            "Total balance across " + accounts.size()
            + " accounts: $" + currentCustomer.getTotalBalance()
        );
    }

    public void performFreezeAccount() {
        BankAccount account = accountMenu.selectAccount();

        if (account == null) {
            return;
        }

        if (account.isFrozen()) {
            System.out.println("Account is already frozen.");
            return;
        }

        account.freezeAccount();
        System.out.println("Account frozen successfully.");
    }

    public void performUnfreezeAccount() {
        BankAccount account = accountMenu.selectAccount();

        if (account == null) {
            return;
        }

        if (!account.isFrozen()) {
            System.out.println("Account is not frozen.");
            return;
        }

        account.unfreezeAccount();
        System.out.println("Account unfrozen successfully.");
    }

    public void performCreateJointAccount() {
        System.out.print("Enter the other customer's username: ");
        String otherUsername = keyboardInput.next();

        try {
            BankAccount account = directory.createJointAccount(
                currentCustomer.getUsername(), otherUsername
            );

            System.out.println("Joint account created successfully!");
            System.out.println("Account ID: " + account.getAccountID());

        } catch (IllegalArgumentException e) {
            System.out.println(
                "Unable to create joint account: " + e.getMessage()
            );
        }
    }

    public void performChangeUsername() {
        System.out.println("Enter new username:");
        String newUsername = keyboardInput.next();

        try {
            directory.changeUsername(currentCustomer, newUsername);
            System.out.println("Username changed to " + newUsername);
        } catch (IllegalArgumentException e) {
            System.out.println(
                "Unable to change username: " + e.getMessage()
            );
        }
    }

    public void performChangePassword() {
        System.out.println("Enter new password:");
        String newPassword = keyboardInput.next();

        try {
            directory.changePassword(currentCustomer, newPassword);
            System.out.println("Password changed successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println(
                "Unable to change password: " + e.getMessage()
            );
        }
    }
}
