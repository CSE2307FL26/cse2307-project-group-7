package main;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class TransactionMenu extends Menu {

    private final Customer currentCustomer;
    private final AccountManagementMenu accountMenu;

    public TransactionMenu(Customer customer,
    AccountManagementMenu accountMenu) {
    super(accountMenu.keyboardInput, accountMenu.directory);
    this.currentCustomer = customer;
    this.accountMenu = accountMenu;
    }

    public void performDeposit() {
        BankAccount account = accountMenu.selectAccount();
        if (account == null) {
            return;
        }

        System.out.print("How much do you want to deposit: ");
        double amount = keyboardInput.nextDouble();

        try {
            account.deposit(amount);
            System.out.println("Deposit successful.");
            printReceipt(account);
        } catch (IllegalStateException e) {
            System.out.println("Transaction denied: Account is frozen.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid deposit amount.");
        }
    }

    public void performWithdraw() {
        BankAccount account = accountMenu.selectAccount();
        if (account == null) {
            return;
        }

        System.out.print("How much do you want to withdraw: ");
        double amount = keyboardInput.nextDouble();

        try {
            account.withdraw(amount);
            System.out.println("Withdraw successful.");
            printReceipt(account);
        } catch (IllegalStateException e) {
            System.out.println("Transaction denied: Account is frozen.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid withdraw amount.");
        }
    }

    public void performTransfer() {
        if (!hasEnoughAccountsForTransfer()) {
            return;
        }

        BankAccount source = selectTransferAccount("source");
        if (source == null) {
            return;
        }

        BankAccount target = selectTransferAccount("target");
        if (target == null) {
            return;
        }

        double amount = promptForTransferAmount();
        executeTransfer(source, target, amount);
    }

    private boolean hasEnoughAccountsForTransfer() {
        if (currentCustomer.listAccounts().size() < 2) {
            System.out.println(
                "You need at least two accounts to transfer money."
            );
            return false;
        }

        return true;
    }

    private BankAccount selectTransferAccount(String accountType) {
        System.out.println("Select " + accountType + " account:");
        return accountMenu.selectAccount();
    }

    private double promptForTransferAmount() {
        System.out.print("Enter transfer amount: ");
        return keyboardInput.nextDouble();
    }

    private void executeTransfer(
            BankAccount source, BankAccount target, double amount) {

        try {
            source.transfer(target, amount);
            System.out.println("Transfer successful.");
            printReceipt(source);
        } catch (IllegalStateException e) {
            System.out.println("Transaction denied: Account is frozen.");
        } catch (IllegalArgumentException e) {
            System.out.println("Transfer failed.");
        }
    }

    public void performViewTransactionHistory() {
        BankAccount account = accountMenu.selectAccount();
        if (account == null) {
            return;
        }

        ArrayList<Transaction> history = account.getTransactionHistory();

        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : history) {
            System.out.println(transaction);
        }
    }

    public void performFilterTransactionsByType() {
        BankAccount account = accountMenu.selectAccount();
        if (account == null) {
            return;
        }

        String type = promptForTransactionType();
        displayTransactions(account.getTransactionsByType(type));
    }

    public void performFilterTransactionsByDateRange() {
        BankAccount account = accountMenu.selectAccount();
        if (account == null) {
            return;
        }

        keyboardInput.nextLine();

        try {
            LocalDate start = promptForDate("start");
            LocalDate end = promptForDate("end");

            displayTransactions(
                account.getTransactionsByDateRange(start, end)
            );
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date range.");
        }
    }

    public void performFilterTransactionsByAmount() {
        BankAccount account = accountMenu.selectAccount();
        if (account == null) {
            return;
        }

        keyboardInput.nextLine();

        try {
            double minimum = promptForAmount("minimum");
            double maximum = promptForAmount("maximum");

            displayTransactions(
                account.getTransactionsByAmountRange(minimum, maximum)
            );
        } catch (NumberFormatException e) {
            System.out.println("Enter a number for each amount.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void printReceipt(BankAccount account) {
        ArrayList<Transaction> history = account.getTransactionHistory();
        Transaction latestTransaction = history.get(history.size() - 1);

        System.out.println(latestTransaction.getReceipt());
    }

    private String promptForTransactionType() {
        System.out.println("Available transaction types:");
        System.out.println("Deposit");
        System.out.println("Withdrawal");
        System.out.println("Transfer In");
        System.out.println("Transfer Out");
        System.out.println("Fee");
        System.out.println("Interest Payment");

        System.out.print("Enter transaction type: ");
        keyboardInput.nextLine();

        return keyboardInput.nextLine().trim();
    }

    private LocalDate promptForDate(String dateType) {
        System.out.print("Enter " + dateType + " date (YYYY-MM-DD): ");
        return LocalDate.parse(keyboardInput.nextLine().trim());
    }

    private double promptForAmount(String boundary) {
        System.out.print("Enter " + boundary + " amount: ");
        return Double.parseDouble(keyboardInput.nextLine().trim());
    }

    private void displayTransactions(ArrayList<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("No matching transactions found.");
            return;
        }

        System.out.println("Matching transactions:");

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }
    }

    public void displayOptions() {
        System.out.println("""
            Transactions

            0. Back to Main Menu
            1. Make a deposit
            2. Withdraw from account
            3. Transfer between accounts
            4. View transaction history
            5. Filter transactions by date range
            6. Filter transactions by type
            7. Filter transactions by amount
            """);
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1 -> performDeposit();
            case 2 -> performWithdraw();
            case 3 -> performTransfer();
            case 4 -> performViewTransactionHistory();
            case 5 -> performFilterTransactionsByDateRange();
            case 6 -> performFilterTransactionsByType();
            case 7 -> performFilterTransactionsByAmount();
            default -> System.out.println("Invalid selection.");
        }
    }

    public void run() {
        int selection = -1;

        while (selection != 0) {
            displayOptions();
            selection = getUserSelection(7);

            if (selection != 0) {
                processInput(selection);
            }
        }
    }
}