package main;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

public class BankAccount implements Serializable {

    private static final long serialVersionUID = 1L;
    private static int nextAccountID = 1;

    private double balance;
    private ArrayList<Transaction> transactionHistory;
    private ArrayList<Integer> ownerIDs = new ArrayList<>();
    private int accountID;
    private boolean frozen = false;
    private String nickname;

    public BankAccount() {
        balance = 0;
        transactionHistory = new ArrayList<>();
        accountID = nextAccountID++;
    }

    //account ownership

    public void addOwner(int customerID) {
        if (ownerIDs == null) {
            ownerIDs = new ArrayList<>();
        }

        if (ownerIDs.contains(customerID)) {
            throw new IllegalArgumentException(
                "Customer already owns this account."
            );
        }

        ownerIDs.add(customerID);
    }

    public boolean hasOwner(int customerID) {
        return ownerIDs != null && ownerIDs.contains(customerID);
    }

    public boolean isJointAccount() {
        return ownerIDs != null && ownerIDs.size() > 1;
    }

    public static void updateNextAccountID(int accountID) {
        nextAccountID = Math.max(nextAccountID, accountID + 1);
    }

    //account transactions

    public void deposit(double amount) {
        if (frozen) {
            throw new IllegalStateException("Account is frozen.");
        }

        if (!(amount >= 0))  {
            throw new IllegalArgumentException();
        }

        balance += amount;
        transactionHistory.add(new Transaction("Deposit", amount));
    }

    public void withdraw(double amount) {
        if (frozen) {
            throw new IllegalStateException("Account is frozen.");
        }

        if (!(amount >= 0))  {
            throw new IllegalArgumentException();
        }

        balance -= amount;
        transactionHistory.add(new Transaction("Withdrawal", amount));
    }

    public void collectFee(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > balance) {
            throw new IllegalArgumentException("Invalid fee amount");
        }

        balance -= amount;
        transactionHistory.add(new Transaction("Fee", amount));
    }

    public void addInterestPayment(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Invalid interest payment amount"
            );
        }

        balance += amount;
        transactionHistory.add(new Transaction("Interest Payment", amount));
    }

    public void transfer(BankAccount target, double amount) {
        validateTransfer(target, amount);

        balance -= amount;
        target.balance += amount;

        transactionHistory.add(new Transaction("Transfer Out", amount));
        target.transactionHistory.add(new Transaction("Transfer In", amount));
    }

    //transaction filtering

    public ArrayList<Transaction> getTransactionsByType(String type) {
        if (type == null) {
            throw new IllegalArgumentException(
                "Transaction type cannot be null."
            );
        }

        ArrayList<Transaction> matches = new ArrayList<>();

        for (Transaction transaction : transactionHistory) {
            if (transaction.getType().equalsIgnoreCase(type)) {
                matches.add(transaction);
            }
        }

        return matches;
    }

    public ArrayList<Transaction> getTransactionsByDateRange(
            LocalDate start, LocalDate end) {

        if (start == null || end == null || start.isAfter(end)) {
            throw new IllegalArgumentException("Invalid date range.");
        }

        ArrayList<Transaction> matches = new ArrayList<>();

        for (Transaction transaction : transactionHistory) {
            LocalDate date = transaction.getTimestamp().toLocalDate();

            if (!date.isBefore(start) && !date.isAfter(end)) {
                matches.add(transaction);
            }
        }

        return matches;
    }

    public ArrayList<Transaction> getTransactionsByAmountRange(
            double minimum, double maximum) {

        validateAmountRange(minimum, maximum);
        ArrayList<Transaction> matches = new ArrayList<>();

        for (Transaction transaction : transactionHistory) {
            double amount = transaction.getAmount();

            if (amount >= minimum && amount <= maximum) {
                matches.add(transaction);
            }
        }

        return matches;
    }

    //account merging

    public void mergeFrom(BankAccount source) {
        if (source == null || source == this
                || source.isJointAccount() || isJointAccount()) {
            throw new IllegalArgumentException("Invalid source account.");
        }

        balance += source.balance;
        transactionHistory.addAll(source.transactionHistory);

        transactionHistory.sort(
            Comparator.comparing(Transaction::getTimestamp)
        );

        source.balance = 0;
        source.transactionHistory.clear();
    }

    //account status

    public void freezeAccount() {
        frozen = true;
    }

    public void unfreezeAccount() {
        frozen = false;
    }

    //private validation methods

    private void validateTransfer(BankAccount target, double amount) {
        if (frozen || (target != null && target.isFrozen())) {
            throw new IllegalStateException("Account is frozen.");
        }

        if (target == null || target == this) {
            throw new IllegalArgumentException();
        }

        if (amount <= 0 || !Double.isFinite(amount)
                || amount > balance) {
            throw new IllegalArgumentException();
        }
    }

    private void validateAmountRange(double minimum, double maximum) {
        if (!Double.isFinite(minimum) || !Double.isFinite(maximum)
                || minimum < 0 || minimum > maximum) {
            throw new IllegalArgumentException(
                "Use non-negative amounts with the minimum no greater than the maximum."
            );
        }
    }

    //getters/setters

    public int getAccountID() {
        return accountID;
    }

    public double getBalance() {
        return balance;
    }

    public ArrayList<Transaction> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public boolean isFrozen() {
        return frozen;
    }

    public String getNickname() {
        return nickname == null ? "" : nickname;
    }

    public void setNickname(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("Nickname cannot be blank.");
        }

        this.nickname = nickname.strip();
    }
}
