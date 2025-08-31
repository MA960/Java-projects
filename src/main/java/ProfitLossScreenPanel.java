
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ProfitLossScreenPanel extends JPanel {

    private static final Color PANEL_BG = Color.WHITE;

    public ProfitLossScreenPanel() {
        super(new GridBagLayout()); // Use GridBagLayout to center the label
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel label = new JLabel("Profit / Loss Screen Placeholder");
        label.setFont(new Font("Arial", Font.BOLD, 18));
        add(label); // Add label directly to the panel centered by GridBagLayout
    }
}
