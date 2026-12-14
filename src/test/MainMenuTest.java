package test;

import main.BankAccount;
import main.Customer;
import main.CustomerDirectory;
import main.MainMenu;

import java.util.Scanner;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MainMenuTest {

    @Test
    public void testLogout() {
        Customer customer = new Customer(1);
        Scanner input = new Scanner("0");
        CustomerDirectory directory = new CustomerDirectory();

        MainMenu menu = new MainMenu(customer, input, directory);

        assertTrue(menu.run());
    }

    @Test
    public void testExit() {
        Customer customer = new Customer(1);
        Scanner input = new Scanner("2");
        CustomerDirectory directory = new CustomerDirectory();

        MainMenu menu = new MainMenu(customer, input, directory);

        assertFalse(menu.run());
    }

    @Test
    public void testRenameAccountThroughMenu() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        customer.addAccount(account);
        MainMenu menu = new MainMenu(customer,
            new Scanner("21\n" + account.getAccountID() + "\nRent money\n0\n"),
            new CustomerDirectory());
        assertTrue(menu.run());
        assertEquals("Rent money", account.getNickname());
    }

    @Test
    public void testBlankNicknameReturnsToMenu() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        account.setNickname("Savings");
        customer.addAccount(account);
        MainMenu menu = new MainMenu(customer,
            new Scanner("21\n" + account.getAccountID() + "\n   \n0\n"),
            new CustomerDirectory());
        assertTrue(menu.run());
        assertEquals("Savings", account.getNickname());
    }

    @Test
    public void testRenameWithoutAccountsReturnsToMenu() {
        MainMenu menu = new MainMenu(new Customer(1), new Scanner("21\n0\n"),
            new CustomerDirectory());
        assertTrue(menu.run());
    }

    @Test
    public void testCannotRenameAnotherCustomersAccount() {
        Customer customer = new Customer(1);
        BankAccount own = new BankAccount();
        BankAccount other = new BankAccount();
        other.setNickname("Other account");
        customer.addAccount(own);
        MainMenu menu = new MainMenu(customer,
            new Scanner("21\n" + other.getAccountID() + "\n0\n"),
            new CustomerDirectory());
        assertTrue(menu.run());
        assertEquals("Other account", other.getNickname());
        assertEquals("", own.getNickname());
    }

    @Test
    public void testNicknameAppearsInAccountLists() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        account.setNickname("Rent money");
        customer.addAccount(account);
        MainMenu menu = new MainMenu(customer, new Scanner(account.getAccountID() + "\n"),
            new CustomerDirectory());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try (PrintStream captured = new PrintStream(output)) {
            System.setOut(captured);
            menu.performViewAllAccounts();
            assertTrue(output.toString().contains("Rent money"));
            output.reset();
            assertSame(account, menu.selectAccount());
            assertTrue(output.toString().contains("Rent money"));
        } finally {
            System.setOut(original);
        }
    }


    @Test
    public void testUnfreezeAndProfileChangesUseDifferentMenuOptions() {
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer = new Customer(1, "student", "oldPassword");
        directory.registerCustomer(customer);
        BankAccount account = new BankAccount();
        account.freezeAccount();
        customer.addAccount(account);
        String input = "17\n" + account.getAccountID()
            + "\n18\nnewUsername\n19\nnewPassword\n0\n";
        MainMenu menu = new MainMenu(customer, new Scanner(input), directory);

        assertTrue(menu.run());
        assertFalse(account.isFrozen());
        assertSame(customer, directory.login("newUsername", "newPassword"));
        assertThrows(IllegalArgumentException.class,
            () -> directory.login("student", "oldPassword"));
    }

}
