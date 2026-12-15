
package main;

import java.util.Scanner;

public class AdminMenu extends Menu {

    private final AccountManagementMenu accountMenu;

    public AdminMenu(Customer customer, Scanner keyboardInput,
                     CustomerDirectory directory) {
        this(new AccountManagementMenu(
            customer, keyboardInput, directory
        ));
    }

    public AdminMenu(AccountManagementMenu accountMenu) {
        super(accountMenu.keyboardInput, accountMenu.directory);
        this.accountMenu = accountMenu;
    }

    public void performCollectFee() {
        BankAccount account = accountMenu.selectAccount();

        if (account == null) {
            return;
        }

        System.out.print("Enter the fee amount: ");
        double feeAmount = keyboardInput.nextDouble();

        try {
            account.collectFee(feeAmount);
            System.out.println("Fee collected successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Unable to collect fee, invalid amount.");
        }
    }

    public void performAddInterestPayment() {
        BankAccount account = accountMenu.selectAccount();

        if (account == null) {
            return;
        }

        System.out.print("Enter the interest payment amount: ");
        double interestAmount = keyboardInput.nextDouble();

        try {
            account.addInterestPayment(interestAmount);
            System.out.println("Interest payment added successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println(
                "Unable to add interest payment: invalid amount."
            );
        }
    }

    public void displayOptions() {
        System.out.println("""
            Admin Operations

            0. Back to Main Menu
            1. Collect fees
            2. Add interest payments
            """);
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1 -> performCollectFee();
            case 2 -> performAddInterestPayment();
            default -> System.out.println("Invalid selection.");
        }
    }

    public void run() {
    int selection = -1;

        while (selection != 0) {
            displayOptions();
            selection = getUserSelection(2);

            if (selection != 0) {
                processInput(selection);
            }
        }
    }
}
