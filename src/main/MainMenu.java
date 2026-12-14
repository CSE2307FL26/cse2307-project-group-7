package main;

import java.util.Scanner;

public class MainMenu extends Menu {

    private static final int EXIT_SELECTION = 2;
    private static final int LOGOUT_SELECTION = 0;
    private static final int MAX_SELECTION = 22;

    private final ClientMenu clientMenu;
    private final AdminMenu adminMenu;

    public MainMenu(Customer customer, Scanner keyboardInput, CustomerDirectory directory) {
        super(keyboardInput, directory);
        this.clientMenu = new ClientMenu(customer, keyboardInput, directory);
        this.adminMenu = new AdminMenu(customer, keyboardInput, directory);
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
        switch (selection) {
            case LOGOUT_SELECTION:
                System.out.println("Successfully logged out.");
                break;
            case 1:
                clientMenu.performDeposit();
                break;
            case EXIT_SELECTION:
                break;
            case 3:
                clientMenu.performWithdraw();
                break;
            case 4:
                clientMenu.performCheckBalance();
                break;
            case 5:
                clientMenu.performViewTransactionHistory();
                break;
            case 6:
                clientMenu.performCreateAccount();
                break;
            case 7:
                clientMenu.performCloseAccount();
                break;
            case 8:
                clientMenu.performTransfer();
                break;
            case 9:
                adminMenu.performCollectFee();
                break;
            case 10:
                adminMenu.performAddInterestPayment();
                break;
            case 11:
                clientMenu.performFilterTransactionsByDateRange();
                break;
            case 12:
                clientMenu.performFilterTransactionsByType();
                break;
            case 13:
                clientMenu.performViewAllAccounts();
                break;
            case 14:
                clientMenu.performCheckTotalBalance();
                break;
            case 15:
                clientMenu.performMergeAccounts();
                break;
            case 16:
                clientMenu.performFreezeAccount();
                break;
            case 17:
                clientMenu.performUnfreezeAccount();
                break;
            case 18:
                clientMenu.performChangeUsername();
                break;
            case 19:
                clientMenu.performChangePassword();
                break;
            case 20:
                clientMenu.performCreateJointAccount();
                break;
            case 21:
                clientMenu.performRenameAccount();
                break;
            case 22:
                clientMenu.performFilterTransactionsByAmount();
                break;
            default:
                System.out.println("Invalid selection.");
        }
    }

    public BankAccount selectAccount() {
        return clientMenu.selectAccount();
    }

    public void performViewAllAccounts() {
        clientMenu.performViewAllAccounts();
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