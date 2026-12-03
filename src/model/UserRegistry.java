package model;

import exceptions.UserNotFoundException;
import exceptions.WrongPasswordException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Keeps every registered user and handles the login check.
 */
public class UserRegistry {
    public static final String REGISTERED_USERS_FILE = "registered-users.txt";

    private ArrayList<User> users;
    private ArrayList<Trader> registeredTraders;

    public UserRegistry() {
        this.users = new ArrayList<>();
        this.registeredTraders = new ArrayList<>();
    }

    public void addUser(User user) {
        users.add(user);
    }

    /** Creates and saves a new trader account with the standard starting wallet. */
    public Trader registerTrader(String id, String name, String password) throws IOException {
        id = id.trim();
        name = name.trim();
        validateNewAccount(id, name, password);
        if (containsId(id)) {
            throw new IllegalArgumentException("That user ID is already in use.");
        }

        Trader trader = new Trader(id, name, password, Trader.STARTING_BALANCE);
        users.add(trader);
        registeredTraders.add(trader);
        try {
            saveRegisteredTraders();
        } catch (IOException e) {
            users.remove(trader);
            registeredTraders.remove(trader);
            throw e;
        }
        return trader;
    }

    /** Loads saved trader accounts and adds them to this registry. */
    public ArrayList<Trader> loadRegisteredTraders() throws IOException {
        File file = new File(REGISTERED_USERS_FILE);
        ArrayList<Trader> loaded = new ArrayList<>();
        if (!file.exists()) {
            return loaded;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] parts = line.split("\\t", -1);
                if (parts.length != 4) {
                    throw new IOException("Invalid account data on line " + lineNumber + ".");
                }
                try {
                    validateAccountDetails(parts[0], parts[1]);
                    if (containsId(parts[0]) || containsId(loaded, parts[0])) {
                        throw new IOException("Duplicate user ID in saved accounts: " + parts[0]);
                    }
                    PasswordCredential credential = PasswordCredential.fromStored(parts[2], parts[3]);
                    loaded.add(new Trader(parts[0], parts[1], credential, Trader.STARTING_BALANCE));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid account data on line " + lineNumber + ".", e);
                }
            }
        }

        users.addAll(loaded);
        registeredTraders.addAll(loaded);
        return loaded;
    }

    private void validateNewAccount(String id, String name, String password) {
        validateAccountDetails(id, name);
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
    }

    private void validateAccountDetails(String id, String name) {
        if (!id.matches("[A-Za-z0-9_-]{3,20}")) {
            throw new IllegalArgumentException("User ID must be 3–20 letters, numbers, _ or -.");
        }
        if (name.isEmpty() || name.length() > 60 || containsControlCharacter(name)) {
            throw new IllegalArgumentException("Enter a name up to 60 characters.");
        }
    }

    private boolean containsControlCharacter(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isISOControl(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean containsId(String id) {
        for (User user : users) {
            if (user.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsId(ArrayList<Trader> traders, String id) {
        for (Trader trader : traders) {
            if (trader.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    private void saveRegisteredTraders() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(REGISTERED_USERS_FILE))) {
            for (Trader trader : registeredTraders) {
                writer.println(trader.getId() + "\t" + trader.getName() + "\t"
                        + trader.getPasswordSalt() + "\t" + trader.getPasswordHash());
            }
            if (writer.checkError()) {
                throw new IOException("Could not save registered accounts.");
            }
        }
    }

    /**
     * Returns the user whose id and password match.
     * Throws UserNotFoundException if the id is unknown,
     * or WrongPasswordException if the password does not match.
     */
    public User login(String id, String password)
            throws UserNotFoundException, WrongPasswordException {
        for (User user : users) {
            if (user.getId().equals(id)) {
                if (!user.checkPassword(password)) {
                    throw new WrongPasswordException("Wrong password for " + id);
                }
                return user;
            }
        }
        throw new UserNotFoundException("No user found with id " + id);
    }
}
