
package test;

import main.BankAccount;
import main.Transaction;
import java.time.LocalDate;
import java.util.ArrayList;


import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;


public class BankAccountTest {

    @Test
    public void testDeposit() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);
        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidDeposit() {
        BankAccount testAccount = new BankAccount();
        try {
            testAccount.deposit(-50);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testTransactionHistoryEmpty() {
        BankAccount account = new BankAccount();
        assertEquals(0, account.getTransactionHistory().size());
    }

    @Test
    public void testSingleTransaction() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertEquals(1, account.getTransactionHistory().size());
        assertEquals("Deposit", account.getTransactionHistory().get(0).getType());
        assertEquals(100, account.getTransactionHistory().get(0).getAmount(), 0.01);
    }

    @Test
    public void testMultipleTransactions() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.deposit(50);

        assertEquals(2, account.getTransactionHistory().size());
        assertEquals(100, account.getTransactionHistory().get(0).getAmount(), 0.01);
        assertEquals(50, account.getTransactionHistory().get(1).getAmount(), 0.01);
    }

    @Test
    public void testWithdraw() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);
        testAccount.withdraw(20);
        assertEquals(30, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidWithdraw() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);
        try {
            testAccount.withdraw(-20);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testWithdrawMoreThanBalance() {
        BankAccount testAccount = new BankAccount();
        testAccount.withdraw(20);
        assertEquals(-20, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testEmptyWithdraw() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);
        testAccount.withdraw(0);
        assertEquals(50, testAccount.getBalance(), 0.1);
    }


    @Test
    public void testTransferBetweenAccounts() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(200);
        source.transfer(target, 75);

        assertEquals(125, source.getBalance(), 0.01);
        assertEquals(75, target.getBalance(), 0.01);
    }


@Test
public void testTransferInsufficientFunds() {
    BankAccount source = new BankAccount();
    BankAccount target = new BankAccount();

    source.deposit(50);

    assertThrows(IllegalArgumentException.class,
        () -> source.transfer(target, 100));

    assertEquals(50, source.getBalance(), 0.01);
    assertEquals(0, target.getBalance(), 0.01);
}

