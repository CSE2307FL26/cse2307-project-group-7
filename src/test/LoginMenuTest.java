
package test;

import main.Customer;
import main.CustomerDirectory;
import main.LoginMenu;
import main.MainMenu;

import java.util.Scanner;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoginMenuTest {

    @Test
    public void testLoginAfterLogout() {
        CustomerDirectory directory = new CustomerDirectory();

        Customer customer1 = new Customer(1, "user1", "pass1");
        Customer customer2 = new Customer(2, "user2", "pass2");

        directory.registerCustomer(customer1);
        directory.registerCustomer(customer2);

        Scanner input = new Scanner(
            "1 user1 pass1 0 1 user2 pass2 5"
        );

        LoginMenu loginMenu = new LoginMenu(directory, input);

        assertEquals(customer1, loginMenu.run());

        MainMenu firstMenu = new MainMenu(customer1, input, directory);
        assertTrue(firstMenu.run());

        assertEquals(customer2, loginMenu.run());

        MainMenu secondMenu = new MainMenu(customer2, input, directory);
        assertFalse(secondMenu.run());
    }
}
