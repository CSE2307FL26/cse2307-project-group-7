package main;

import java.io.Serializable;
import java.util.ArrayList;

public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;

    private int customerID;
    private String username;
    private String password;
    private ArrayList<BankAccount> accounts;

    public Customer(int customerID) {
        this.customerID = customerID;
        this.accounts = new ArrayList<>();
    }

    public Customer(int customerID, String username, String password) {
        this.customerID = customerID;
        this.username = username;
        this.password = password;
        this.accounts = new ArrayList<>();
    }

    //account management

    public void addAccount(BankAccount account) {
        if (account == null || accounts.contains(account)) {
            throw new IllegalArgumentException(
                "Invalid or duplicate account."
            );
        }

        account.addOwner(customerID);
        accounts.add(account);
    }

    public boolean removeAccount(int accountIndex) {
        if (accountIndex < 0 || accountIndex >= accounts.size()) {
            return false;
        }

        if (accounts.get(accountIndex).isJointAccount()) {
            return false;
        }

        accounts.remove(accountIndex);
        return true;
    }

    //balance operations

    public double checkAccountBalance(BankAccount account) {
        if (!accounts.contains(account)) {
            throw new IllegalArgumentException();
        }

        return account.getBalance();
    }

    public double getTotalBalance() {
        double total = 0;

        for (BankAccount account : accounts) {
            total += account.getBalance();
        }

        return total;
    }

    //merging

    public void mergeAccounts(
            BankAccount source, BankAccount destination) {

        validateMerge(source, destination);

        destination.mergeFrom(source);
        accounts.remove(source);
    }

    //validation methods

    private void validateMerge(
            BankAccount source, BankAccount destination) {

        if (source == null || destination == null
                || source == destination) {
            throw new IllegalArgumentException("Invalid accounts.");
        }

        if (!accounts.contains(source)
                || !accounts.contains(destination)) {
            throw new IllegalArgumentException(
                "Customer must own both accounts."
            );
        }

        if (source.isJointAccount() || destination.isJointAccount()) {
            throw new IllegalArgumentException(
                "Joint accounts cannot be merged."
            );
        }
    }

    //getters/setters

    public int getCustomerID() {
        return customerID;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setUsername(String newUsername) {
        username = newUsername;
    }

    public void setPassword(String newPassword) {
        password = newPassword;
    }

    public ArrayList<BankAccount> listAccounts() {
        return new ArrayList<>(accounts);
    }
}
