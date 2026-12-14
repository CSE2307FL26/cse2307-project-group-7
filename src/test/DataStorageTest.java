package test;

import main.*;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DataStorageTest {

    @Test
    public void testSaveAndLoadCustomer() throws Exception {
        Path file = Files.createTempFile("bank-test", ".ser");

        try {
            CustomerDirectory directory = new CustomerDirectory();
            Customer customer = new Customer(1, "testuser", "password");

            BankAccount account = new BankAccount();
            account.deposit(100);
            account.setNickname("Emergency fund");
            customer.addAccount(account);
            directory.registerCustomer(customer);

            DataStorage.save(directory, file.toString());

            CustomerDirectory loaded = DataStorage.load(file.toString());
            Customer loadedCustomer = loaded.login("testuser", "password");

            assertEquals(1, loadedCustomer.listAccounts().size());

            BankAccount loadedAccount = loadedCustomer.listAccounts().get(0);

            assertEquals("Emergency fund", loadedAccount.getNickname());
            assertEquals(100, loadedAccount.getBalance(), 0.01);
            assertEquals(account.getAccountID(), loadedAccount.getAccountID());
            assertEquals(1, loadedAccount.getTransactionHistory().size());

            assertEquals(
                account.getTransactionHistory().get(0).getTimestamp(),
                loadedAccount.getTransactionHistory().get(0).getTimestamp()
            );

            BankAccount newAccount = new BankAccount();

            assertTrue(
                newAccount.getAccountID() > loadedAccount.getAccountID()
            );

        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    public void testLoadMissingFile() throws Exception {
        Path file = Files.createTempFile("bank-test", ".ser");
        Files.delete(file);

        CustomerDirectory directory = DataStorage.load(file.toString());

        assertTrue(directory.getCustomers().isEmpty());
    }
}
