package model;

public abstract class User {
    private String id;
    private String name;
    private PasswordCredential passwordCredential;
    private double walletBalance;

    public User(String id, String name, String password, double walletBalance) {
        this(id, name, PasswordCredential.create(password), walletBalance);
    }

    protected User(String id, String name, PasswordCredential passwordCredential, double walletBalance) {
        this.id = id;
        this.name = name;
        this.passwordCredential = passwordCredential;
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
        return passwordCredential.matches(attempt);
    }

    String getPasswordSalt() {
        return passwordCredential.getSalt();
    }

    String getPasswordHash() {
        return passwordCredential.getHash();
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
