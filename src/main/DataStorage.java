package main;

import java.io.*;

public class DataStorage {

    public static void save(CustomerDirectory directory, String filename)
            throws IOException {

        try (ObjectOutputStream output =
                new ObjectOutputStream(new FileOutputStream(filename))) {
            output.writeObject(directory);
        }
    }

    public static CustomerDirectory load(String filename)
            throws IOException, ClassNotFoundException {

        File file = new File(filename);

        if (!file.exists()) {
            return new CustomerDirectory();
        }

        try (ObjectInputStream input =
                new ObjectInputStream(new FileInputStream(file))) {

            CustomerDirectory directory =
                (CustomerDirectory) input.readObject();

            restoreAccountInformation(directory);
            return directory;
        }
    }

    private static void restoreAccountInformation(
            CustomerDirectory directory) {

        for (Customer customer : directory.getCustomers().values()) {
            for (BankAccount account : customer.listAccounts()) {
                BankAccount.updateNextAccountID(account.getAccountID());

                if (!account.hasOwner(customer.getCustomerID())) {
                    account.addOwner(customer.getCustomerID());
                }
            }
        }
    }
}
