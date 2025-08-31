import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class HelpScreenPanel extends JPanel {

    // Define colors (consistent with other panels)
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color SECTION_BORDER_COLOR = Color.LIGHT_GRAY;
    private static final Color FAQ_QUESTION_COLOR = new Color(0x34, 0x98, 0xDB); // Blue for questions
    private static final Color FAQ_ANSWER_COLOR = Color.DARK_GRAY;

    public HelpScreenPanel() {
        super(new BorderLayout(10, 20)); // Add vertical gap
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- Main Content Area (Scrollable) ---
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(PANEL_BG);

        // --- FAQs Section ---
        JPanel faqPanel = new JPanel();
        faqPanel.setLayout(new BoxLayout(faqPanel, BoxLayout.Y_AXIS));
        faqPanel.setBackground(PANEL_BG);
        faqPanel.setBorder(createTitledBorder("Frequently Asked Questions (FAQs)"));
        faqPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Sample Q&A
        addFAQ(faqPanel, "Q: How do I view commodity prices?",
                "A: Navigate to the \"Commodities\" screen using the navigation bar. Select the desired commodity and currency from the dropdowns to see the current price and historical data.");
        addFAQ(faqPanel, "Q: Can I search for a specific stock index?",
                "A: Yes, use the search bar at the top. Enter the name or symbol of the index (e.g., \"S&P 500\") and press Enter or click the search button. The results will be displayed on the Search screen.");
        addFAQ(faqPanel, "Q: Where can I see my portfolio overview?",
                "A: Click on the \"Portfolio\" button in the navigation bar. (Note: This is currently a placeholder screen).");
        addFAQ(faqPanel, "Q: How is the % Change calculated?",
                "A: The % Change displayed in the tables represents the percentage increase or decrease over the specified time period (e.g., 6 Months, 1 Year) based on mock historical data.");

        contentPanel.add(faqPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacer

        // --- Contact Us Section ---
        JPanel contactPanel = new JPanel(new GridBagLayout());
        contactPanel.setBackground(PANEL_BG);
        contactPanel.setBorder(createTitledBorder("Contact Us"));
        contactPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        contactPanel.add(new JLabel("Your Name:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        contactPanel.add(new JTextField(20), gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        contactPanel.add(new JLabel("Your Email:"), gbc);
        gbc.gridx = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        contactPanel.add(new JTextField(20), gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        contactPanel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        contactPanel.add(new JTextField(20), gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        contactPanel.add(new JLabel("Message:"), gbc);
        gbc.gridx = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        contactPanel.add(new JTextField(20), gbc); // Using JTextField for simplicity, could be JTextArea

        // Add a submit button (optional, no action for now)
        gbc.gridx = 3;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JButton submitButton = new JButton("Submit");
        submitButton.setEnabled(false); // No backend
        contactPanel.add(submitButton, gbc);

        contentPanel.add(contactPanel);

        // Add content panel to a scroll pane
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null); // Remove scroll pane border
        scrollPane.setBackground(PANEL_BG);
        scrollPane.getViewport().setBackground(PANEL_BG);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void addFAQ(JPanel panel, String question, String answer) {
        // Using String.format() instead of .formatted() for Java 11 compatibility
        JLabel qLabel = new JLabel(String.format("<html><body style='width: 95%%'><b>%s</b></body></html>", question));
        qLabel.setForeground(FAQ_QUESTION_COLOR);
        qLabel.setFont(new Font("Arial", Font.BOLD, 13));
        qLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Using String.format() instead of .formatted() for Java 11 compatibility
        JLabel aLabel = new JLabel(String.format("<html><body style='width: 95%%'>%s</body></html>", answer));
        aLabel.setForeground(FAQ_ANSWER_COLOR);
        aLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        aLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(qLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 3))); // Small space between Q and A
        panel.add(aLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15))); // Space between FAQs
    }

    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECTION_BORDER_COLOR), title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        return border;
    }
}
