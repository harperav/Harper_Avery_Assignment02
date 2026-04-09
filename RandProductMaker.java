import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.RandomAccessFile;
import java.io.File;

public class RandProductMaker extends JFrame {
    private JTextArea nameField;
    private JTextArea descriptionField;
    private JTextField idField;
    private JTextField costField;
    private JTextField recordCountField;
    private JButton addButton;
    private JLabel statusLabel;
    private RandomAccessFile raf;
    private int recordCount = 0;

    public RandProductMaker() {
        setTitle("Product Record Maker");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;

        // Name field
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weighty = 0;
        mainPanel.add(new JLabel("Name (35 chars):"), gbc);
        gbc.gridx = 1;
        gbc.weighty = 0.3;
        nameField = new JTextArea(3, 40);
        nameField.setLineWrap(true);
        nameField.setWrapStyleWord(true);
        JScrollPane nameScrollPane = new JScrollPane(nameField);
        mainPanel.add(nameScrollPane, gbc);

        // Description field
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weighty = 0;
        mainPanel.add(new JLabel("Description (75 chars):"), gbc);
        gbc.gridx = 1;
        gbc.weighty = 0.4;
        descriptionField = new JTextArea(4, 40);
        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);
        JScrollPane descriptionScrollPane = new JScrollPane(descriptionField);
        mainPanel.add(descriptionScrollPane, gbc);

        // ID field
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(new JLabel("ID (6 chars):"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(10);
        mainPanel.add(idField, gbc);

        // Cost field
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Cost:"), gbc);
        gbc.gridx = 1;
        costField = new JTextField(10);
        mainPanel.add(costField, gbc);

        // Record count field
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(new JLabel("Record Count:"), gbc);
        gbc.gridx = 1;
        recordCountField = new JTextField(10);
        recordCountField.setText("0");
        recordCountField.setEditable(false);
        mainPanel.add(recordCountField, gbc);

        // Add button
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        addButton = new JButton("Add Product");
        addButton.addActionListener(new AddButtonListener());
        mainPanel.add(addButton, gbc);

        // Status label
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.GREEN);
        mainPanel.add(statusLabel, gbc);

        add(mainPanel);
        setVisible(true);

        // Initialize RandomAccessFile
        initializeRandomAccessFile();
    }

    private void initializeRandomAccessFile() {
        try {
            File file = new File("products.dat");
            raf = new RandomAccessFile(file, "rw");
            // Count existing records
            recordCount = (int) (raf.length() / 126);
            recordCountField.setText(String.valueOf(recordCount));
        } catch (Exception e) {
            showError("Error initializing file: " + e.getMessage());
        }
    }

    private class AddButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (validateInput()) {
                try {
                    String name = nameField.getText();
                    String description = descriptionField.getText();
                    String id = idField.getText();
                    double cost = Double.parseDouble(costField.getText());

                    // Create Product object
                    Product product = new Product(name, description, id, cost);

                    // Write to random access file
                    raf.seek(raf.length());
                    raf.writeBytes(product.toRecord());

                    recordCount++;
                    recordCountField.setText(String.valueOf(recordCount));

                    // Clear fields
                    clearFields();

                    statusLabel.setForeground(Color.GREEN);
                    statusLabel.setText("Product added successfully!");
                } catch (NumberFormatException ex) {
                    showError("Invalid cost format!");
                } catch (Exception ex) {
                    showError("Error writing record: " + ex.getMessage());
                }
            }
        }
    }

    private boolean validateInput() {
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        String id = idField.getText().trim();
        String cost = costField.getText().trim();

        if (name.isEmpty()) {
            showError("Name field cannot be empty!");
            return false;
        }
        if (description.isEmpty()) {
            showError("Description field cannot be empty!");
            return false;
        }
        if (id.isEmpty()) {
            showError("ID field cannot be empty!");
            return false;
        }
        if (id.length() > 6) {
            showError("ID cannot exceed 6 characters!");
            return false;
        }
        if (cost.isEmpty()) {
            showError("Cost field cannot be empty!");
            return false;
        }

        try {
            Double.parseDouble(cost);
        } catch (NumberFormatException e) {
            showError("Cost must be a valid number!");
            return false;
        }

        if (name.length() > 35) {
            showError("Name cannot exceed 35 characters!");
            return false;
        }
        if (description.length() > 75) {
            showError("Description cannot exceed 75 characters!");
            return false;
        }

        return true;
    }

    private void clearFields() {
        nameField.setText("");
        descriptionField.setText("");
        idField.setText("");
        costField.setText("");
    }

    private void showError(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RandProductMaker());
    }
}

