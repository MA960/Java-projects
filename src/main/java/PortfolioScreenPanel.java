
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.List; // Import List

public class PortfolioScreenPanel extends JPanel implements ActionListener {

    // Define colors (consistent with other panels)
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color SECTION_BORDER_COLOR = Color.LIGHT_GRAY;
    private static final Color GREEN_COLOR = new Color(0x2E, 0xCC, 0x71);
    private static final Color RED_COLOR = new Color(0xE7, 0x4C, 0x3C);
    private static final Color TABLE_HEADER_BG = new Color(0xEC, 0xF0, 0xF1);
    private static final Color TABLE_GRID_COLOR = new Color(0xBD, 0xC3, 0xC7);

    // Dropdowns
    private JComboBox<String> categoryDropdown;
    private JComboBox<String> assetDropdown;
    private JComboBox<String> timePeriodDropdown;

    // Tables
    private JTable investedAssetsTable;
    private DefaultTableModel investedAssetsTableModel;
    private JTable interestedAssetsTable;
    private DefaultTableModel interestedAssetsTableModel;

    // Buttons
    private JButton addInvestedAssetButton;
    private JButton addInterestedAssetButton;

    // Mock data for dropdowns
    private static final String[] CATEGORIES = {"Commodities", "Foreign Exchange", "Stock Indices"};
    private static final Map<String, String[]> ASSETS_BY_CATEGORY = new HashMap<>();

    static {
        ASSETS_BY_CATEGORY.put("Commodities", new String[]{"Gold", "Silver", "Platinum"});
        ASSETS_BY_CATEGORY.put("Foreign Exchange", new String[]{"USD/EUR", "USD/JPY", "GBP/USD", "EUR/GBP", "USD/PKR"}); // Example pairs
        ASSETS_BY_CATEGORY.put("Stock Indices", new String[]{"S&P 500", "NASDAQ", "FTSE 100", "DAX", "Nikkei 225"});
    }
    private static final String[] TIME_PERIODS = {"30 days", "6 months", "1 year", "5 years"};

    // Mock data for current prices (needed for % calculation)
    private static final Map<String, Double> MOCK_CURRENT_PRICES = new HashMap<>();

    static {
        MOCK_CURRENT_PRICES.put("Gold", 2355.80);
        MOCK_CURRENT_PRICES.put("Silver", 31.10);
        MOCK_CURRENT_PRICES.put("Platinum", 1045.50);
        MOCK_CURRENT_PRICES.put("USD/EUR", 0.88);
        MOCK_CURRENT_PRICES.put("USD/JPY", 157.10);
        MOCK_CURRENT_PRICES.put("GBP/USD", 1.26);
        MOCK_CURRENT_PRICES.put("S&P 500", 5899.35);
        MOCK_CURRENT_PRICES.put("NASDAQ", 19350.0); // Example value
        // Add more as needed
    }

