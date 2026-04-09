import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.RandomAccessFile;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class RandProductSearch extends JFrame {
    private JTextField searchField;
    private JButton searchButton;
    private JTextArea resultsArea;
    private JLabel statusLabel;

    public RandProductSearch() {
        setTitle("Product Search");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search for product name (partial):"));
        searchField = new JTextField(30);
        searchPanel.add(searchField);
        searchButton = new JButton("Search");
        searchButton.addActionListener(new SearchButtonListener());
        searchPanel.add(searchButton);

        JPanel resultsPanel = new JPanel(new BorderLayout());
        resultsPanel.setBorder(BorderFactory.createTitledBorder("Search Results"));
        resultsArea = new JTextArea(15, 60);
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultsArea);
        resultsPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.BLUE);
        statusPanel.add(statusLabel);

        mainPanel.add(searchPanel, BorderLayout.NORTH);
        mainPanel.add(resultsPanel, BorderLayout.CENTER);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private class SearchButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String searchTerm = searchField.getText().trim();

            if (searchTerm.isEmpty()) {
                showStatus("Please enter a search term!", Color.RED);
                resultsArea.setText("");
                return;
            }

            try {
                List<Product> matches = searchProducts(searchTerm);

                if (matches.isEmpty()) {
                    showStatus("No products found matching: " + searchTerm, Color.ORANGE);
                    resultsArea.setText("");
                } else {
                    displayResults(matches);
                    showStatus("Found " + matches.size() + " product(s) matching: " + searchTerm, Color.GREEN);
                }
            } catch (Exception ex) {
                showStatus("Error during search: " + ex.getMessage(), Color.RED);
                resultsArea.setText("");
            }
        }
    }

    private List<Product> searchProducts(String searchTerm) throws Exception {
        List<Product> matches = new ArrayList<>();
        File file = new File("products.dat");

        if (!file.exists()) {
            throw new Exception("Products file not found!");
        }

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long fileLength = raf.length();
            int recordSize = 126;
            int recordCount = (int) (fileLength / recordSize);

            for (int i = 0; i < recordCount; i++) {
                raf.seek((long) i * recordSize);
                byte[] recordBytes = new byte[recordSize];
                raf.readFully(recordBytes);
                String record = new String(recordBytes);

                try {
                    Product product = Product.fromRecord(record);
                    // Case-insensitive search
                    if (product.getName().toLowerCase().contains(searchTerm.toLowerCase())) {
                        matches.add(product);
                    }
                } catch (Exception e) {
                }
            }
        }

        return matches;
    }

    private void displayResults(List<Product> products) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-35s | %-75s | %-6s | %10s%n", "NAME", "DESCRIPTION", "ID", "COST"));
        sb.append("=".repeat(133)).append("\n");

        for (Product product : products) {
            sb.append(String.format("%-35s | %-75s | %-6s | $%9.2f%n",
                    product.getName(),
                    product.getDescription(),
                    product.getID(),
                    product.getCost()));
        }

        resultsArea.setText(sb.toString());
        resultsArea.setCaretPosition(0);
    }

    private void showStatus(String message, Color color) {
        statusLabel.setForeground(color);
        statusLabel.setText(message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RandProductSearch());
    }
}

