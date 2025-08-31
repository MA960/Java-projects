
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class NewFintrack {

    private JFrame frame;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private Map<String, JButton> navButtonsMap = new HashMap<>(); // To manage button states
    private JButton currentlyActiveButton = null;
    private SearchScreenPanel searchScreenPanel; // Instance of SearchScreenPanel

    // Define colors
    private static final Color SIDEBAR_BG = new Color(0x2C, 0x3E, 0x50); // Dark blue-grey
    private static final Color PRIMARY = new Color(0x3D, 0xA9, 0xFC); // Bright blue
    private static final Color ACCENT = new Color(0xFF, 0xB7, 0x2B); // Orange/Yellow
    private static final Color SIDEBAR_ACTIVE = new Color(0x34, 0x98, 0xDB); // Lighter blue for active button bg
    private static final Color SIDEBAR_HOVER = new Color(0x34, 0x49, 0x5E); // Slightly lighter for hover
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color TABLE_HEADER_BG = new Color(0xEC, 0xF0, 0xF1); // Light grey
    private static final Color TABLE_GRID_COLOR = new Color(0xBD, 0xC3, 0xC7); // Grey
    private static final Color GREEN_COLOR = new Color(0x2E, 0xCC, 0x71); // Green
    private static final Color RED_COLOR = new Color(0xE7, 0x4C, 0x3C); // Red

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Couldn't set system look and feel.");
            }
            new NewFintrack().createAndShowGUI();
        });
    }

    private void createAndShowGUI() {
        frame = new JFrame("Fintrack - Investment Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1000, 700));
        frame.setLocationRelativeTo(null);

        // --- Main Content Panel with CardLayout ---
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(PANEL_BG);

        // --- Navigation Bar ---
        JPanel navigationBar = createNavigationBar();

        // --- Add components to the frame ---
        frame.setLayout(new BorderLayout());
        frame.add(navigationBar, BorderLayout.WEST);
        frame.add(mainContentPanel, BorderLayout.CENTER);

        // --- Create and Add Screens ---
        searchScreenPanel = new SearchScreenPanel(); // Instantiate SearchScreenPanel
        addScreen(new HomeScreenPanel(), "Home");
        addScreen(searchScreenPanel, "Search"); // Add the actual SearchScreenPanel
        addScreen(new CommoditiesScreenPanel(), "Commodities");
        addScreen(new StockIndexScreenPanel(), "Stock Index");
        addScreen(new ForeignExchangeScreenPanel(), "Foreign Exchange");
        addScreen(new PortfolioScreenPanel(), "Portfolio");
        addScreen(new ProfitLossScreenPanel(), "Profit / Loss");
        addScreen(new HelpScreenPanel(), "Help"); // Add the Help screen

        // Show the Home screen initially and set its button as active
        cardLayout.show(mainContentPanel, "Home");
        setActiveButton(navButtonsMap.get("Home"));

        frame.pack();
        frame.setVisible(true);
    }

    // Helper to add a screen panel to the CardLayout
    private void addScreen(JPanel panel, String name) {
        mainContentPanel.add(panel, name);
    }

    // --- Method to create the Navigation Bar ---
    private JPanel createNavigationBar() {
        JPanel navPanel = new JPanel();
        navPanel.setBackground(SIDEBAR_BG);
        navPanel.setPreferredSize(new Dimension(200, 0));
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10)); // Padding

        // --- Logo and Title ---
        JLabel logoLabel = new JLabel("F", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Arial", Font.BOLD, 40));
        logoLabel.setForeground(ACCENT);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Fintrack", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        navPanel.add(logoLabel);
        navPanel.add(titleLabel);
        navPanel.add(Box.createRigidArea(new Dimension(0, 30))); // Spacer

        // --- Search Bar ---
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(SIDEBAR_BG);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5)); // Padding inside search
        JTextField searchField = new JTextField();
        searchField.setToolTipText("Enter search term (e.g., Gold, USD, S&P)");
        JButton searchButton = new JButton("Search");
        searchButton.setForeground(TEXT_COLOR);
        searchButton.setBackground(PRIMARY);
        searchButton.setBorder(new EmptyBorder(5, 10, 5, 10));
        searchButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Updated Search Action Listener
        ActionListener searchAction = e -> {
            String searchTerm = searchField.getText().trim();
            if (searchTerm.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter a search term.", "Search Error", JOptionPane.WARNING_MESSAGE);
            } else {
                // Perform the simulated search
                searchScreenPanel.setSearchingMessage(searchTerm);
                cardLayout.show(mainContentPanel, "Search");
                setActiveButton(null); // No button should be active when showing search results

                // Simulate search delay and display results
                Timer timer = new Timer(500, event -> {
                    String results = performGlobalSearch(searchTerm);
                    searchScreenPanel.displayResults(searchTerm, results);
                });
                timer.setRepeats(false);
                timer.start();
            }
        };
        searchButton.addActionListener(searchAction);
        searchField.addActionListener(searchAction); // Allow searching by pressing Enter

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, searchField.getPreferredSize().height + 10));
        navPanel.add(searchPanel);
        navPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacer

        // --- Navigation Buttons ---
        String[] navButtonLabels = {"Home", "Commodities", "Stock Index", "Foreign Exchange", "Portfolio", "Profit / Loss"};
        for (String label : navButtonLabels) {
            JButton button = createNavButton(label);
            navPanel.add(button);
            navPanel.add(Box.createRigidArea(new Dimension(0, 8))); // Spacer between buttons
            navButtonsMap.put(label, button); // Store button for state management
        }

        navPanel.add(Box.createVerticalGlue()); // Pushes help to the bottom

        // --- Help Button ---
        JButton helpButton = createNavButton("Help");
        navPanel.add(helpButton);
        navButtonsMap.put("Help", helpButton); // Add help button to map

        return navPanel;
    }

    // --- Simulated Global Search Method ---
    private String performGlobalSearch(String searchTerm) {
        StringBuilder results = new StringBuilder();
        String lowerSearchTerm = searchTerm.toLowerCase();
        boolean foundAny = false;

        // Simulate searching hardcoded data from various panels
        // 1. Home Screen - Market Changes Data
        Object[][] marketData = {
            {"USD/EUR", 0.92, 0.93}, {"GBP/USD", 1.27, 1.26}, {"USD/JPY", 157.05, 157.10},
            {"USD/CNY", 7.25, 7.24}, {"USD/INR", 83.10, 83.15}, {"USD/RUB", 90.50, 91.00},
            {"Gold (XAU/USD)", 2350.50, 2355.80}, {"Silver (XAG/USD)", 30.80, 31.10},
            {"Platinum (XPT/USD)", 1050.00, 1045.50}
        };
        StringBuilder marketResults = new StringBuilder();
        boolean foundInMarket = false;
        for (Object[] row : marketData) {
            if (row[0].toString().toLowerCase().contains(lowerSearchTerm)) {
                marketResults.append(String.format("  %s: Old Price %.2f, New Price %.2f\n", row[0], row[1], row[2]));
                foundInMarket = true;
                foundAny = true;
            }
        }
        if (foundInMarket) {
            results.append("--- Home Screen: Market Changes ---\n").append(marketResults);
        }

        // 2. Home Screen - Invested Assets Data
        Object[][] investedData = {
            {"Gold", 2100.00, 2355.80, 12.18}, {"USD/JPY", 150.00, 157.10, 4.73},
            {"Silver", 25.00, 31.10, 24.40}, {"EUR/USD", 1.08, 1.075, -0.46}
        };
        StringBuilder investedResults = new StringBuilder();
        boolean foundInInvested = false;
        for (Object[] row : investedData) {
            if (row[0].toString().toLowerCase().contains(lowerSearchTerm)) {
                investedResults.append(String.format("  %s: Buying Price %.2f, Current Price %.2f, Change %.2f%%\n", row[0], row[1], row[2], row[3]));
                foundInInvested = true;
                foundAny = true;
            }
        }
        if (foundInInvested) {
            results.append("\n--- Home Screen: Invested Assets ---\n").append(investedResults);
        }

        // 3. Commodities Screen Data (Example)
        String[] commodities = {"Gold", "Silver", "Platinum"};
        StringBuilder commodityResults = new StringBuilder();
        boolean foundInCommodities = false;
        for (String commodity : commodities) {
            if (commodity.toLowerCase().contains(lowerSearchTerm)) {
                commodityResults.append(String.format("  Found commodity: %s (Details available on Commodities screen)\n", commodity));
                foundInCommodities = true;
                foundAny = true;
            }
        }
        if (foundInCommodities) {
            results.append("\n--- Commodities Screen ---\n").append(commodityResults);
        }

        // 4. Foreign Exchange Screen Data (Example)
        String[] currencies = {"USD", "EUR", "GBP", "JPY", "CNY", "INR", "RUB"};
        StringBuilder forexResults = new StringBuilder();
        boolean foundInForex = false;
        for (String currency : currencies) {
            if (currency.toLowerCase().contains(lowerSearchTerm)) {
                forexResults.append(String.format("  Found currency: %s (Details available on Foreign Exchange screen)\n", currency));
                foundInForex = true;
                foundAny = true;
            }
        }
        if (foundInForex) {
            results.append("\n--- Foreign Exchange Screen ---\n").append(forexResults);
        }

        // 5. Stock Index Screen Data (Example)
        String[] indices = {"S&P 500", "NASDAQ", "FTSE 100", "DAX", "Nikkei 225"};
        StringBuilder stockResults = new StringBuilder();
        boolean foundInStocks = false;
        for (String index : indices) {
            if (index.toLowerCase().contains(lowerSearchTerm)) {
                stockResults.append(String.format("  Found index: %s (Details available on Stock Index screen)\n", index));
                foundInStocks = true;
                foundAny = true;
            }
        }
        if (foundInStocks) {
            results.append("\n--- Stock Index Screen ---\n").append(stockResults);
        }

        // Check if any results were found overall
        if (!foundAny) {
            return "No matches found for '" + searchTerm + "'."; // Return message if no matches anywhere
        }

        return results.toString();
    }

    // Helper method to create styled navigation buttons
    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(TEXT_COLOR);
        button.setBackground(SIDEBAR_BG); // Default background
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true); // Needed for background color to show
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15)); // Padding within button
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height + 5));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Action Listener to switch cards
        button.addActionListener(e -> {
            cardLayout.show(mainContentPanel, text); // Show panel with the same name as button text
            setActiveButton(button);
        });

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button != currentlyActiveButton) {
                    button.setBackground(SIDEBAR_HOVER);
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button != currentlyActiveButton) {
                    button.setBackground(SIDEBAR_BG);
                }
            }
        });

        return button;
    }

    // Method to set the active button style
    private void setActiveButton(JButton activeButton) {
        // Reset the previously active button
        if (currentlyActiveButton != null) {
            currentlyActiveButton.setBackground(SIDEBAR_BG);
            currentlyActiveButton.setForeground(TEXT_COLOR);
            currentlyActiveButton.setFont(currentlyActiveButton.getFont().deriveFont(Font.PLAIN));
        }

        // Set the new active button
        currentlyActiveButton = activeButton;
        if (currentlyActiveButton != null) {
            currentlyActiveButton.setBackground(SIDEBAR_ACTIVE);
            currentlyActiveButton.setForeground(TEXT_COLOR);
            currentlyActiveButton.setFont(currentlyActiveButton.getFont().deriveFont(Font.BOLD));
        }
    }
}
