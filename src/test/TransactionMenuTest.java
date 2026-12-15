package test;

import main.AccountManagementMenu;
import main.BankAccount;
import main.Customer;
import main.CustomerDirectory;
import main.TransactionMenu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TransactionMenuTest {

    @Test
    public void testWithdrawThroughTransactionMenu() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        customer.addAccount(account);
        account.deposit(100);

        TransactionMenu menu = createMenu(
            customer, account.getAccountID() + "\n35\n"
        );

        menu.performWithdraw();

        assertEquals(65, account.getBalance(), 0.01);
        assertEquals("Withdrawal",
            account.getTransactionHistory().get(1).getType());
    }

    @Test
    public void testTransferThroughTransactionMenu() {
        Customer customer = new Customer(1);
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        customer.addAccount(source);
        customer.addAccount(target);
        source.deposit(100);

        String input = source.getAccountID() + "\n"
            + target.getAccountID() + "\n40\n";

        TransactionMenu menu = createMenu(customer, input);
        menu.performTransfer();

        assertEquals(60, source.getBalance(), 0.01);
        assertEquals(40, target.getBalance(), 0.01);
        assertEquals("Transfer Out",
            source.getTransactionHistory().get(1).getType());
        assertEquals("Transfer In",
            target.getTransactionHistory().get(0).getType());
    }

    @Test
    public void testEmptyTransactionHistoryDisplaysMessage() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        customer.addAccount(account);

        TransactionMenu menu = createMenu(
            customer, account.getAccountID() + "\n"
        );

        String output = captureOutput(
            menu::performViewTransactionHistory
        );

        assertTrue(output.contains("No transactions found."));
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testFilterTransactionsByType() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        customer.addAccount(account);

        account.deposit(100);
        account.withdraw(20);

        TransactionMenu menu = createMenu(
            customer, account.getAccountID() + "\nDeposit\n"
        );

        String output = captureOutput(
            menu::performFilterTransactionsByType
        );

        assertTrue(output.contains("Deposit: $100.0"));
        assertFalse(output.contains("Withdrawal: $20.0"));
    }

    @Test
    public void testInvalidDateFormatDisplaysError() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        customer.addAccount(account);

        TransactionMenu menu = createMenu(
            customer,
            account.getAccountID() + "\ninvalid-date\n"
        );

        String output = captureOutput(
            menu::performFilterTransactionsByDateRange
        );

        assertTrue(output.contains("Invalid date format"));
    }

    private TransactionMenu createMenu(
            Customer customer, String input) {

        AccountManagementMenu accountMenu = new AccountManagementMenu(
            customer,
            new Scanner(input),
            new CustomerDirectory()
        );

        return new TransactionMenu(customer, accountMenu);
    }

    private String captureOutput(Runnable action) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try (PrintStream captured = new PrintStream(output)) {
            System.setOut(captured);
            action.run();
        } finally {
            System.setOut(original);
        }

        return output.toString();
    }
}
