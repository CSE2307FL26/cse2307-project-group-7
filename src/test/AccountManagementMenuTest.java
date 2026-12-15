package test;

import main.AccountManagementMenu;
import main.BankAccount;
import main.Customer;
import main.CustomerDirectory;

import java.util.Scanner;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountManagementMenuTest {

    @Test
    public void testCreateAccount() {
        Customer customer = new Customer(1);
        AccountManagementMenu menu = createMenu(customer, "");

        menu.performCreateAccount();

        assertEquals(1, customer.listAccounts().size());
        assertTrue(customer.listAccounts().get(0)
            .hasOwner(customer.getCustomerID()));
    }

    @Test
    public void testCloseExistingAccount() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        customer.addAccount(account);

        AccountManagementMenu menu = createMenu(
            customer, account.getAccountID() + "\n"
        );

        menu.performCloseAccount();

        assertTrue(customer.listAccounts().isEmpty());
    }

    @Test
    public void testCloseUnknownAccountDoesNotRemoveAccounts() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        customer.addAccount(account);

        AccountManagementMenu menu = createMenu(customer, "-1\n");

        menu.performCloseAccount();

        assertEquals(1, customer.listAccounts().size());
        assertSame(account, customer.listAccounts().get(0));
    }

    @Test
    public void testMergeAccountsThroughMenu() {
        Customer customer = new Customer(1);
        BankAccount source = new BankAccount();
        BankAccount destination = new BankAccount();

        source.deposit(100);
        destination.deposit(50);
        customer.addAccount(source);
        customer.addAccount(destination);

        String input = source.getAccountID() + "\n"
            + destination.getAccountID() + "\n";

        AccountManagementMenu menu = createMenu(customer, input);
        menu.performMergeAccounts();

        assertEquals(1, customer.listAccounts().size());
        assertSame(destination, customer.listAccounts().get(0));
        assertEquals(150, destination.getBalance(), 0.01);
    }

    @Test
    public void testReturnFromAccountSubmenu() {
        Customer customer = new Customer(1);
        AccountManagementMenu menu = createMenu(customer, "0\n");

        assertDoesNotThrow(menu::run);
        assertTrue(customer.listAccounts().isEmpty());
    }

    private AccountManagementMenu createMenu(
            Customer customer, String input) {

        return new AccountManagementMenu(
            customer,
            new Scanner(input),
            new CustomerDirectory()
        );
    }
}
