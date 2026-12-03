package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.Market;
import model.MarketListener;
import model.Trader;
import model.User;

/** Read-only account profile and account overview. */
public class ProfilePanel extends JPanel implements MarketListener {
    private final User user;
    private final Market market;
    private JLabel walletValue;
    private JLabel activityValue;
    private JLabel secondaryValue;

    public ProfilePanel(User user, Market market) {
        this.user = user;
        this.market = market;
        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));

        JLabel heading = new JLabel("Your profile");
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setForeground(UITheme.TEXT);
        add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        JPanel identity = UITheme.surface();
        identity.setLayout(new BorderLayout(18, 0));
        String initials = user.getName().trim().isEmpty()
                ? "?" : user.getName().trim().substring(0, 1).toUpperCase();
        JLabel avatar = new JLabel(initials, SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(232, 241, 255));
        avatar.setForeground(UITheme.ACCENT);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 28));
        avatar.setPreferredSize(new java.awt.Dimension(68, 68));
        identity.add(avatar, BorderLayout.WEST);

        JPanel identityText = new JPanel(new GridLayout(0, 1, 0, 6));
        identityText.setOpaque(false);
        JLabel name = new JLabel(user.getName());
        name.setFont(new Font("SansSerif", Font.BOLD, 21));
        name.setForeground(UITheme.TEXT);
        JLabel role = new JLabel(user.getRole() + " account");
        role.setFont(new Font("SansSerif", Font.PLAIN, 14));
        role.setForeground(UITheme.MUTED);
        identityText.add(name);
        identityText.add(role);
        identity.add(identityText, BorderLayout.CENTER);
        content.add(identity, BorderLayout.NORTH);

        JPanel details = UITheme.surface();
        details.setLayout(new GridLayout(0, 2, 18, 14));
        details.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int columns = getWidth() < 560 ? 1 : 2;
                details.setLayout(new GridLayout(0, columns, 18, 14));
                details.revalidate();
            }
        });
        addDetail(details, "USER ID", user.getId());
        addDetail(details, "ACCOUNT TYPE", user.getRole());
        walletValue = addDetail(details, "WALLET BALANCE", "");
        if (user instanceof Trader) {
            activityValue = addDetail(details, "OPEN POSITIONS", "");
            secondaryValue = addDetail(details, "COMPLETED TRADES", "");
        } else {
            activityValue = addDetail(details, "LISTED STOCKS", "");
            secondaryValue = addDetail(details, "ACCOUNT ACCESS", "Administrator");
        }
        content.add(details, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
        refresh();
    }

    private JLabel addDetail(JPanel panel, String title, String initialValue) {
        JPanel item = new JPanel(new GridLayout(0, 1, 0, 5));
        item.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        titleLabel.setForeground(UITheme.MUTED);
        JLabel valueLabel = new JLabel(initialValue);
        valueLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        valueLabel.setForeground(UITheme.TEXT);
        item.add(titleLabel);
        item.add(valueLabel);
        panel.add(item);
        return valueLabel;
    }

    /** Refreshes balances and activity after a trade or market change. */
    @Override
    public void onPricesChanged() {
        refresh();
    }

    public void refresh() {
        walletValue.setText("$" + String.format("%,.2f", user.getWalletBalance()));
        if (user instanceof Trader) {
            Trader trader = (Trader) user;
            activityValue.setText(String.valueOf(trader.getHoldings().size()));
            secondaryValue.setText(String.valueOf(trader.getHistory().size()));
        } else {
            activityValue.setText(String.valueOf(market.getStocks().size()));
        }
    }
}