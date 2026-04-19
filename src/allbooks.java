import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import Project.ConnectionProvider;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author iancu
 */
public class allbooks extends javax.swing.JFrame {

    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField filterField;
    private JComboBox<String> filterComboBox;

    /**
     * Creates new form allbooks
     */
    public allbooks() {
    setUndecorated(true);        // Remove window decorations before showing the window
    setLocation(230, 130);       // Set the frame's location to (330, 130)
    initComponents();            // Initialize components (buttons, text fields, etc.)
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Set default close behavior
    initializeCustomComponents(); // Initialize any additional custom components (filter panel, etc.)
}



private void initializeCustomComponents() {
    setTitle("All Books");

    setLayout(new BorderLayout());


    
    // Styling the JFrame
    getContentPane().setBackground(new Color(255, 239, 213)); // Set the background color to pale skin

    // Create filter panel
    JPanel filterPanel = new JPanel();
    filterPanel.setLayout(new FlowLayout());
    
    // Styling the filter panel
    filterPanel.setBackground(new Color(255, 239, 213)); // Match the background color of the panel to the JFrame
    
    filterComboBox = new JComboBox<>(new String[]{"Title", "Author", "Publishing Year", "Genre", "Price"});
    filterField = new JTextField(15);
    JButton filterButton = new JButton("Filter");
    JButton showAllButton = new JButton("Show All");
    JButton issuedLogButton = new JButton("Issued Logs");
    JButton closeButton = new JButton("Close");


    // Optionally, apply styling to components
    for (Component comp : new Component[]{filterComboBox, filterField, filterButton, showAllButton, issuedLogButton}) {
        if (comp instanceof JLabel) {
            comp.setFont(new Font("Arial", Font.BOLD, 14)); // Bold font for labels
            comp.setForeground(new Color(60, 60, 60)); // Dark gray text
        } else if (comp instanceof JButton) {
            comp.setBackground(new Color(240, 128, 128)); // Light coral color for buttons
            comp.setForeground(Color.WHITE); // White text
            ((JButton) comp).setFocusPainted(false); // Remove focus border
        } else if (comp instanceof JTextField) {
            comp.setFont(new Font("Arial", Font.PLAIN, 14)); // Set font for text fields
        }
    }

    filterPanel.add(new JLabel("Filter by:"));
    filterPanel.add(filterComboBox);
    filterPanel.add(filterField);
    filterPanel.add(filterButton);
    filterPanel.add(showAllButton);
    filterPanel.add(issuedLogButton);
    filterPanel.add(closeButton); // Add the Close button to the filter panel

    String[] columnNames = {"Book ID", "Title", "Author", "Year", "Genre", "Description", "Price", "Cover"};
    tableModel = new DefaultTableModel(columnNames, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // Make table cells non-editable
        }
    };

    bookTable = new JTable(tableModel);
    JScrollPane scrollPane = new JScrollPane(bookTable);
    bookTable.setRowHeight(100);

    // Adjust column widths
    bookTable.getColumnModel().getColumn(0).setPreferredWidth(60); // Book ID
    bookTable.getColumnModel().getColumn(3).setPreferredWidth(60); // Year

    // Custom renderer for cover images
    bookTable.getColumn("Cover").setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
    JLabel label = new JLabel();
    if (value instanceof ImageIcon) {
        label.setIcon((ImageIcon) value);
    } else {
        label.setText("No Image");
    }
    label.setHorizontalAlignment(JLabel.CENTER); // Center-align
    return label;
});


    add(filterPanel, BorderLayout.NORTH);
    add(scrollPane, BorderLayout.CENTER);

    filterButton.addActionListener(e -> filterBooks());
    showAllButton.addActionListener(e -> displayAllBooks());
    issuedLogButton.addActionListener(e -> new issuedBooks().setVisible(true));
    closeButton.addActionListener(e -> this.dispose()); // Close action

    

    setSize(1000, 600);
    setDefaultCloseOperation(EXIT_ON_CLOSE);
}

private void displayAllBooks() {
    String query = "SELECT * FROM book";
    try (Connection connection = ConnectionProvider.getCon();
         Statement statement = connection.createStatement();
         ResultSet resultSet = statement.executeQuery(query)) {

        tableModel.setRowCount(0); // Clear previous rows

        while (resultSet.next()) {
            String bookID = resultSet.getString("bookID");
            String title = resultSet.getString("title");
            String author = resultSet.getString("author");
            String year = resultSet.getString("publishing_year");
            String genre = resultSet.getString("genre");
            String description = resultSet.getString("book_description");
            String price = resultSet.getString("price");
            byte[] imageBytes = resultSet.getBytes("id_image"); // Assuming binary data

            ImageIcon coverImage = null;

            if (imageBytes != null) {
                try {
                    coverImage = new ImageIcon(
                        new ImageIcon(imageBytes)
                            .getImage()
                            .getScaledInstance(100, 100, Image.SCALE_SMOOTH)
                    );
                } catch (Exception e) {
                    System.err.println("Error processing image for bookID " + bookID + ": " + e.getMessage());
                }
            } else {
                coverImage = new ImageIcon(); // Optional: Placeholder icon
            }

            // Add row to the table
            tableModel.addRow(new Object[]{bookID, title, author, year, genre, description, price, coverImage});
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error retrieving books: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private void filterBooks() {
        String selectedFilter = filterComboBox.getSelectedItem().toString().toLowerCase().replace(" ", "_");
        String filterValue = filterField.getText();

        String query = "SELECT * FROM book WHERE " + selectedFilter + " LIKE ?";
        try (Connection connection = ConnectionProvider.getCon();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, "%" + filterValue + "%");

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                tableModel.setRowCount(0); // Clear previous content
                boolean found = false;
                while (resultSet.next()) {
                    found = true;
                    String bookID = resultSet.getString("bookID");
                    String title = resultSet.getString("title");
                    String author = resultSet.getString("author");
                    String year = resultSet.getString("publishing_year");
                    String genre = resultSet.getString("genre");
                    String description = resultSet.getString("book_description");
                    String price = resultSet.getString("price");
                    byte[] imageBytes = resultSet.getBytes("id_image");

                    ImageIcon coverImage = null;
                    if (imageBytes != null) {
                        try {
                            coverImage = new ImageIcon(new ImageIcon(imageBytes).getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH));
                        } catch (Exception e) {
                            System.err.println("Error processing image for bookID " + bookID + ": " + e.getMessage());
                        }
                    } else {
                        coverImage = new ImageIcon();
                    }

                    tableModel.addRow(new Object[]{bookID, title, author, year, genre, description, price, coverImage});
                }

                if (!found) {
                    JOptionPane.showMessageDialog(this, "No books found matching the filter.", "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error filtering books: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
          /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(allbooks.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(allbooks.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(allbooks.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(allbooks.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new allbooks().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
