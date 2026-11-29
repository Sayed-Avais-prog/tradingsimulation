package model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Saves a trader's wallet, holdings and trade history to a text file,
 * and loads them back when the program starts again.
 *
 * Each line of the file is one record, with the parts separated by commas:
 *   WALLET,8000.0
 *   HOLDING,AAPL,5,190.0            (symbol, quantity, average buy price)
 *   TRADE,BUY,AAPL,5,190.0,2026-11-30T10:15:30
 */
public class FileManager {

    /** Each trader has their own file, for example "trader1-data.txt". */
    public static String fileNameFor(Trader trader) {
        return trader.getId() + "-data.txt";
    }

    /** Writes everything about the trader to the file (replacing what was there). */
    public static void save(Trader trader, String fileName) throws IOException {
        PrintWriter writer = new PrintWriter(fileName);
        try {
            writer.println("WALLET," + trader.getWalletBalance());
            for (Holding holding : trader.getHoldings()) {
                writer.println("HOLDING," + holding.getSymbol() + "," + holding.getQuantity()
                        + "," + holding.getAverageBuyPrice());
            }
            for (Transaction transaction : trader.getHistory()) {
                writer.println("TRADE," + transaction.getType() + "," + transaction.getSymbol()
                        + "," + transaction.getQuantity() + "," + transaction.getPrice()
                        + "," + transaction.getTimestamp());
            }
            // PrintWriter does not throw when writing fails, so we have to ask it
            if (writer.checkError()) {
                throw new IOException("Could not write to " + fileName);
            }
        } finally {
            writer.close();
        }
    }

    /**
     * Reads the file back into the trader. If there is no file yet (first run),
     * the trader is left as it is. If the file is damaged, an IOException is
     * thrown and the trader is not changed.
     */
    public static void load(Trader trader, String fileName) throws IOException {
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }

        // Read into temporary variables first, so a bad line cannot leave half-loaded data
        double wallet = trader.getWalletBalance();
        ArrayList<Holding> holdings = new ArrayList<>();
        ArrayList<Transaction> history = new ArrayList<>();

        BufferedReader reader = new BufferedReader(new FileReader(file));
        try {
            String line = reader.readLine();
            while (line != null) {
                String[] parts = line.split(",");
                if (parts[0].equals("WALLET")) {
                    wallet = Double.parseDouble(parts[1]);
                } else if (parts[0].equals("HOLDING")) {
                    holdings.add(new Holding(parts[1], Integer.parseInt(parts[2]),
                            Double.parseDouble(parts[3])));
                } else if (parts[0].equals("TRADE")) {
                    history.add(new Transaction(parts[1], parts[2], Integer.parseInt(parts[3]),
                            Double.parseDouble(parts[4]), LocalDateTime.parse(parts[5])));
                } else {
                    throw new IOException("Unknown line in " + fileName + ": " + line);
                }
                line = reader.readLine();
            }
        } catch (RuntimeException e) {
            // a missing part or a bad number or date
            throw new IOException("The file " + fileName + " is damaged.");
        } finally {
            reader.close();
        }

        // Everything was read correctly, so now update the trader
        trader.withdraw(trader.getWalletBalance());
        trader.deposit(wallet);
        trader.getHoldings().clear();
        trader.getHoldings().addAll(holdings);
        trader.getHistory().clear();
        trader.getHistory().addAll(history);
    }
}
