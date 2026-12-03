package gui;

import model.Admin;
import model.Market;
import model.MarketListener;
import model.Stock;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * The Admin tab, shown to admins only.
 *
 * Left: a table of the listed stocks.
 * Right: a form to add a new stock, and a button to remove the selected one.
 *
 * The adding and removing is done by the Admin class. This panel reads the
 * input, checks it, and shows a message.
 */
public class AdminPanel extends JPanel implements MarketListener {
    private Admin admin;
    private Market market;

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField symbolField;
    private JTextField priceField;
    private JLabel messageLabel;

    public AdminPanel(Admin admin, Market market) {
        this.admin = admin;
        this.market = market;
        buildScreen();
        refreshTable();
        market.addListener(this);
    }

    // Creates the stock table (left) and the forms (right).
    private void buildScreen() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Symbol", "Price ($)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Manage stocks"));
        symbolField = new JTextField();
        priceField = new JTextField();
        messageLabel = new JLabel(" ");

        JButton addButton = new JButton("Add stock");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addStock();
            }
        });
        JButton removeButton = new JButton("Remove selected stock");
        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeStock();
            }
        });
        JButton updateButton = new JButton("Update price");

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateStockPrice();
            }
        });

        form.add(new JLabel("Symbol (letters only):"));
        form.add(symbolField);
        form.add(new JLabel("Price ($) for add/update:"));
        form.add(priceField);
        form.add(addButton);
        form.add(updateButton);
        form.add(removeButton);
        form.add(messageLabel);

        JPanel right = new JPanel(new BorderLayout());
        right.add(form, BorderLayout.NORTH);
        right.setPreferredSize(new Dimension(320, 100));
        add(right, BorderLayout.EAST);
    }

    // Called when "Add stock" is pressed.
    private void addStock() {
        String symbol = symbolField.getText().trim().toUpperCase();
        // only letters, so a symbol can never break the saved data file (which uses commas)
        if (!symbol.matches("[A-Z]{1,10}")) {
            showMessage("Enter a symbol of 1 to 10 letters.", Color.RED);
            return;
        }
        if (market.findStock(symbol) != null) {
            showMessage(symbol + " is already listed.", Color.RED);
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException e) {
            showMessage("The price must be a number.", Color.RED);
            return;
        }
        if (!(price >= 1 && price <= 1000000)) {
            showMessage("The price must be between 1 and 1,000,000.", Color.RED);
            return;
        }

        admin.addStock(market.getStocks(), new Stock(symbol, price));
        symbolField.setText("");
        priceField.setText("");
        refreshTable();
        showMessage("Added " + symbol + ".", new Color(0, 130, 0));
    }

    private void updateStockPrice() {

        int row = table.getSelectedRow();

        if (row < 0) {
            showMessage("Select a stock first.", Color.RED);
            return;
        }

        String symbol = String.valueOf(
            tableModel.getValueAt(row, 0)
        );

        Stock stock = market.findStock(symbol);

        if (stock == null) {
            showMessage("Stock not found.", Color.RED);
            return;
        }

        double newPrice;

        try {
            newPrice = Double.parseDouble(
                priceField.getText().trim()
            );
        } catch (NumberFormatException e) {
            showMessage("Enter a valid number.", Color.RED);
            return;
        }

        if (!(newPrice >= 1 && newPrice <= 1000000)) {
            showMessage(
                "Price must be between 1 and 1,000,000.",
                Color.RED
            );
            return;
        }

        admin.updatePrice(stock, newPrice);

        refreshTable();

        showMessage(
            "Updated " + symbol + " to $" +
            String.format("%.2f", newPrice) + ".",
            new Color(0, 130, 0)
        );
    }

    // Called when "Remove selected stock" is pressed.
    private void removeStock() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showMessage("Select a stock in the table first.", Color.RED);
            return;
        }
        String symbol = String.valueOf(tableModel.getValueAt(row, 0));
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to remove " + symbol + "?",
            "Confirm stock removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            showMessage("Removal cancelled.", Color.DARK_GRAY);
            return;
        }

        admin.removeStock(market.getStocks(), symbol);
        refreshTable();
        showMessage("Removed " + symbol + ".", new Color(0, 130, 0));
    }

    private void showMessage(String text, Color color) {
        messageLabel.setForeground(color);
        messageLabel.setText(text);
    }

    // Rebuilds the table and keeps the same stock selected.
    private void refreshTable() {
        String selected = null;
        if (table.getSelectedRow() >= 0) {
            selected = String.valueOf(tableModel.getValueAt(table.getSelectedRow(), 0));
        }
        tableModel.setRowCount(0);
        for (Stock stock : market.getStocks()) {
            tableModel.addRow(new Object[] {stock.getSymbol(), String.format("%,.2f", stock.getPrice())});
            if (stock.getSymbol().equals(selected)) {
                int last = tableModel.getRowCount() - 1;
                table.setRowSelectionInterval(last, last);
            }
        }
    }

    // Called by the Market after every price update.
    @Override
    public void onPricesChanged() {
        refreshTable();
    }
}
