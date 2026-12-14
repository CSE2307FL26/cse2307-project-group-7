package main;

import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MainMenu {

    private static final int EXIT_SELECTION = 2;
    private static final int LOGOUT_SELECTION = 0;
    private static final int MAX_SELECTION = 22;

    private CustomerDirectory directory;
	private Customer currentCustomer;
    private Scanner keyboardInput;

    public MainMenu(Customer customer, Scanner keyboardInput, CustomerDirectory directory) {
        this.currentCustomer = customer;
        this.keyboardInput = keyboardInput;
        this.directory = directory;
    }

    public void displayOptions() {
        System.out.println("Welcome to the 237 Bank App!");

        System.out.println("0. Log out");
        System.out.println("1. Make a deposit");
        System.out.println("2. Exit the app");
        System.out.println("3. Withdraw from account");
        System.out.println("4. Check account balance");
        System.out.println("5. View transaction history");
        System.out.println("6. Create new account");
        System.out.println("7. Close existing account");
        System.out.println("8. Transfer between accounts");
        System.out.println("9. Collect fees (admin)");
        System.out.println("10. Add interest (admin)");
        System.out.println("11. Filter transactions by date range");
        System.out.println("12. Filter transactions by type");
        System.out.println("13. View all accounts and balances");
        System.out.println("14. Check total balance across all accounts");
        System.out.println("15. Merge two accounts");
        System.out.println("16. Freeze bank account");
        System.out.println("17. Unfreeze bank account");
        System.out.println("18. Change username");
        System.out.println("19. Change password");
        System.out.println("21. Rename account");
        System.out.println("20. Create joint account");
        System.out.println("22. Filter transactions by amount");
}

    public int getUserSelection(int max) {
        int selection = -1;
        while (selection < 0 || selection > max) {
            System.out.print("Please make a selection: ");
            selection = keyboardInput.nextInt();
        }
        return selection;
    }


    public void processInput(int selection) {
        switch (selection) {
            case LOGOUT_SELECTION:
                System.out.println("Successfully logged out.");
                break;
            case 1:
                performDeposit();
                break;
            case 2:
                break;
            case 3:
                performWithdraw();
                break;
            case 4:
                performCheckBalance();
                break;
            case 5:
                performViewTransactionHistory();
                break;
            case 6:
                performCreateAccount();
                break;
            case 7:
                performCloseAccount();
                break;
            case 8:
                performTransfer();
                break;
            case 9:
                performCollectFee();
                break;
            case 10:
                performAddInterestPayment();
                break;
            case 11:
                performFilterTransactionsByDateRange();
                break;

            case 12:
                performFilterTransactionsByType();
                break;
            case 13:
                performViewAllAccounts();
                break;
            case 14:
                performCheckTotalBalance();
                break;
            case 15:
                performMergeAccounts();
                break;
            case 16:
                performFreezeAccount();
                break;
            case 17:
                performUnfreezeAccount();
                break;
            case 18:
                performChangeUsername();
                break;
            case 19:
                performChangePassword();
                break;
            case 20:
                performCreateJointAccount();
                break;
            
            case 21:
                performRenameAccount();
            case 22:
                performFilterTransactionsByAmount();
                break;

            default:
                System.out.println("Invalid selection.");
        }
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

    
    private void displayAccounts(ArrayList<BankAccount> accounts) {
        System.out.println("Your accounts:");

        for (BankAccount account : accounts) {
            System.out.println(
                "Account ID: " + account.getAccountID()
                + (account.getNickname().isEmpty() ? "" : " | " + account.getNickname())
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


    public void performViewTransactionHistory() {
        BankAccount account = selectAccount();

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

    public void performCreateAccount() {
        BankAccount newAccount = new BankAccount();
        currentCustomer.addAccount(newAccount);

        System.out.println("Account created successfully!");
        System.out.println("Account ID: " + newAccount.getAccountID());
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

        int accountIndex = accounts.indexOf(account);

        if (currentCustomer.removeAccount(accountIndex)) {
            System.out.println("Account closed");
        } else {
            System.out.println("Unable to close account.");
        }
    }
    public void performDeposit() {
        BankAccount account = selectAccount();

        if (account == null) {
            return;
        }

        System.out.print("How much do you want to deposit: ");
        double amount = keyboardInput.nextDouble();

        try {
            account.deposit(amount);
            System.out.println("Deposit successful.");
            printReceipt(account);
        }catch (IllegalStateException e) {
            System.out.println("Transaction denied: Account is frozen.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid deposit amount.");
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
        return selectAccount();
    }

    private double promptForTransferAmount() {
        System.out.print("Enter transfer amount: ");
        return keyboardInput.nextDouble();
    }

    private void executeTransfer(BankAccount source, BankAccount target, double amount) {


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


    public void performCollectFee() {
        BankAccount account = selectAccount();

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
        BankAccount account = selectAccount();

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

    public void performCheckBalance(){
        BankAccount account = selectAccount();
        if (account == null) {
            return;
        }
        double balance = currentCustomer.checkAccountBalance(account);
        int id = account.getAccountID();
        System.out.println("Your balance for account " + id + " is: $"+balance);
    }

    public void performWithdraw(){
        BankAccount account = selectAccount();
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


    public void performFilterTransactionsByType() {
        BankAccount account = selectAccount();
    
        if (account == null) {
            return;
        }
    
        String type = promptForTransactionType();
        displayTransactions(account.getTransactionsByType(type));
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
        

    public void performFilterTransactionsByDateRange() {
        BankAccount account = selectAccount();
    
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
    

    private LocalDate promptForDate(String dateType) {
        System.out.print("Enter " + dateType + " date (YYYY-MM-DD): ");
        return LocalDate.parse(keyboardInput.nextLine().trim());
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
    

    public void performViewAllAccounts() {
        ArrayList<BankAccount> accounts = currentCustomer.listAccounts();

        if (accounts.isEmpty()) {
            System.out.println("No accounts available.");
            return;
        }

        displayAccounts(accounts);
    }

    public void printReceipt(BankAccount account) {
        ArrayList<Transaction> history = account.getTransactionHistory();
        Transaction latestTransaction = history.get(history.size() - 1);

        System.out.println(latestTransaction.getReceipt());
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

    public void performCheckTotalBalance(){
        ArrayList<BankAccount> accounts = currentCustomer.listAccounts();
        if (accounts.isEmpty()){
            System.out.println("No accounts available");
        }
        else {
            int numAccounts = accounts.size();
            double totalBalance = currentCustomer.getTotalBalance();
            System.out.println("Total balance across "+numAccounts + " accounts: $"+ totalBalance);
    }
}

    public void performChangeUsername(){
        System.out.println("Enter new username:");
        String newUsername = keyboardInput.next();
        try{
            directory.changeUsername(currentCustomer, newUsername);
            System.out.println("Username changed to " + newUsername);
        } catch (IllegalArgumentException e){
            System.out.println("Unable to change username: " + e.getMessage());
        }
    }

    public void performChangePassword(){
        System.out.println("Enter new password:");
        String newPassword = keyboardInput.next();
        try{
            directory.changePassword(currentCustomer, newPassword);
            System.out.println("Password changed successfully.");
        } catch (IllegalArgumentException e){
            System.out.println("Unable to change password: " + e.getMessage());
        }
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

    public void performFreezeAccount() {
        BankAccount account = selectAccount();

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

public void performFilterTransactionsByAmount() {
    BankAccount account = selectAccount();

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

private double promptForAmount(String boundary) {
    System.out.print("Enter " + boundary + " amount: ");
    return Double.parseDouble(keyboardInput.nextLine().trim());
}

    public void performUnfreezeAccount() {
        BankAccount account = selectAccount();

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
                currentCustomer.getUsername(),
                otherUsername
            );
    
            System.out.println("Joint account created successfully!");
            System.out.println("Account ID: " + account.getAccountID());
    
        } catch (IllegalArgumentException e) {
            System.out.println(
                "Unable to create joint account: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {
        BankApplication.run();
}}