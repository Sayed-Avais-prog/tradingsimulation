package model;

public abstract class User {
    private String id;
    private String name;
    private String password;
    private double walletBalance;

    public User(String id, String name, String password, double walletBalance) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.walletBalance = walletBalance;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getWalletBalance() {
        return walletBalance;
    }

    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    public void deposit(double amount) {
        // Ignore zero or negative deposits so the wallet cannot be reduced here.
        if (amount <= 0) {
            return;
        }
        walletBalance += amount;
    }

    public void withdraw(double amount) {
        // Ignore invalid withdrawals so the wallet never becomes negative here.
        if (amount <= 0 || amount > walletBalance) {
            return;
        }
        walletBalance -= amount;
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + " " + name + " (wallet " + String.format("%.2f", walletBalance) + ")";
    }
}
