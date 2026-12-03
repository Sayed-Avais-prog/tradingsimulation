import gui.LoginFrame;
import model.Admin;
import model.FileManager;
import model.Market;
import model.Stock;
import model.Trader;
import model.UserRegistry;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Entry point of BullRun. It creates the demo accounts and the market,
 * then opens the login window.
 * (The old console demo is kept in ConsoleDemo.java.)
 */
public class App {
    public static void main(String[] args) {
        final UserRegistry registry = new UserRegistry();
        Trader trader = new Trader("trader1", "Nabha", "pass123", Trader.STARTING_BALANCE);
        registry.addUser(trader);
        registry.addUser(new Admin("admin", "Boss", "admin123"));

        // Restore each saved trader account and its wallet, holdings, and history.
        try {
            FileManager.load(trader, FileManager.fileNameFor(trader));
            ArrayList<Trader> registeredTraders = registry.loadRegisteredTraders();
            for (Trader registeredTrader : registeredTraders) {
                FileManager.load(registeredTrader, FileManager.fileNameFor(registeredTrader));
            }
        } catch (IOException e) {
            // Stop here, so that the saved file is not overwritten by an empty account.
            JOptionPane.showMessageDialog(null,
                    e.getMessage() + "\nFix or delete the file, then start again.");
            return;
        }

        // Global stocks, with prices in US dollars
        final Market market = new Market();
        market.addStock(new Stock("AAPL", 190));
        market.addStock(new Stock("MSFT", 410));
        market.addStock(new Stock("GOOGL", 175));
        market.addStock(new Stock("AMZN", 185));
        market.addStock(new Stock("TSLA", 240));
        market.addStock(new Stock("NVDA", 130));

        // Swing windows should be created on the event dispatch thread.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame(registry, market).setVisible(true);
            }
        });
    }
}
