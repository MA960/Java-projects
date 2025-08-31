
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.HashMap; // Import HashMap
import java.util.List; // Import List
import java.util.Map; // Import Map

public class HomeScreenPanel extends JPanel {

    // Define colors
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color SECTION_BORDER_COLOR = Color.LIGHT_GRAY;
    private static final Color GREEN_COLOR = new Color(0x2E, 0xCC, 0x71);
    private static final Color RED_COLOR = new Color(0xE7, 0x4C, 0x3C);
    private static final Color TABLE_HEADER_BG = new Color(0xEC, 0xF0, 0xF1);
    private static final Color TABLE_GRID_COLOR = new Color(0xBD, 0xC3, 0xC7);

    // Table model for invested assets to allow refresh
    private DefaultTableModel investedAssetsTableModel;
    private JTable investedAssetsTable;

    // Mock data for current prices (needed for % calculation)
    // Should ideally be shared or fetched dynamically
    private static final Map<String, Double> MOCK_CURRENT_PRICES = new HashMap<>();

    static {
        MOCK_CURRENT_PRICES.put("Gold", 2355.80);
        MOCK_CURRENT_PRICES.put("Silver", 31.10);
        MOCK_CURRENT_PRICES.put("Platinum", 1045.50);
        MOCK_CURRENT_PRICES.put("USD/EUR", 0.88);
        MOCK_CURRENT_PRICES.put("USD/JPY", 157.10);
        MOCK_CURRENT_PRICES.put("GBP/USD", 1.26);
        MOCK_CURRENT_PRICES.put("S&P 500", 5899.35);
        MOCK_CURRENT_PRICES.put("NASDAQ", 19350.0);
        // Add more as needed
    }

    public HomeScreenPanel() {
        super(new BorderLayout(10, 10));
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Main content panel using GridBagLayout for vertical stacking
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(PANEL_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 0, 10, 0); // Vertical padding
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // --- Sample Data for Graphs ---
        List<Double> sampleData1 = List.of(10.0, 12.5, 11.0, 14.0, 13.5, 16.0, 15.0);
        List<Double> sampleData2 = List.of(25.0, 22.5, 24.0, 21.0, 23.5, 20.0, 22.0);
        List<Double> sampleData3 = List.of(5.0, 6.5, 5.5, 7.0, 6.0, 8.0, 7.5);
        List<Double> sampleData4 = List.of(18.0, 17.5, 19.0, 16.0, 17.0, 15.5, 16.5);

        // --- 1. Market Changes Section ---
        JPanel marketChangesSection = createSectionPanel("Market Changes", createMarketChangesTable(), new GraphPanel(sampleData1));
        gbc.gridy = 0;
        gbc.weighty = 0.3; // Adjust weight as needed
        mainPanel.add(marketChangesSection, gbc);

        // --- 2. Invested Assets Section ---
        // Now uses the dynamically populated table
        JPanel investedAssetsSection = createSectionPanel("Invested Assets", createInvestedAssetsComponent(), new GraphPanel(sampleData2));
        gbc.gridy = 1;
        gbc.weighty = 0.35;
        mainPanel.add(investedAssetsSection, gbc);

        // --- 3. Best Performance Section ---
        JPanel bestPerformanceSection = createSectionPanel("Best Performance (7d)", createBestPerformanceTable(), new GraphPanel(sampleData3));
        gbc.gridy = 2;
        gbc.weighty = 0.175;
        mainPanel.add(bestPerformanceSection, gbc);

        // --- 4. Worst Performance Section ---
        JPanel worstPerformanceSection = createSectionPanel("Worst Performance (7d)", createWorstPerformanceTable(), new GraphPanel(sampleData4));
        gbc.gridy = 3;
        gbc.weighty = 0.175;
        mainPanel.add(worstPerformanceSection, gbc);

        // Add the main panel to the screen
        add(mainPanel, BorderLayout.CENTER);

        // Initial data load for invested assets
        refreshInvestedAssetsTable();
    }

