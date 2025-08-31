
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SearchScreenPanel extends JPanel {

    private static final Color PANEL_BG = Color.WHITE;
    private JTextArea resultsArea;

    public SearchScreenPanel() {
        super(new BorderLayout(10, 10));
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Search Results", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultsArea.setText("Enter a term in the search bar and click Search...");

        JScrollPane scrollPane = new JScrollPane(resultsArea);
        add(scrollPane, BorderLayout.CENTER);
    }

    // Method to update the search results display
    public void displayResults(String searchTerm, String results) {
        if (results == null || results.isEmpty()) {
            resultsArea.setText("No results found for: \"" + searchTerm + "\"\n\n(Note: Search functionality is simulated in this GUI-only version.)");
        } else {
            resultsArea.setText("Showing results for: \"" + searchTerm + "\"\n\n" + results + "\n\n(Note: Search functionality is simulated in this GUI-only version.)");
        }
        resultsArea.setCaretPosition(0); // Scroll to top
    }

    // Method to set a searching message
    public void setSearchingMessage(String searchTerm) {
        resultsArea.setText("Searching for: \"" + searchTerm + "\"...");
    }
}
