package gui;

import exceptions.UserNotFoundException;
import exceptions.WrongPasswordException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Market;
import model.User;
import model.UserRegistry;

/**
 * The login window supports signing in and creating a trader account.
 */
public class LoginFrame extends JFrame {
    private UserRegistry registry;
    private Market market;

    private JTextField idField;
    private JPasswordField passwordField;
    private JLabel messageLabel;

    public LoginFrame(UserRegistry registry, Market market) {
        this.registry = registry;
        this.market = market;
        buildScreen();
    }

    // Creates all the components and adds them to the window.
    private void buildScreen() {
        setTitle("BullRun - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Top: the title
        JLabel title = new JLabel("BullRun", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        add(title, BorderLayout.NORTH);

        // Middle: labels and text fields in a 2-column grid
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        idField = new JTextField();
        passwordField = new JPasswordField();
        form.add(new JLabel("User ID:"));
        form.add(idField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        add(form, BorderLayout.CENTER);

        // Bottom: login, account creation, and the message label
        JPanel bottom = new JPanel(new GridLayout(3, 1, 5, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 30, 15, 30));
        JButton loginButton = new JButton("Login");
        JButton createAccountButton = new JButton("Create Account");
        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);
        bottom.add(loginButton);
        bottom.add(createAccountButton);
        bottom.add(messageLabel);
        add(bottom, BorderLayout.SOUTH);

        // Event handling: both the button and the Enter key run the same code.
        ActionListener loginAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        };
        loginButton.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);
        idField.addActionListener(loginAction);
        createAccountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createAccount();
            }
        });

        setSize(380, 315);
        setLocationRelativeTo(null);    // centre on screen
    }

    // Collects new trader details and asks the registry to validate and save them.
    private void createAccount() {
        JTextField newIdField = new JTextField();
        JTextField nameField = new JTextField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("User ID:"));
        form.add(newIdField);
        form.add(new JLabel("Your name:"));
        form.add(nameField);
        form.add(new JLabel("Password (8+ characters):"));
        form.add(newPasswordField);
        form.add(new JLabel("Confirm password:"));
        form.add(confirmPasswordField);

        int result = javax.swing.JOptionPane.showConfirmDialog(this, form,
                "Create Trader Account", javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String password = new String(newPasswordField.getPassword());
        String confirmation = new String(confirmPasswordField.getPassword());
        if (!password.equals(confirmation)) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("The passwords do not match.");
            return;
        }

        try {
            String id = newIdField.getText().trim();
            registry.registerTrader(id, nameField.getText(), password);
            idField.setText(id);
            passwordField.setText("");
            messageLabel.setForeground(new Color(0, 128, 0));
            messageLabel.setText("Account created. Log in with your new details.");
        } catch (IllegalArgumentException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(e.getMessage());
        } catch (IOException e) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Could not save account: " + e.getMessage());
        }
    }

    // Reads the fields, asks the registry to check them, and reacts to the result.
    private void attemptLogin() {
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (id.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter both ID and password.");
            return;
        }

        try {
            User user = registry.login(id, password);
            new MainFrame(user, market, registry).setVisible(true);
            dispose();                                  // close the login window
        } catch (UserNotFoundException e) {
            messageLabel.setText(e.getMessage());
        } catch (WrongPasswordException e) {
            messageLabel.setText(e.getMessage());
            passwordField.setText("");
        }
    }
}
