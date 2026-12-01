package main;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    private String type;
    private double amount;
    private LocalDateTime timestamp;

    
    public Transaction(String type, double amount) {
        this(type, amount, LocalDateTime.now());
    }

    public Transaction(String type, double amount,
                    LocalDateTime timestamp) {
        if (timestamp == null) {
            throw new IllegalArgumentException(
                "Timestamp cannot be null."
            );
        }

        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
    }


    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return type + ": $" + amount + " (" + timestamp + ")";
    }

    public String getReceipt() {
        return "----- Transaction Receipt -----\n"
            + "Type: " + type + "\n"
            + "Amount: $" + amount + "\n"
            + "Date: " + timestamp + "\n"
            + "-------------------------------";
    }
}
