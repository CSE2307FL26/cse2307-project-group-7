package test;

import main.AdminMenu;
import main.BankAccount;
import main.Customer;
import main.CustomerDirectory;
import main.MainMenu;
import main.ClientMenu;


import java.util.Scanner;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class MainMenuTest {

    @Test
    public void testReturnFromTransactionsSubmenu() {
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer = new Customer(1, "test", "password");

        Scanner keyboardInput = new Scanner("1\n0\n0\n");
        MainMenu menu = new MainMenu(customer, keyboardInput, directory);

        assertTrue(menu.run());
    }

    @Test
    public void testExitFromNewMainMenu() {
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer = new Customer(1, "test", "password");

        Scanner keyboardInput = new Scanner("5\n");
        MainMenu menu = new MainMenu(customer, keyboardInput, directory);

        assertFalse(menu.run());
    }
    
    @Test
    public void testClientMenuCreation() {
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer = new Customer(1, "testuser", "password");
        Scanner keyboardInput = new Scanner(" ");

        ClientMenu menu = new ClientMenu(customer, keyboardInput, directory);

        assertNotNull(menu);
    }

    @Test
    public void testAdminMenuCreation() {
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer = new Customer(1, "testuser", "password");
        Scanner keyboardInput = new Scanner("");

        AdminMenu adminMenu = new AdminMenu(
            customer, keyboardInput, directory
        );

        assertNotNull(adminMenu);
    }

    @Test
    public void testDepositThroughMenu() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        customer.addAccount(account);

        String input = "1\n1\n" + account.getAccountID() + "\n50\n0\n0\n";

        MainMenu menu = new MainMenu(
            customer,
            new Scanner(input),
            new CustomerDirectory()
        );

        menu.run();

        assertEquals(50, account.getBalance(), 0.01);
    }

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
        Scanner input = new Scanner("5");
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
          new Scanner("2\n5\n" + account.getAccountID() + "\nRent money\n0\n0\n"),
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
          new Scanner("2\n5\n" + account.getAccountID() + "\n   \n0\n0\n"),
          new CustomerDirectory());
      assertTrue(menu.run());
      assertEquals("Savings", account.getNickname());
  }

  @Test
  public void testRenameWithoutAccountsReturnsToMenu() {
      MainMenu menu = new MainMenu(new Customer(1), new Scanner("2\n5\n0\n0\n"),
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
          new Scanner("2\n5\n" + other.getAccountID() + "\n0\n0\n"),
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
      MainMenu menu = new MainMenu(customer,
          new Scanner(account.getAccountID() + "\n"),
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
  public void testAmountFilterThroughMenu() {
      String output = runAmountFilter("10\n20\n");
      assertTrue(output.contains("Deposit: $10.0"));
      assertTrue(output.contains("Withdrawal: $20.0"));
      assertFalse(output.contains("Deposit: $100.0"));
  }

  @Test
  public void testAmountFilterReportsNoMatches() {
      assertTrue(runAmountFilter("30\n40\n")
          .contains("No matching transactions found."));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "abc\n", "10\nabc\n", "\n"
  })
  public void testNonNumericAmountReturnsToMenu(String input) {
      assertTrue(runAmountFilter(input)
          .contains("Enter a number for each amount."));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "20\n10\n", "-1\n10\n", "NaN\n10\n", "0\nInfinity\n"
  })
  public void testInvalidAmountRangeReturnsToMenu(String input) {
      assertTrue(runAmountFilter(input)
          .contains("Use non-negative amounts"));
  }

  @Test
  public void testAmountFilterWithoutAccountsReturnsToMenu() {
      MainMenu menu = new MainMenu(new Customer(1), new Scanner("1\n7\n0\n0\n"),
          new CustomerDirectory());
      assertTrue(menu.run());
  }

  @Test
  public void testAmountFilterRejectsUnknownAccount() {
      Customer customer = new Customer(1);
      customer.addAccount(new BankAccount());
      MainMenu menu = new MainMenu(customer, new Scanner("1\n7\n-1\n0\n0\n"),
          new CustomerDirectory());
      assertTrue(menu.run());
  }

  private String runAmountFilter(String input) {
      Customer customer = new Customer(1);
      BankAccount account = new BankAccount();
      account.deposit(100);
      account.deposit(10);
      account.withdraw(20);
      customer.addAccount(account);
      MainMenu menu = new MainMenu(customer,
          new Scanner("1\n7\n" + account.getAccountID() + "\n" + input + "0\n0\n"),
          new CustomerDirectory());
      return captureMenuOutput(menu);
  }

  private String captureMenuOutput(MainMenu menu) {
      ByteArrayOutputStream output = new ByteArrayOutputStream();
      PrintStream original = System.out;
      try (PrintStream captured = new PrintStream(output)) {
          System.setOut(captured);
          assertTrue(menu.run());
      } finally {
          System.setOut(original);
      }
      return output.toString();
  }


    @Test
    public void testUnfreezeAndProfileChangesUseDifferentMenuOptions() {
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer = new Customer(1, "student", "oldPassword");
        directory.registerCustomer(customer);
        BankAccount account = new BankAccount();
        account.freezeAccount();
        customer.addAccount(account);
        String input = "3\n4\n" + account.getAccountID() + "\n5\nnewUsername\n6\nnewPassword\n0\n0\n";
        MainMenu menu = new MainMenu(customer, new Scanner(input), directory);

        assertTrue(menu.run());
        assertFalse(account.isFrozen());
        assertSame(customer, directory.login("newUsername", "newPassword"));
        assertThrows(IllegalArgumentException.class,
            () -> directory.login("student", "oldPassword"));
    }
}
