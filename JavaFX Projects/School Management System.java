import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SchoolSystem extends JFrame {

    // State Management
    private ArrayList<String[]> studentData = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public SchoolSystem() {
        setTitle("School Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Initial Screen
        showLoginScreen();
    }

    private void showLoginScreen() {
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(31, 41, 55)); // Dark Slate
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Admin Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.LIGHT_GRAY);
        loginPanel.add(userLabel, gbc);
        
        JTextField userField = new JTextField(15);
        gbc.gridx = 1;
        loginPanel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.LIGHT_GRAY);
        loginPanel.add(passLabel, gbc);
        
        JPasswordField passField = new JPasswordField(15);
        gbc.gridx = 1;
        loginPanel.add(passField, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(99, 102, 241)); // Indigo
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        loginPanel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            
            if (username.equals("admin") && password.equals("school123")) {
                showMainDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials! Use admin / school123", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        setContentPane(loginPanel);
        validate();
    }

    private void showMainDashboard() {
        JPanel mainContainer = new JPanel(new BorderLayout());

        // --- Sidebar ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(17, 24, 39));
        sidebar.setPreferredSize(new Dimension(200, 0));

        JLabel logo = new JLabel("🎓 SMS Pro");
        logo.setForeground(new Color(99, 102, 241));
        logo.setFont(new Font("SansSerif", Font.BOLD, 20));
        logo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton btnAdd = createSidebarButton("Add Student");
        JButton btnView = createSidebarButton("View Students");
        JButton btnLogout = createSidebarButton("Logout");

        sidebar.add(logo);
        sidebar.add(btnAdd);
        sidebar.add(btnView);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);

        // --- Content Area ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // 1. Add Student View
        JPanel addView = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 50));
        addView.setBackground(new Color(243, 244, 246));
        JTextField fName = new JTextField(15);
        JTextField lName = new JTextField(15);
        JButton saveBtn = new JButton("Register Student");
        
        addView.add(new JLabel("First Name:")); addView.add(fName);
        addView.add(new JLabel("Last Name:"));  addView.add(lName);
        addView.add(saveBtn);

        // 2. View Table
        String[] cols = {"ID", "First Name", "Last Name"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        contentPanel.add(addView, "ADD");
        contentPanel.add(scrollPane, "VIEW");

        // --- Navigation Logic ---
        btnAdd.addActionListener(e -> cardLayout.show(contentPanel, "ADD"));
        btnView.addActionListener(e -> cardLayout.show(contentPanel, "VIEW"));
        btnLogout.addActionListener(e -> showLoginScreen());

        saveBtn.addActionListener(e -> {
            if (!fName.getText().isEmpty() && !lName.getText().isEmpty()) {
                String id = String.valueOf(studentData.size() + 1);
                String[] newStudent = {id, fName.getText(), lName.getText()};
                studentData.add(newStudent);
                tableModel.addRow(newStudent);
                JOptionPane.showMessageDialog(this, "Student registered successfully!");
                fName.setText(""); lName.setText("");
            }
        });

        mainContainer.add(sidebar, BorderLayout.WEST);
        mainContainer.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainContainer);
        validate();
    }

    private JButton createSidebarButton(String text) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(200, 40));
        b.setBackground(new Color(17, 24, 39));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SchoolSystem().setVisible(true));
    }
}