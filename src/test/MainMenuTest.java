
package test;

import main.Customer;
import main.CustomerDirectory;
import main.MainMenu;

import java.util.Scanner;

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
}
