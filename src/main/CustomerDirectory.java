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

    public HashMap<String, Customer> getCustomers(){
        return customers;
    }
}
