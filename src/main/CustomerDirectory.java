package main;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class CustomerDirectory implements Serializable {

    private static final long serialVersionUID = 1L;

    private HashMap<String, Customer> customers;

    public CustomerDirectory(){
        this.customers = new HashMap<>();
    }


    public void registerCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer cannot be null."
            );
        }
    
        String username = customer.getUsername();
    
        if (username == null) {
            throw new IllegalArgumentException(
                "Username cannot be null."
            );
        }
    
        if (customers.containsKey(username)) {
            throw new IllegalArgumentException(
                "Username already taken."
            );
        }
    
        customers.put(username, customer);
    }
    

    public Customer login(String username, String password){
        Customer customer = customers.get(username);
        if(customer == null){
            throw new IllegalArgumentException("Username not found");
        }
        else if(!customer.getPassword().equals(password)){
            throw new IllegalArgumentException("Incorrect password");
        }
        else{
            return customer;
        }
    }

    public void changeUsername(Customer customer, String newUsername){
        if (newUsername == null || newUsername.isBlank()){
            throw new IllegalArgumentException("New username cannot be null or blank");
        }
        if(customers.containsKey(newUsername)){
            throw new IllegalArgumentException("Username already taken");
        }
        customers.remove(customer.getUsername());
        customer.setUsername(newUsername);
        customers.put(newUsername,customer);
    }

    public void changePassword(Customer customer, String newPassword){
        if (newPassword == null || newPassword.isBlank()){
            throw new IllegalArgumentException("New password cannot be null or blank");
        }
        if(newPassword.equals(customer.getPassword())){
            throw new IllegalArgumentException("New password cannot be the same as the old password");
        }
        customer.setPassword(newPassword);
    }

    public HashMap<String, Customer> getCustomers(){
        return customers;
    }


    public BankAccount createJointAccount(
        String firstUsername, String secondUsername) {

    if (firstUsername == null || secondUsername == null
            || firstUsername.equals(secondUsername)) {
        throw new IllegalArgumentException(
            "Two different customers are required."
        );
    }

    Customer first = customers.get(firstUsername);
    Customer second = customers.get(secondUsername);

    if (first == null || second == null) {
        throw new IllegalArgumentException(
            "Both customers must be registered."
        );
    }

    BankAccount account = new BankAccount();

    first.addAccount(account);
    second.addAccount(account);

    return account;
    }

}

