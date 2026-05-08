import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;

public class HospitalSystem extends JFrame {

    // Modern Color Palette
    private final Color BG_DARK      = new Color(15, 23, 42);   // Slate 900
    private final Color SIDEBAR_BG   = new Color(30, 41, 59);   // Slate 800
    private final Color ACCENT_COLOR = new Color(99, 102, 241); // Indigo 500
    private final Color CARD_BG      = new Color(51, 65, 85);   // Slate 700
    private final Color TEXT_WHITE   = new Color(248, 250, 252);
    private final Color TEXT_DIM     = new Color(148, 163, 184);

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContent = new JPanel(cardLayout);
    private DefaultTableModel tableModel;

    public HospitalSystem() {
        setTitle("🏥 HMS - Premium Management System");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Setup UI
        setLayout(new BorderLayout());
        
        // 1. Create Sidebar
        add(createSidebar(), BorderLayout.WEST);
        
        // 2. Create Content Area
        mainContent.setBackground(BG_DARK);
        mainContent.add(createDashboard(), "DASH");
        mainContent.add(createAddPatientView(), "ADD");
        mainContent.add(createTableView(), "LIST");
        
        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

        JLabel logo = new JLabel("🏥 HMS PRO");
        logo.setFont(new Font("Inter", Font.BOLD, 22));
        logo.setForeground(ACCENT_COLOR);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(50));

        // Navigation Buttons
        sidebar.add(createNavButton("🏠  Dashboard", "DASH"));
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(createNavButton("➕  Add Patient", "ADD"));
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(createNavButton("👤  Patient List", "LIST"));

        sidebar.add(Box.createVerticalGlue());
        
        JLabel version = new JLabel("v2.0 - Premium Edition");
        version.setForeground(TEXT_DIM);
        version.setFont(new Font("SansSerif", Font.ITALIC, 11));
        version.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(version);

        return sidebar;
    }

    private JPanel createDashboard() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 30));
        panel.setBackground(BG_DARK);

        panel.add(createStatCard("Total Patients", "1,402", ACCENT_COLOR));
        panel.add(createStatCard("Available Beds", "24", new Color(245, 158, 11))); // Amber
        panel.add(createStatCard("Doctors On Call", "12", new Color(16, 185, 129))); // Emerald

        return panel;
    }

    private JPanel createAddPatientView() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel head = new JLabel("Register New Patient");
        head.setFont(new Font("SansSerif", Font.BOLD, 24));
        head.setForeground(TEXT_WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(head, gbc);

        JTextField nameF = new JTextField(20);
        JTextField ageF  = new JTextField(20);
        JButton saveBtn = new JButton("SAVE RECORD");
        saveBtn.setBackground(ACCENT_COLOR);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 14));

        gbc.gridwidth = 1; gbc.gridy = 1; panel.add(createLabel("Full Name:"), gbc);
        gbc.gridx = 1; panel.add(nameF, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(createLabel("Patient Age:"), gbc);
        gbc.gridx = 1; panel.add(ageF, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; panel.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            if(!nameF.getText().isEmpty()){
                tableModel.addRow(new String[]{String.valueOf(tableModel.getRowCount()+1), nameF.getText(), ageF.getText(), "Pending"});
                JOptionPane.showMessageDialog(this, "Patient Registered!");
                nameF.setText(""); ageF.setText("");
            }
        });

        return panel;
    }

    private JPanel createTableView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] cols = {"ID", "Patient Name", "Age", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        table.setBackground(SIDEBAR_BG);
        table.setForeground(TEXT_WHITE);
        table.setRowHeight(35);
        table.setSelectionBackground(ACCENT_COLOR);
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // --- HELPER METHODS ---
    private JButton createNavButton(String text, String target) {
        JButton b = new JButton(text);
        b.setForeground(TEXT_WHITE);
        b.setBackground(SIDEBAR_BG);
        b.setFont(new Font("SansSerif", Font.PLAIN, 15));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(200, 45));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        b.addActionListener(e -> cardLayout.show(mainContent, target));
        return b;
    }

    private JPanel createStatCard(String title, String val, Color topColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(220, 120));
        card.setBackground(SIDEBAR_BG);
        card.setBorder(BorderFactory.createMatteBorder(4, 0, 0, 0, topColor));

        JLabel l1 = new JLabel(title, SwingConstants.CENTER);
        l1.setForeground(TEXT_DIM);
        JLabel l2 = new JLabel(val, SwingConstants.CENTER);
        l2.setFont(new Font("SansSerif", Font.BOLD, 30));
        l2.setForeground(TEXT_WHITE);

        card.add(l1, BorderLayout.NORTH);
        card.add(l2, BorderLayout.CENTER);
        return card;
    }

    private JLabel createLabel(String txt) {
        JLabel l = new JLabel(txt);
        l.setForeground(TEXT_DIM);
        return l;
    }

    public static void main(String[] args) {
        // Modern look for Windows/Linux
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new HospitalSystem().setVisible(true));
    }
}