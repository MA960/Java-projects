
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InterestForm extends JDialog implements ActionListener {

    private JTextField assetNameField;
    private JButton saveButton;
    private JButton cancelButton;
    private String savedAssetName = null;

    public InterestForm(Frame owner) {
        super(owner, "Add to Watchlist", true); // Modal dialog
        setSize(300, 150);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 4, 4, 4);

        inputPanel.add(new JLabel("Asset Name:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        assetNameField = new JTextField(15);
        inputPanel.add(assetNameField, gbc);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveButton = new JButton("Add");
        cancelButton = new JButton("Cancel");
        saveButton.addActionListener(this);
        cancelButton.addActionListener(this);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(inputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveButton) {
            saveInterest();
        } else if (e.getSource() == cancelButton) {
            savedAssetName = null;
            setVisible(false);
            dispose();
        }
    }

    private void saveInterest() {
        String name = assetNameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Asset Name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        savedAssetName = name;
        setVisible(false);
        dispose(); // Close the dialog
    }

    // Method to get the saved asset name after the dialog is closed
    public String getSavedAssetName() {
        return savedAssetName;
    }
}