    public PortfolioScreenPanel() {
        super(new BorderLayout(10, 10));
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- Title Panel (North) ---
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(PANEL_BG);
        JLabel titleLabel = new JLabel("My Portfolio");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24)); // Larger font
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // --- Main Content Panel (Center) ---
        JPanel mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BoxLayout(mainContentPanel, BoxLayout.Y_AXIS)); // Stack components vertically
        mainContentPanel.setBackground(PANEL_BG);

        // --- Dropdown Panel ---
        JPanel dropdownPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5)); // Center flow with gaps
        dropdownPanel.setBackground(PANEL_BG);

        categoryDropdown = new JComboBox<>(CATEGORIES);
        assetDropdown = new JComboBox<>(); // Initially empty, populated by category selection
        timePeriodDropdown = new JComboBox<>(TIME_PERIODS);

        // Add labels for clarity
        dropdownPanel.add(new JLabel("Category:"));
        dropdownPanel.add(categoryDropdown);
        dropdownPanel.add(Box.createHorizontalStrut(10)); // Spacer
        dropdownPanel.add(new JLabel("Asset:"));
        dropdownPanel.add(assetDropdown);
        dropdownPanel.add(Box.createHorizontalStrut(10)); // Spacer
        dropdownPanel.add(new JLabel("Period:"));
        dropdownPanel.add(timePeriodDropdown);

        mainContentPanel.add(dropdownPanel);
        mainContentPanel.add(Box.createVerticalStrut(15)); // Spacer

        // --- Tables Panel ---
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 15, 0)); // Two tables side-by-side
        tablesPanel.setBackground(PANEL_BG);

        // Invested Assets Table
        JPanel investedPanel = new JPanel(new BorderLayout());
        investedPanel.setBackground(PANEL_BG);
        investedPanel.setBorder(createTitledBorder("Invested Assets"));
        String[] investedCols = {"Asset", "Buying Price", "Current Price", "%", " "}; // Renamed Old Price
        investedAssetsTableModel = createNonEditableTableModel(investedCols);
        investedAssetsTable = createStyledTable(investedAssetsTableModel);
        // Set renderers for percentage and arrow
        investedAssetsTable.getColumnModel().getColumn(3).setCellRenderer(new PercentageChangeRenderer());
        investedAssetsTable.getColumnModel().getColumn(4).setCellRenderer(new TrendArrowRenderer());
        investedAssetsTable.getColumnModel().getColumn(4).setPreferredWidth(30); // Narrow column for arrow
        investedPanel.add(new JScrollPane(investedAssetsTable), BorderLayout.CENTER);
        tablesPanel.add(investedPanel);

        // Interested Assets Table
        JPanel interestedPanel = new JPanel(new BorderLayout());
        interestedPanel.setBackground(PANEL_BG);
        interestedPanel.setBorder(createTitledBorder("Interested Assets Watchlist"));
        String[] interestedCols = {"Asset", "Old Price", "New Price", "%", "Std Dev", " "}; // Added space for arrow
        interestedAssetsTableModel = createNonEditableTableModel(interestedCols);
        interestedAssetsTable = createStyledTable(interestedAssetsTableModel);
        // Set renderers for percentage and arrow
        interestedAssetsTable.getColumnModel().getColumn(3).setCellRenderer(new PercentageChangeRenderer());
        interestedAssetsTable.getColumnModel().getColumn(5).setCellRenderer(new TrendArrowRenderer());
        interestedAssetsTable.getColumnModel().getColumn(5).setPreferredWidth(30); // Narrow column for arrow
        interestedPanel.add(new JScrollPane(interestedAssetsTable), BorderLayout.CENTER);
        tablesPanel.add(interestedPanel);

        mainContentPanel.add(tablesPanel);
        mainContentPanel.add(Box.createVerticalStrut(15)); // Spacer

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setBackground(PANEL_BG);
        addInvestedAssetButton = new JButton("Add Investment");
        addInterestedAssetButton = new JButton("Add to Watchlist");
        buttonPanel.add(addInvestedAssetButton);
        buttonPanel.add(addInterestedAssetButton);

        mainContentPanel.add(buttonPanel);

        // Add main content panel to the center
        add(mainContentPanel, BorderLayout.CENTER);

        // Add Action Listeners
        categoryDropdown.addActionListener(this);
        assetDropdown.addActionListener(this);
        timePeriodDropdown.addActionListener(this);
        addInvestedAssetButton.addActionListener(this);
        addInterestedAssetButton.addActionListener(this);

        // Initial population of asset dropdown
        updateAssetDropdown();
        // Initial table update
        updateTables();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == categoryDropdown) {
            updateAssetDropdown();
            // No need to update tables here, let asset/period selection trigger it
        } else if (source == assetDropdown || source == timePeriodDropdown) {
            // Update tables based on dropdowns (filter view, not adding data)
            // This part needs refinement - currently shows mock data based on selection
            updateTablesBasedOnDropdowns();
        } else if (source == addInvestedAssetButton) {
            showInvestmentForm();
        } else if (source == addInterestedAssetButton) {
            showInterestForm();
        }
    }

    private void showInvestmentForm() {
        InvestmentForm form = new InvestmentForm((Frame) SwingUtilities.getWindowAncestor(this));
        form.setVisible(true);

        InvestedAsset newAsset = form.getSavedAsset();
        if (newAsset != null) {
            DataManager.addInvestedAsset(newAsset);
            updateInvestedAssetsTable(); // Update the table with new data
            // Optionally, trigger update on Home screen if needed
        }
    }

    private void showInterestForm() {
        InterestForm form = new InterestForm((Frame) SwingUtilities.getWindowAncestor(this));
        form.setVisible(true);

        String assetName = form.getSavedAssetName();
        if (assetName != null && !assetName.isEmpty()) {
            DataManager.addInterestedAsset(assetName);
            updateInterestedAssetsTable(); // Update the table with new data
            // Optionally, trigger update on Home screen if needed
        }
    }

    private void updateAssetDropdown() {
        String selectedCategory = (String) categoryDropdown.getSelectedItem();
        assetDropdown.removeAllItems(); // Clear existing items
        if (selectedCategory != null) {
            String[] assets = ASSETS_BY_CATEGORY.get(selectedCategory);
            if (assets != null) {
                for (String asset : assets) {
                    assetDropdown.addItem(asset);
                }
            }
        }
        // Select first item by default if available
        if (assetDropdown.getItemCount() > 0) {
            assetDropdown.setSelectedIndex(0);
        }
        // Update tables after asset dropdown is populated/changed
        updateTablesBasedOnDropdowns();
    }

    // Renamed updateTables to clarify its purpose (filtering view based on dropdowns)
    private void updateTablesBasedOnDropdowns() {
        String selectedCategory = (String) categoryDropdown.getSelectedItem();
        String selectedAsset = (String) assetDropdown.getSelectedItem();
        String selectedPeriod = (String) timePeriodDropdown.getSelectedItem();

        System.out.println("Updating table view for: " + selectedCategory + " - " + selectedAsset + " - " + selectedPeriod);

        // This method should ideally FILTER the display of existing data
        // based on dropdowns, not add mock data.
        // For now, we will just refresh the tables from DataManager.
        updateInvestedAssetsTable();
        updateInterestedAssetsTable();
    }

    // New method to specifically update the Invested Assets table from DataManager
    private void updateInvestedAssetsTable() {
        investedAssetsTableModel.setRowCount(0); // Clear table
        List<InvestedAsset> assets = DataManager.getInvestedAssets();

        for (InvestedAsset asset : assets) {
            double currentPrice = MOCK_CURRENT_PRICES.getOrDefault(asset.name(), asset.buyingPrice()); // Use buying price if no current mock price
            double percentageChange = 0.0;
            if (asset.buyingPrice() != 0) {
                percentageChange = ((currentPrice - asset.buyingPrice()) / asset.buyingPrice()) * 100;
            }
            String trend = (percentageChange >= 0) ? "↑" : "↓";
            investedAssetsTableModel.addRow(new Object[]{
                asset.name(),
                asset.buyingPrice(),
                currentPrice,
                percentageChange,
                trend
            });
        }
    }

    // New method to specifically update the Interested Assets table from DataManager
    private void updateInterestedAssetsTable() {
        interestedAssetsTableModel.setRowCount(0); // Clear table
        List<String> assetNames = DataManager.getInterestedAssets();

        // Mock data for interested assets table (replace with real logic)
        Map<String, Object[]> mockInterestedData = new HashMap<>();
        mockInterestedData.put("Gold", new Object[]{2300.0, 2355.80, 2.43, 55.2, "↑"});
        mockInterestedData.put("Silver", new Object[]{30.0, 31.10, 3.67, 1.5, "↑"});
        mockInterestedData.put("S&P 500", new Object[]{5800.0, 5899.35, 1.71, 150.5, "↑"});

        for (String name : assetNames) {
            Object[] data = mockInterestedData.get(name);
            if (data != null) {
                interestedAssetsTableModel.addRow(new Object[]{
                    name,
                    data[0], // Old Price (mock)
                    data[1], // New Price (mock)
                    data[2], // % Change (mock)
                    data[3], // Std Dev (mock)
                    data[4] // Trend (mock)
                });
            } else {
                // Add placeholder if no mock data exists for the interested asset
                interestedAssetsTableModel.addRow(new Object[]{name, "-", "-", "-", "-", "-"});
            }
        }
    }

    // Initial table population call in constructor
    private void updateTables() {
        updateInvestedAssetsTable();
        updateInterestedAssetsTable();
    }

    // --- Helper Methods --- 
    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECTION_BORDER_COLOR), title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        return border;
    }

    private DefaultTableModel createNonEditableTableModel(String[] columnNames) {
        return new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.setGridColor(TABLE_GRID_COLOR);
        table.setShowGrid(true);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(Color.BLACK);
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBorder(BorderFactory.createLineBorder(TABLE_GRID_COLOR));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);

        // Center align most columns, right align numbers
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);

        for (int i = 0; i < table.getColumnCount(); i++) {
            String headerText = table.getColumnName(i).toLowerCase();
            if (headerText.contains("price") || headerText.contains("dev")) {
                table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
            } else if (!headerText.contains("asset") && !headerText.equals("%") && !headerText.trim().isEmpty()) {
                // Center align non-asset, non-%, non-arrow columns
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
        // Ensure specific renderers are applied after general ones
        if (model.getColumnCount() > 3) { // Check if % column exists
            table.getColumnModel().getColumn(3).setCellRenderer(new PercentageChangeRenderer());
        }
        if (model.getColumnName(model.getColumnCount() - 1).trim().isEmpty()) { // Check if last column is arrow
            table.getColumnModel().getColumn(model.getColumnCount() - 1).setCellRenderer(new TrendArrowRenderer());
            table.getColumnModel().getColumn(model.getColumnCount() - 1).setPreferredWidth(30);
        }

        return table;
    }

    // --- Custom Renderers (Copied from other panels) ---
    private static class PercentageChangeRenderer extends DefaultTableCellRenderer {

        public PercentageChangeRenderer() {
            setHorizontalAlignment(JLabel.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value instanceof Number) {
                double percentage = ((Number) value).doubleValue();
                setText(String.format("%.2f%%", percentage));
                c.setForeground(percentage >= 0 ? GREEN_COLOR : RED_COLOR);
            } else {
                setText(value != null ? value.toString() : "-");
                c.setForeground(table.getForeground());
            }
            return c;
        }
    }

    private static class TrendArrowRenderer extends DefaultTableCellRenderer {

        public TrendArrowRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
            setFont(new Font("Arial", Font.BOLD, 16));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value != null) {
                String text = value.toString();
                setText(text);
                if ("↑".equals(text)) {
                    c.setForeground(GREEN_COLOR);
                } else if ("↓".equals(text)) {
                    c.setForeground(RED_COLOR);
                } else {
                    setText("-"); // Default display
                    c.setForeground(table.getForeground());
                }
            } else {
                setText("-");
                c.setForeground(table.getForeground());
            }
            return c;
        }
    }
}
