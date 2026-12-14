package main;

import java.util.Scanner;

public class AdminMenu extends Menu {

    private final ClientMenu clientMenu;

    public AdminMenu(Customer customer, Scanner keyboardInput,
                     CustomerDirectory directory) {
        super(keyboardInput, directory);
        this.clientMenu = new ClientMenu(customer, keyboardInput, directory);
    }

    public void performCollectFee() {
        BankAccount account = clientMenu.selectAccount();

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
        BankAccount account = clientMenu.selectAccount();

        if (account == null) {
            return;
        }

        System.out.print("Enter the interest payment amount: ");
        double interestAmount = keyboardInput.nextDouble();

        try {
            account.addInterestPayment(interestAmount);
            System.out.println("Interest payment added successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Unable to add interest payment: invalid amount.");
        }
    }
}
