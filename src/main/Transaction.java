
package main;

import java.time.LocalDateTime;

public class Transaction {

    private String type;
    private double amount;
    private LocalDateTime timestamp;

    public Transaction(String type, double amount) {
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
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
