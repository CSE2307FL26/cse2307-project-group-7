package main;

import java.util.Scanner;

public class MainMenu extends Menu {

    private static final int EXIT_SELECTION = 2;
    private static final int LOGOUT_SELECTION = 0;
    private static final int MAX_SELECTION = 22;

    private final AccountManagementMenu accountMenu;
    private final TransactionMenu transactionMenu;
    private final ClientMenu clientMenu;
    private final AdminMenu adminMenu;

    public MainMenu(Customer customer, Scanner keyboardInput,
                    CustomerDirectory directory) {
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
            1. Make a deposit
            2. Exit the app
            3. Withdraw from account
            4. Check account balance
            5. View transaction history
            6. Create new account
            7. Close existing account
            8. Transfer between accounts
            9. Collect fees (admin)
            10. Add interest (admin)
            11. Filter transactions by date range
            12. Filter transactions by type
            13. View all accounts and balances
            14. Check total balance across all accounts
            15. Merge two accounts
            16. Freeze bank account
            17. Unfreeze bank account
            18. Change username
            19. Change password
            20. Create joint account
            21. Rename account
            22. Filter transactions by amount
            """);
    }

    public void processInput(int selection) {
        if (selection <= 10) {
            processPrimaryInput(selection);
        } else {
            processSecondaryInput(selection);
        }
    }

    private void processPrimaryInput(int selection) {
        switch (selection) {
            case LOGOUT_SELECTION -> System.out.println("Successfully logged out.");
            case 1 -> transactionMenu.performDeposit();
            case EXIT_SELECTION -> { }
            case 3 -> transactionMenu.performWithdraw();
            case 4 -> clientMenu.performCheckBalance();
            case 5 -> transactionMenu.performViewTransactionHistory();
            case 6 -> accountMenu.performCreateAccount();
            case 7 -> accountMenu.performCloseAccount();
            case 8 -> transactionMenu.performTransfer();
            case 9 -> adminMenu.performCollectFee();
            case 10 -> adminMenu.performAddInterestPayment();
            default -> System.out.println("Invalid selection.");
        }
    }

    private void processSecondaryInput(int selection) {
        switch (selection) {
            case 11 -> transactionMenu.performFilterTransactionsByDateRange();
            case 12 -> transactionMenu.performFilterTransactionsByType();
            case 13 -> accountMenu.performViewAllAccounts();
            case 14 -> clientMenu.performCheckTotalBalance();
            case 15 -> accountMenu.performMergeAccounts();
            case 16 -> clientMenu.performFreezeAccount();
            case 17 -> clientMenu.performUnfreezeAccount();
            case 18 -> clientMenu.performChangeUsername();
            case 19 -> clientMenu.performChangePassword();
            case 20 -> clientMenu.performCreateJointAccount();
            case 21 -> accountMenu.performRenameAccount();
            case 22 -> transactionMenu.performFilterTransactionsByAmount();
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
