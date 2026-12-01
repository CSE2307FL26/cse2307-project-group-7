package test;

import main.*;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LogoutTest {

    @Test
    public void testLogout() {
        Customer customer = new Customer(1);
        Scanner input = new Scanner("0");

        MainMenu menu = new MainMenu(customer, input);

        assertTrue(menu.run());
    }

    @Test
    public void testExit() {
        Customer customer = new Customer(1);
        Scanner input = new Scanner("2");

        MainMenu menu = new MainMenu(customer, input);

        assertFalse(menu.run());
    }

    @Test
    public void testLoginAfterLogout() {
        CustomerDirectory directory = new CustomerDirectory();

        Customer customer1 = new Customer(1, "user1", "pass1");
        Customer customer2 = new Customer(2, "user2", "pass2");

        directory.registerCustomer(customer1);
        directory.registerCustomer(customer2);

        Scanner input = new Scanner(
            "1 user1 pass1 0 1 user2 pass2 2"
        );

        LoginMenu loginMenu = new LoginMenu(directory, input);

        assertEquals(customer1, loginMenu.run());

        MainMenu firstMenu = new MainMenu(customer1, input);
        assertTrue(firstMenu.run());

        assertEquals(customer2, loginMenu.run());

        MainMenu secondMenu = new MainMenu(customer2, input);
        assertFalse(secondMenu.run());
    }
}
