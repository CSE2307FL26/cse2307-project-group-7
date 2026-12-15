package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import main.Customer;
import main.BankAccount;
import main.CustomerDirectory;


public class CustomerDirectoryTest {

    @Test
    public void testRegisterCustomerValidUsername(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer = new Customer(1, "testuser", "testPassword");
        directory.registerCustomer(customer);
        assertTrue(directory.getCustomers().containsKey(customer.getUsername()));
    }

    @Test
    public void testRegisterCustomerDuplicateUsername(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer1 = new Customer(1, "testuser", "testPassword1");
        Customer customer2 = new Customer(2, "testuser", "testPassword2");
        directory.registerCustomer(customer1);
        try {
            directory.registerCustomer(customer2);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testValidLogin(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer1 = new Customer(1, "testuser", "testPassword1");
        String username = customer1.getUsername();
        String password = customer1.getPassword();
        directory.registerCustomer(customer1);
        assertEquals(directory.login(username,password), customer1);
    }

    @Test
    public void testInvalidLoginWrongUsername(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer1 = new Customer(1, "testuser", "testPassword1");
        String password = customer1.getPassword();
        directory.registerCustomer(customer1);
        try {
            directory.login("hello",password);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testInvalidLoginWrongPassword(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer1 = new Customer(1, "testuser", "testPassword1");
        String username = customer1.getUsername();
        directory.registerCustomer(customer1);
        try {
            directory.login(username,"hello");
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }


    @Test
    public void testRegisterNullCustomer() {
        CustomerDirectory directory = new CustomerDirectory();

        assertThrows(IllegalArgumentException.class,
            () -> directory.registerCustomer(null));
    }

    @Test
    public void testRegisterDuplicateUsername() {
        CustomerDirectory directory = new CustomerDirectory();

        Customer first = new Customer(1, "user1", "password1");
        Customer second = new Customer(2, "user1", "password2");

        directory.registerCustomer(first);

        assertThrows(IllegalArgumentException.class,
            () -> directory.registerCustomer(second));
    }

    @Test
    public void testRegisterCustomer() {
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer = new Customer(1, "user1", "password1");

        directory.registerCustomer(customer);

        assertSame(customer, directory.getCustomers().get("user1"));
    }
    @Test
    public void testChangeUserNameTaken(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer firstCustomer = new Customer(1, "user1", "password1");
        Customer secondCustomer = new Customer(2, "user2", "password2");

        directory.registerCustomer(firstCustomer);
        directory.registerCustomer(secondCustomer);

        try {
            directory.changeUsername(secondCustomer, "user1");
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testChangeUserNameValid(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer firstCustomer = new Customer(1, "user1", "password1");

        directory.registerCustomer(firstCustomer);
        directory.changeUsername(firstCustomer, "newName");
        assertTrue(directory.getCustomers().containsKey("newName"));
        assertEquals(firstCustomer.getUsername(), "newName");
        assertFalse(directory.getCustomers().containsKey("user1"));
    }

    @Test
    public void testChangePasswordValid(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer1 = new Customer(1, "user1", "oldPassword");

        directory.registerCustomer(customer1);
        directory.changePassword(customer1, "newPassword");
        assertEquals("newPassword",customer1.getPassword());
    }

    @Test
    public void testChangePasswordSame(){
        CustomerDirectory directory = new CustomerDirectory();
        Customer customer1 = new Customer(1, "user1", "oldPassword");

        directory.registerCustomer(customer1);        try {
            directory.changePassword(customer1, "oldPassword");
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }

    }

    @Test
    public void testCreateJointAccount() {
        CustomerDirectory directory = new CustomerDirectory();

        Customer first = new Customer(1, "first", "pass1");
        Customer second = new Customer(2, "second", "pass2");

        directory.registerCustomer(first);
        directory.registerCustomer(second);

        BankAccount joint =
            directory.createJointAccount("first", "second");

        assertSame(joint, first.listAccounts().get(0));
        assertSame(joint, second.listAccounts().get(0));

        assertTrue(joint.isJointAccount());
        assertTrue(joint.hasOwner(first.getCustomerID()));
        assertTrue(joint.hasOwner(second.getCustomerID()));
    }

    @Test
    public void testJointAccountSharedBalance() {
        CustomerDirectory directory = new CustomerDirectory();

        Customer first = new Customer(1, "first", "pass1");
        Customer second = new Customer(2, "second", "pass2");

        directory.registerCustomer(first);
        directory.registerCustomer(second);

        BankAccount joint =
            directory.createJointAccount("first", "second");

        first.listAccounts().get(0).deposit(200);
        second.listAccounts().get(0).withdraw(50);

        assertEquals(150, joint.getBalance(), 0.01);
        assertEquals(2, joint.getTransactionHistory().size());
    }

    @Test
    public void testJointAccountRejectsSameCustomer() {
        CustomerDirectory directory = new CustomerDirectory();

        directory.registerCustomer(
            new Customer(1, "first", "pass1")
        );

        assertThrows(IllegalArgumentException.class,
            () -> directory.createJointAccount("first", "first"));
    }

    @Test
    public void testJointAccountRejectsUnknownCustomer() {
        CustomerDirectory directory = new CustomerDirectory();

        directory.registerCustomer(
            new Customer(1, "first", "pass1")
        );

        assertThrows(IllegalArgumentException.class,
            () -> directory.createJointAccount("first", "missing"));
    }

    @Test
    public void testNextCustomerIDWithNonconsecutiveIDs() {
        CustomerDirectory directory = new CustomerDirectory();

        directory.registerCustomer(new Customer(1, "alice", "pass1"));
        directory.registerCustomer(new Customer(4, "bob", "pass2"));
        directory.registerCustomer(new Customer(2, "charlie", "pass3"));

        assertEquals(5, directory.getNextCustomerID());
    }


    @Test
    public void testNextCustomerIDForEmptyDirectory() {
        CustomerDirectory directory = new CustomerDirectory();

        assertEquals(1, directory.getNextCustomerID());
    }


}