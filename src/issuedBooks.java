import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import Project.ConnectionProvider;

public class issuedBooks extends javax.swing.JFrame {

    private JTable bookTable;
    private DefaultTableModel tableModel;

    public issuedBooks() {
        setUndecorated(true);
        setLocation(230, 130);
        initComponents();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initializeCustomComponents();
    }

    private void initializeCustomComponents() {
        setTitle("Issued Books Log");
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(255, 239, 213));

        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new FlowLayout());
        filterPanel.setBackground(new Color(255, 239, 213));

        JButton closeButton = new JButton("Close");
        closeButton.setBackground(new Color(240, 128, 128));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        filterPanel.add(closeButton);

        String[] columnNames = {"Member Name", "Member ID", "Book ID", "Issue Date", "Return Date", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(bookTable);
        bookTable.setRowHeight(40);

        add(filterPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        closeButton.addActionListener(e -> this.dispose());

        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        displayAllBooks();
    }

    private void displayAllBooks() {
        String query = "SELECT member.name, issue.memberID, issue.bookID, issue.issueDate, issue.returnDate, issue.status FROM issue INNER JOIN member ON issue.memberID=member.memberID";
        try (Connection connection = ConnectionProvider.getCon();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            tableModel.setRowCount(0);

            while (resultSet.next()) {
                String reqName = resultSet.getString("name");
                String memID = resultSet.getString("memberID");
                String bID = resultSet.getString("bookID");
                String issD= resultSet.getString("issueDate");
                String retD = resultSet.getString("returnDate");
                String stat = resultSet.getString("status");

                tableModel.addRow(new Object[]{reqName, memID, bID, issD, retD, stat});
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error retrieving data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGap(0, 400, Short.MAX_VALUE));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGap(0, 300, Short.MAX_VALUE));
        pack();
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {}

        java.awt.EventQueue.invokeLater(() -> new issuedBooks().setVisible(true));
    }
}
