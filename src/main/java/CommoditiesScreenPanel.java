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
import java.util.List;
import java.util.Map;

public class CommoditiesScreenPanel extends JPanel implements ActionListener {

    // Define colors
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color SECTION_BORDER_COLOR = Color.LIGHT_GRAY;
    private static final Color GREEN_COLOR = new Color(0x2E, 0xCC, 0x71);
    private static final Color RED_COLOR = new Color(0xE7, 0x4C, 0x3C);
    private static final Color TABLE_HEADER_BG = new Color(0xEC, 0xF0, 0xF1);
    private static final Color TABLE_GRID_COLOR = new Color(0xBD, 0xC3, 0xC7);
    private static final Color RESULT_FIELD_BG = new Color(0xE9, 0xE9, 0xE9);

    private JComboBox<String> commodityDropdown;
    private JComboBox<String> currencyDropdown;
    private JComboBox<String> timeframeDropdown; // Added timeframe dropdown
    private JTextField conversionResultField;
    private JTextField dailyChangeField; // Added daily change field
    private JTable infoTable;
    private DefaultTableModel tableModel;
    private GraphPanel graphPanel;

    public CommoditiesScreenPanel() {
        super(new BorderLayout(10, 10));
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- Center Panel: Graph and Table ---
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(PANEL_BG);

        // Graph Panel (Top part of Center)
        // Initialize with empty data, will be populated when dropdown selection changes
        graphPanel = new GraphPanel();
        graphPanel.setBorder(createTitledBorder("Commodity Price Trends"));
        centerPanel.add(graphPanel, BorderLayout.CENTER);

        // Table Panel (Bottom part of Center)
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(PANEL_BG);
        tablePanel.setBorder(createTitledBorder("Historical Data"));
        String[] columnNames = {"Time Period", "Std Deviation", "% Increase", "Trend"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        infoTable = createStyledTable(tableModel);
        infoTable.getColumnModel().getColumn(3).setCellRenderer(new TrendArrowRenderer());
        JScrollPane tableScrollPane = new JScrollPane(infoTable);
        tableScrollPane.setPreferredSize(new Dimension(400, 150));
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        centerPanel.add(tablePanel, BorderLayout.SOUTH);

        // --- East Panel: Controls and Result ---
        JPanel eastPanel = new JPanel();
        eastPanel.setLayout(new BoxLayout(eastPanel, BoxLayout.Y_AXIS));
        eastPanel.setBackground(PANEL_BG);
        eastPanel.setBorder(createTitledBorder("Controls"));
        eastPanel.setPreferredSize(new Dimension(250, 0));

        // Control Panel (Dropdowns)
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new GridBagLayout());
        controlPanel.setBackground(PANEL_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(2, 5, 2, 5);

        // Commodity dropdown - populated from backend
        controlPanel.add(new JLabel("Commodity:"), gbc);
        commodityDropdown = new JComboBox<>(DataManager.getAvailableCommodityNames());
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        controlPanel.add(commodityDropdown, gbc);

        // Currency dropdown - populated from backend
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        controlPanel.add(new JLabel("Currency:"), gbc);
        currencyDropdown = new JComboBox<>(new String[]{"USD", "PKR", "AED", "EUR", "GBP", "JPY"});
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        controlPanel.add(currencyDropdown, gbc);
        
        // Timeframe dropdown - populated from backend
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        controlPanel.add(new JLabel("Timeframe:"), gbc);
        timeframeDropdown = new JComboBox<>(DataManager.getTimeframeNames());
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        controlPanel.add(timeframeDropdown, gbc);

        // Align control panel within east panel
        controlPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Conversion Result Field
        conversionResultField = new JTextField("Select options to see conversion");
        conversionResultField.setEditable(false);
        conversionResultField.setBackground(RESULT_FIELD_BG);
        conversionResultField.setFont(new Font("Arial", Font.BOLD, 12));
        conversionResultField.setHorizontalAlignment(JTextField.CENTER);
        conversionResultField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                new EmptyBorder(5, 5, 5, 5)
        ));
        conversionResultField.setMaximumSize(new Dimension(Integer.MAX_VALUE, conversionResultField.getPreferredSize().height + 10));
        conversionResultField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Daily Change Field
        dailyChangeField = new JTextField("Daily price change: N/A");
        dailyChangeField.setEditable(false);
        dailyChangeField.setBackground(RESULT_FIELD_BG);
        dailyChangeField.setFont(new Font("Arial", Font.BOLD, 12));
        dailyChangeField.setHorizontalAlignment(JTextField.CENTER);
        dailyChangeField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                new EmptyBorder(5, 5, 5, 5)
        ));
        dailyChangeField.setMaximumSize(new Dimension(Integer.MAX_VALUE, dailyChangeField.getPreferredSize().height + 10));
        dailyChangeField.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add components to East Panel
        eastPanel.add(controlPanel);
        eastPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        eastPanel.add(conversionResultField);
        eastPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        eastPanel.add(dailyChangeField);
        eastPanel.add(Box.createVerticalGlue());

        // Add ActionListeners
        commodityDropdown.addActionListener(this);
        currencyDropdown.addActionListener(this);
        timeframeDropdown.addActionListener(this);

        // Add panels to the main layout
        add(centerPanel, BorderLayout.CENTER);
        add(eastPanel, BorderLayout.EAST);

        // Initial update
        updateConversionAndTable();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Update conversion and table when dropdown selection changes
        updateConversionAndTable();
    }

    private void updateConversionAndTable() {
        String selectedCommodity = (String) commodityDropdown.getSelectedItem();
        String selectedCurrency = (String) currencyDropdown.getSelectedItem();
        String selectedTimeframe = (String) timeframeDropdown.getSelectedItem();

        if (selectedCommodity == null || selectedCurrency == null || selectedTimeframe == null) {
            return;
        }

        // Update Graph Title and Data using backend data
        if (graphPanel != null) {
            ((TitledBorder) graphPanel.getBorder()).setTitle(selectedCommodity + " Price Trends");
            List<Double> graphData = DataManager.getGraphData("commodity", selectedCommodity, selectedTimeframe);
            graphPanel.setDataPoints(graphData);
        }

        // Update Conversion Result Field using backend data
        double rate = DataManager.getConversionRate(selectedCommodity, selectedCurrency);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        conversionResultField.setText(String.format("1 gram %s = %s %s", selectedCommodity, df.format(rate), selectedCurrency));

        // Update Table Data using backend analytics
        tableModel.setRowCount(0); // Clear existing rows
        
        // Get analysis results from backend
        Map<String, Object> analysisResults = DataManager.analyzeCommodity(selectedCommodity, selectedTimeframe);
        
        if (analysisResults.containsKey("error")) {
            // Handle error case
            String error = (String) analysisResults.get("error");
            tableModel.addRow(new Object[]{"Error", error, "", ""});
            dailyChangeField.setText("Daily price change: N/A");
        } else {
            // Add analysis results to table
            double stdDev = (double) analysisResults.get("standardDeviation");
            double percentChange = (double) analysisResults.get("percentChange");
            String trend = (String) analysisResults.get("trend");
            
            tableModel.addRow(new Object[]{selectedTimeframe, 
                                          String.format("%.2f", stdDev), 
                                          String.format("%.2f%%", percentChange), 
                                          trend});
                                          
            // Update daily change field
            double dailyChange = (double) analysisResults.getOrDefault("dailyChange", 0.0);
            String changeDirection = dailyChange >= 0 ? "+" : "";
            dailyChangeField.setText(String.format("Daily price change: %s%s %s", 
                                    changeDirection, df.format(dailyChange), selectedCurrency));
            dailyChangeField.setForeground(dailyChange >= 0 ? GREEN_COLOR : RED_COLOR);
        }
    }

    // --- Helper Methods ---
    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECTION_BORDER_COLOR), title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        return border;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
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

        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);

        table.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        return table;
    }

    // Custom cell renderer for Trend Arrow column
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
                    c.setForeground(table.getForeground());
                }
            } else {
                setText("");
            }
            return c;
        }
    }
}
