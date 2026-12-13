
package test;

import main.BankAccount;
import main.Transaction;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class TransactionTest {

    @Test
    public void testTransactionType() {
        Transaction transaction = new Transaction("Deposit", 100);

        assertEquals("Deposit", transaction.getType());
    }

    @Test
    public void testTransactionAmount() {
        Transaction transaction = new Transaction("Withdrawal", 50);

        assertEquals(50, transaction.getAmount(), 0.01);
    }

    @Test
    public void testTransactionTimestamp() {
        Transaction transaction = new Transaction("Deposit", 100);

        assertNotNull(transaction.getTimestamp());
    }

    @Test
    public void testTransactionToString() {
        Transaction transaction = new Transaction("Deposit", 100);

        assertTrue(transaction.toString().contains("Deposit"));
        assertTrue(transaction.toString().contains("100"));
    }

    @Test
    public void testTransactionReceipt() {
        Transaction transaction = new Transaction("Deposit", 100);

        String receipt = transaction.getReceipt();

        assertTrue( receipt.contains("Deposit") && receipt.contains("$100") && receipt.contains("Transaction Receipt"));
    }

    @Test
    public void testWithdrawalReceipt() {
        Transaction transaction = new Transaction("Withdrawal", 20);

        String receipt = transaction.getReceipt();

        assertTrue(receipt.contains("Type: Withdrawal") && receipt.contains("Amount: $20.0") && receipt.contains("Transaction Receipt"));
    }

    @Test
    public void testTransactionReceiptTimestamp() {
        Transaction transaction = new Transaction("Deposit", 100);

        assertTrue(transaction.getReceipt().contains(transaction.getTimestamp().toString()));
    }

    @Test
    public void testTransferReceipt() {
        BankAccount source = new BankAccount();
        BankAccount target = new BankAccount();

        source.deposit(100);
        source.transfer(target, 40);

        Transaction transaction = source.getTransactionHistory().get(1);

        String receipt = transaction.getReceipt();

        assertTrue(receipt.contains("Type: Transfer Out")
            && receipt.contains("Amount: $40.0")
            && receipt.contains("Transaction Receipt"));
    }

}
