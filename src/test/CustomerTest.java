package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import main.BankAccount;
import main.Customer;

public class CustomerTest {

    @Test 
    public void testCustomerID(){
        Customer customer = new Customer(1);

        int id = customer.getCustomerID();

        assertEquals(1, id);
    }

    @Test 
    public void testAddAcct(){
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();

        customer.addAccount(account);

        assertEquals(1, customer.listAccounts().size());
    }

    @Test
    public void testCheckAccountBalanceOneAccount(){
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();
        account.deposit(10);
        customer.addAccount(account);
        
        assertEquals(10, customer.checkAccountBalance(account));
    }

    @Test 
    public void testCheckAccountBalanceMultipleAccounts(){
        Customer customer = new Customer(1);
        BankAccount account1 = new BankAccount();
        BankAccount account2 = new BankAccount();
        account1.deposit(10);
        account2.deposit(20);
        customer.addAccount(account1);
        customer.addAccount(account2);
        
        assertEquals(20, customer.checkAccountBalance(account2));
    }

    @Test 
    public void testInvalidCheckAccountBalance(){
        Customer customer = new Customer(1);
        BankAccount account1 = new BankAccount();
        BankAccount account2 = new BankAccount();
        account1.deposit(10);
        account2.deposit(20);
        customer.addAccount(account1);
        try {
            customer.checkAccountBalance(account2);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }
    
    @Test 
    public void testCloseAcct(){
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();

        customer.addAccount(account);
        customer.removeAccount(0);

        assertEquals(0, customer.listAccounts().size());
    }

    @Test
    public void testRemoveAccountDoesNotExist() {
        Customer customer = new Customer(1);

        boolean result = customer.removeAccount(0);

        assertFalse(result);
    }

   @Test
    public void testViewAllAccountBalances() {
        Customer customer = new Customer(1);
        BankAccount account1 = new BankAccount();
        BankAccount account2 = new BankAccount();

        account1.deposit(100);
        account2.deposit(200);

        customer.addAccount(account1);
        customer.addAccount(account2);

        assertEquals(200, customer.listAccounts().get(1).getBalance(), 0.01);
    }

    @Test
    public void testViewMultipleAccounts() {
        Customer customer = new Customer(1);
        BankAccount account1 = new BankAccount();
        BankAccount account2 = new BankAccount();

        account1.deposit(100);
        account2.deposit(200);

        customer.addAccount(account1);
        customer.addAccount(account2);

        assertEquals(2, customer.listAccounts().size());
    }

    @Test
    public void testViewNoAccounts() {
        Customer customer = new Customer(1);

        assertTrue(customer.listAccounts().isEmpty());
    }

    @Test 
    public void testGetTotalBalanceNoAccounts(){
        Customer customer = new Customer(1);
        assertEquals(customer.getTotalBalance(), 0);
    }

    @Test 
    public void testGetTotalBalanceOneAccount(){
        Customer customer = new Customer(1);
        BankAccount account1 = new BankAccount();
        account1.deposit(50);
        customer.addAccount(account1);

        assertEquals(customer.getTotalBalance(), 50);
    }

    @Test
    public void testGetTotalBalanceMultipleAccounts(){
        Customer customer = new Customer(1);
        BankAccount account1 = new BankAccount();
        BankAccount account2 = new BankAccount();
        account1.deposit(50);
        account2.deposit(30);
        customer.addAccount(account1);
        customer.addAccount(account2);

        assertEquals(customer.getTotalBalance(), 80);
    }

    @Test
    public void testMergeAccounts() {
        Customer customer = new Customer(1);
        BankAccount source = new BankAccount();
        BankAccount destination = new BankAccount();

        source.deposit(100);
        destination.deposit(200);

        customer.addAccount(source);
        customer.addAccount(destination);

        customer.mergeAccounts(source, destination);

        assertEquals(300, destination.getBalance(), 0.01);
        assertEquals(1, customer.listAccounts().size());
        assertTrue(customer.listAccounts().contains(destination));
        assertFalse(customer.listAccounts().contains(source));
    }

    @Test
    public void testMergePreservesTransactionHistory() {
        Customer customer = new Customer(1);
        BankAccount source = new BankAccount();
        BankAccount destination = new BankAccount();

        source.deposit(100);
        source.withdraw(20);
        destination.deposit(50);

        customer.addAccount(source);
        customer.addAccount(destination);

        customer.mergeAccounts(source, destination);

        assertEquals(130, destination.getBalance(), 0.01);
        assertEquals(3, destination.getTransactionHistory().size());
    }

    @Test
    public void testMergeSameAccount() {
        Customer customer = new Customer(1);
        BankAccount account = new BankAccount();

        customer.addAccount(account);
        account.deposit(100);

        assertThrows(IllegalArgumentException.class,
            () -> customer.mergeAccounts(account, account));

        assertEquals(100, account.getBalance(), 0.01);
        assertEquals(1, customer.listAccounts().size());
    }

    @Test
    public void testMergeUnownedAccount() {
        Customer customer = new Customer(1);
        BankAccount owned = new BankAccount();
        BankAccount unowned = new BankAccount();

        customer.addAccount(owned);
        owned.deposit(100);
        unowned.deposit(200);

        assertThrows(IllegalArgumentException.class,
            () -> customer.mergeAccounts(unowned, owned));

        assertEquals(100, owned.getBalance(), 0.01);
        assertEquals(200, unowned.getBalance(), 0.01);
    }

    @Test
    public void testCannotCloseJointAccount() {
        Customer first = new Customer(1);
        Customer second = new Customer(2);
        BankAccount account = new BankAccount();

        first.addAccount(account);
        second.addAccount(account);

        assertFalse(first.removeAccount(0));
        assertEquals(1, first.listAccounts().size());
        assertEquals(1, second.listAccounts().size());
    }

}