    // --- Helper method to create a section with Table (left) and Graph (right) ---
    private JPanel createSectionPanel(String title, Component tableComponent, GraphPanel graphPanel) {
        JPanel sectionPanel = new JPanel(new GridBagLayout());
        sectionPanel.setBorder(createTitledBorder(title));
        sectionPanel.setBackground(PANEL_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Table Component
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.65;
        gbc.weighty = 1.0;
        sectionPanel.add(tableComponent, gbc);

        // Graph Component
        gbc.gridx = 1;
        gbc.weightx = 0.35;
        graphPanel.setPreferredSize(new Dimension(250, 100));
        sectionPanel.add(graphPanel, gbc);

        return sectionPanel;
    }

    // --- Table Creation Methods ---
    private JScrollPane createMarketChangesTable() {
        String[] columnNames = {"Asset", "Old Price", "New Price"};
        Object[][] data = {
            {"USD/EUR", 0.92, 0.93},
            {"GBP/USD", 1.27, 1.26},
            {"USD/JPY", 157.05, 157.10},
            {"USD/CNY", 7.25, 7.24},
            {"USD/INR", 83.10, 83.15},
            {"USD/RUB", 90.50, 91.00},
            {"Gold (XAU/USD)", 2350.50, 2355.80},
            {"Silver (XAG/USD)", 30.80, 31.10},
            {"Platinum (XPT/USD)", 1050.00, 1045.50}
        };
        JTable table = createStyledTable(data, columnNames);
        return new JScrollPane(table);
    }

    // Renamed from createInvestedAssetsTable to avoid confusion
    private Component createInvestedAssetsComponent() {
        // Using a JPanel to hold the table
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(PANEL_BG);

        // Table Model and Table setup
        String[] columnNames = {"Asset", "Buying Price", "Current Price", "% Change", " "}; // Added arrow column
        investedAssetsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        investedAssetsTable = createStyledTable(investedAssetsTableModel); // Use the model
        investedAssetsTable.getColumnModel().getColumn(3).setCellRenderer(new PercentageChangeRenderer());
        investedAssetsTable.getColumnModel().getColumn(4).setCellRenderer(new TrendArrowRenderer()); // Add renderer for arrow
        investedAssetsTable.getColumnModel().getColumn(4).setPreferredWidth(30); // Set width for arrow

        panel.add(new JScrollPane(investedAssetsTable), BorderLayout.CENTER);
        return panel;
    }

    // Public method to refresh the invested assets table data
    public void refreshInvestedAssetsTable() {
        if (investedAssetsTableModel == null) {
            return; // Avoid null pointer if called too early
        }
        investedAssetsTableModel.setRowCount(0); // Clear existing rows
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
                trend // Add trend arrow data
            });
        }
    }

    private JScrollPane createBestPerformanceTable() {
        String[] bestCols = {"Asset", "% Change", "Current"};
        Object[][] bestData = {
            {"Silver", 5.8, 31.10},
            {"USD/JPY", 1.2, 157.10},
            {"Gold", 0.9, 2355.80}
        };
        JTable bestTable = createStyledTable(bestData, bestCols);
        bestTable.getColumnModel().getColumn(1).setCellRenderer(new PercentageChangeRenderer());
        return new JScrollPane(bestTable);
    }

    private JScrollPane createWorstPerformanceTable() {
        String[] worstCols = {"Asset", "% Change", "Current"};
        Object[][] worstData = {
            {"Platinum", -2.1, 1045.50},
            {"GBP/USD", -0.8, 1.26},
            {"EUR/USD", -0.5, 1.075}
        };
        JTable worstTable = createStyledTable(worstData, worstCols);
        worstTable.getColumnModel().getColumn(1).setCellRenderer(new PercentageChangeRenderer());
        return new JScrollPane(worstTable);
    }

    // --- Helper Methods ---
    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECTION_BORDER_COLOR), title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        return border;
    }

    // Overloaded createStyledTable for DefaultTableModel
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        styleTable(table);
        return table;
    }

    // Overloaded createStyledTable for Object[][]
    private JTable createStyledTable(Object[][] data, String[] columnNames) {
        DefaultTableModel model = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        styleTable(table);
        return table;
    }

    // Common styling logic for tables
    private void styleTable(JTable table) {
        table.setFillsViewportHeight(false);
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

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);

        for (int i = 0; i < table.getColumnCount(); i++) {
            String headerText = table.getColumnName(i);
            if (headerText.contains("Price") || headerText.contains("Current") || headerText.contains("Change")) {
                table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
            } else if (!headerText.equals("Asset") && !headerText.trim().isEmpty()) { // Center others except Asset and empty (arrow) column
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }

    // --- Custom Renderers ---
    private static class PercentageChangeRenderer extends DefaultTableCellRenderer {

        public PercentageChangeRenderer() {
            setHorizontalAlignment(JLabel.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value instanceof Number) {
                double percentage = ((Number) value).doubleValue();
                setText(String.format("%.2f%%  ", percentage));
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
                    setText("-");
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
