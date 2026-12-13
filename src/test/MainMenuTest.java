package test;

import main.Customer;
import main.MainMenu;

import java.util.Scanner;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MainMenuTest {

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
}