@Test
public void testTransferInvalidAmount() {
    BankAccount source = new BankAccount();
    BankAccount target = new BankAccount();

    source.deposit(100);

    assertThrows(IllegalArgumentException.class,
        () -> source.transfer(target, -20));

    assertThrows(IllegalArgumentException.class,
        () -> source.transfer(target, 0));
}

    @Test
    public void testTransferRecorded() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(100);
        source.transfer(target, 40);

        assertEquals(2, source.getTransactionHistory().size());
        assertEquals(1, target.getTransactionHistory().size());

        assertEquals("Transfer Out",
            source.getTransactionHistory().get(1).getType());

        assertEquals("Transfer In",
            target.getTransactionHistory().get(0).getType());

        assertEquals(40,
            target.getTransactionHistory().get(0).getAmount(), 0.01);
    }

    //transfer from account to that same account? transfer from account to nonexistent account

    @Test
    public void testAddInterestPayment() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.addInterestPayment(20);

        assertEquals(120, account.getBalance(), 0.01);
    }

    @Test
    public void testAddInterestToEmptyAccount() {
        BankAccount account = new BankAccount();
        account.addInterestPayment(25);

        assertEquals(25, account.getBalance(), 0.01);
    }

    @Test
    public void testMultipleInterestPayments() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.addInterestPayment(10);
        account.addInterestPayment(15);

        assertEquals(125, account.getBalance(), 0.01);
    }

    @Test
    public void testNegativeInterestPayment() {
        BankAccount account = new BankAccount();

        assertThrows(IllegalArgumentException.class, () -> {
            account.addInterestPayment(-10);
        });

        assertEquals(0, account.getBalance(), 0.01);
    }

    @Test
    public void testZeroInterestPayment() {
        BankAccount account = new BankAccount();

        assertThrows(IllegalArgumentException.class, () -> {
            account.addInterestPayment(0);
        });

        assertEquals(0, account.getBalance(), 0.01);
    }

    @Test
    public void testInterestPaymentTransactionHistory() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.addInterestPayment(20);

        assertEquals(2, account.getTransactionHistory().size());
        assertEquals("Interest Payment",
            account.getTransactionHistory().get(1).getType());
        assertEquals(20,
            account.getTransactionHistory().get(1).getAmount(), 0.01);
    }


    @Test
    public void testTransferToSameAccount() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertThrows(IllegalArgumentException.class,
            () -> account.transfer(account, 50));

        assertEquals(100, account.getBalance(), 0.01);
        assertEquals(1, account.getTransactionHistory().size());
    }

    @Test
    public void testTransferToNullAccount() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertThrows(IllegalArgumentException.class,
            () -> account.transfer(null, 50));

        assertEquals(100, account.getBalance(), 0.01);
        assertEquals(1, account.getTransactionHistory().size());
    }


    @Test
    public void testTransactionsWithinDateRange() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.withdraw(20);

        LocalDate today = LocalDate.now();

        ArrayList<Transaction> results =
            account.getTransactionsByDateRange(today, today);

        assertEquals(2, results.size());
    }

    @Test
    public void testTransactionsOutsideDateRange() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        LocalDate yesterday = LocalDate.now().minusDays(1);

        ArrayList<Transaction> results =
            account.getTransactionsByDateRange(yesterday, yesterday);

        assertTrue(results.isEmpty());
    }

    @Test
    public void testDateRangeNoMatches() {
        BankAccount account = new BankAccount();

        ArrayList<Transaction> results =
            account.getTransactionsByDateRange(
                LocalDate.now().minusDays(7), LocalDate.now());

        assertTrue(results.isEmpty());
    }

    @Test
    public void testInvalidDateRange() {
        BankAccount account = new BankAccount();

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        assertThrows(IllegalArgumentException.class,
            () -> account.getTransactionsByDateRange(today, yesterday));
    }

    @Test
    public void testFilterTransactionsByType() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.withdraw(20);
        account.deposit(50);

        ArrayList<Transaction> results =
            account.getTransactionsByType("Deposit");

        assertEquals(2, results.size());
        assertEquals(100, results.get(0).getAmount(), 0.01);
        assertEquals(50, results.get(1).getAmount(), 0.01);
    }

    @Test
    public void testFilterByTypeNoMatches() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        ArrayList<Transaction> results =
            account.getTransactionsByType("Transfer In");

        assertTrue(results.isEmpty());
    }

    @Test
    public void testFilterByTypeEmptyHistory() {
        BankAccount account = new BankAccount();

        ArrayList<Transaction> results =
            account.getTransactionsByType("Deposit");

        assertTrue(results.isEmpty());
    }

    @Test
    public void testFilterByTypeCaseInsensitive() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.deposit(50);

        ArrayList<Transaction> results =
            account.getTransactionsByType("deposit");

        assertEquals(2, results.size());
    }


    @Test
    public void testCollectFee() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        account.collectFee(25);
        
        assertEquals(75, account.getBalance(), 0.01);
    }

    @Test
    public void testCollectFeeExceedsBalance() {
        BankAccount account = new BankAccount();
        account.deposit(50);

        assertThrows(IllegalArgumentException.class,
            () -> account.collectFee(75));

        assertEquals(50, account.getBalance(), 0.01);
    }

    @Test
    public void testCollectNegativeFee() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertThrows(IllegalArgumentException.class,
            () -> account.collectFee(-10));

        assertEquals(100, account.getBalance(), 0.01);
    }

    @Test
    public void testCollectZeroFee() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertThrows(IllegalArgumentException.class,
            () -> account.collectFee(0));

        assertEquals(100, account.getBalance(), 0.01);
    }

    @Test
    public void testCollectFeeTransactionHistory() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        account.collectFee(20);

        ArrayList<Transaction> history =
            account.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals("Fee", history.get(1).getType());
        assertEquals(20, history.get(1).getAmount(), 0.01);
        assertEquals(80, account.getBalance(), 0.01);
    }

    @Test
    public void testCollectNonFiniteFee() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertThrows(IllegalArgumentException.class,
            () -> account.collectFee(Double.NaN));

        assertEquals(100, account.getBalance(), 0.01);
    }

    @Test
    public void testNewAccountNotFrozen() {
    BankAccount account = new BankAccount();

    assertFalse(account.isFrozen());
    }

    @Test
    public void testFreezeAccount() {
        BankAccount account = new BankAccount();

        account.freezeAccount();

        assertTrue(account.isFrozen());
    }

    @Test
    public void testFreezeAccountTwice() {
        BankAccount account = new BankAccount();

        account.freezeAccount();
        account.freezeAccount();

        assertTrue(account.isFrozen());
    }

    @Test
    public void testFrozenAccountCannotDeposit() {
        BankAccount account = new BankAccount();
        account.freezeAccount();

        assertThrows(IllegalStateException.class,
            () -> account.deposit(100));
    }

    @Test
    public void testFrozenAccountCannotWithdraw() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.freezeAccount();

        assertThrows(IllegalStateException.class,
            () -> account.withdraw(50));
    }

    @Test
    public void testFrozenAccountCannotTransfer() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(100);
        source.freezeAccount();

        assertThrows(IllegalStateException.class,
            () -> source.transfer(target, 50));
    }

    @Test
    public void testTransferIntoFrozenAccount() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(100);
        target.freezeAccount();

        assertThrows(IllegalStateException.class,
            () -> source.transfer(target, 50));
    }

  @Test
  public void testNewAccountHasNoNickname() {
      assertEquals("", new BankAccount().getNickname());
  }

  @Test
  public void testRenameAccountTrimsSpacesAndKeepsAccountDetails() {
      BankAccount account = new BankAccount();
      account.deposit(50);
      int id = account.getAccountID();
      account.setNickname("Savings");
      account.setNickname("  Rent money  ");
      assertEquals("Rent money", account.getNickname());
      assertEquals(id, account.getAccountID());
      assertEquals(50, account.getBalance());
  }

  @Test
  public void testAmountRangeIncludesBoundariesAndDifferentTypes() {
      BankAccount account = new BankAccount();
      account.deposit(100);
      account.deposit(10);
      account.withdraw(20);
      account.collectFee(30);
      account.addInterestPayment(5);
      ArrayList<Transaction> history = account.getTransactionHistory();
      assertEquals(history.subList(1, 4), account.getTransactionsByAmountRange(10, 30));
      assertEquals(5, account.getTransactionHistory().size());
      assertEquals(65, account.getBalance());
  }

  @Test
  public void testAmountRangeCanMatchOneExactAmount() {
      BankAccount account = new BankAccount();
      account.deposit(12.50);
      account.withdraw(12.50);
      account.deposit(13);
      assertEquals(2, account.getTransactionsByAmountRange(12.50, 12.50).size());
  }

  @Test
  public void testAmountRangeWithNoMatchesOrNoHistory() {
      BankAccount account = new BankAccount();
      assertTrue(account.getTransactionsByAmountRange(0, 100).isEmpty());
      account.deposit(5);
      assertTrue(account.getTransactionsByAmountRange(10, 20).isEmpty());
  }

  @Test
  public void testAmountRangeIncludesZeroAndDoesNotExposeHistory() {
      BankAccount account = new BankAccount();
      account.deposit(0);
      ArrayList<Transaction> matches = account.getTransactionsByAmountRange(0, 0);
      assertEquals(1, matches.size());
      matches.clear();
      assertEquals(1, account.getTransactionHistory().size());
  }
    @Test
    public void testUnfreezeAccount() {
        BankAccount account = new BankAccount();
        account.freezeAccount();

        account.unfreezeAccount();

        assertFalse(account.isFrozen());
    }

    @Test
    public void testUnfreezeAlreadyActiveAccount() {
        BankAccount account = new BankAccount();

        account.unfreezeAccount();

        assertFalse(account.isFrozen());
    }

    @Test
    public void testDepositAfterUnfreeze() {
        BankAccount account = new BankAccount();
        account.freezeAccount();
        account.unfreezeAccount();

        account.deposit(100);

        assertEquals(100, account.getBalance(), 0.01);
    }

    @Test
    public void testWithdrawAfterUnfreeze() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.freezeAccount();
        account.unfreezeAccount();

        account.withdraw(40);

        assertEquals(60, account.getBalance(), 0.01);
    }

    @Test
    public void testTransferAfterUnfreeze() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(100);
        source.freezeAccount();
        source.unfreezeAccount();

        source.transfer(target, 40);

        assertEquals(60, source.getBalance(), 0.01);
    }

    @Test
    public void testTransferIntoUnfrozenAccount() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(100);
        target.freezeAccount();
        target.unfreezeAccount();

        source.transfer(target, 40);

        assertEquals(40, target.getBalance(), 0.01);
    }

    @Test
    public void testFreezeAfterUnfreeze() {
        BankAccount account = new BankAccount();
        account.freezeAccount();
        account.unfreezeAccount();
        account.freezeAccount();

        assertTrue(account.isFrozen());
    }

}
