import javax.swing.*;  // For GUI components
import java.awt.*;      // For layouts and styling
import java.awt.event.*; // For handling button clicks
import java.util.*;      // For using HashMap and other utilities

public class warehouse_management extends JFrame {

    // ---------- Mock "database" using HashMaps ----------
    private static Map<String, String> users = new HashMap<>(); // Stores username -> password
    private static Map<String, String> roles = new HashMap<>(); // Stores username -> role
    private static Map<String, Integer> inventory = new HashMap<>(); // Item name -> quantity
    private static Map<String, Integer> deliveries = new HashMap<>(); // Delivery item -> quantity

    // ---------- Main layout (CardLayout switches between screens) ----------
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    // ---------- Constructor: sets up the GUI ----------
    public warehouse_management() {
        setTitle("Warehouse Management System");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window on screen

        // ---------- Create some test users ----------
        users.put("admin", "1234");
        roles.put("admin", "Warehouse Administrator");

        users.put("driver", "1234");
        roles.put("driver", "Delivery Driver");

        users.put("user", "1234");
        roles.put("user", "Regular User");

        // ---------- Example inventory and deliveries ----------
        inventory.put("Cola", 120);
        inventory.put("Lemonade", 85);
        inventory.put("Water", 200);

        deliveries.put("Cola", 50);
        deliveries.put("Lemonade", 30);

        // ---------- Create all panels ----------
        JPanel loginPanel = createLoginPanel();
        JPanel adminPanel = createAdminPanel();
        JPanel driverPanel = createDriverPanel();
        JPanel userPanel = createUserPanel();

        // Add all panels to mainPanel with "names" to switch between
        mainPanel.add(loginPanel, "Login");
        mainPanel.add(adminPanel, "Admin");
        mainPanel.add(driverPanel, "Driver");
        mainPanel.add(userPanel, "User");

        // Add the main panel to the frame
        add(mainPanel);

        // Show the login screen first
        cardLayout.show(mainPanel, "Login");
    }

    // ---------- LOGIN PANEL ----------
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout()); // Flexible layout for form-style inputs
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Padding between components

        // GUI components
        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JButton loginBtn = new JButton("Login");
        JLabel messageLabel = new JLabel("");

        // ---------- Add components to panel ----------
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(userLabel, gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(passLabel, gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(loginBtn, gbc);

        gbc.gridy = 3;
        panel.add(messageLabel, gbc);

        // ---------- Button Action: Verify login ----------
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            // Check credentials
            if (users.containsKey(username) && users.get(username).equals(password)) {
                String role = roles.get(username);
                messageLabel.setText("Welcome, " + role);

                // Redirect user to their role's screen
                switch (role) {
                    case "Warehouse Administrator":
                        cardLayout.show(mainPanel, "Admin");
                        break;
                    case "Delivery Driver":
                        cardLayout.show(mainPanel, "Driver");
                        break;
                    case "Regular User":
                        cardLayout.show(mainPanel, "User");
                        break;
                }
            } else {
                messageLabel.setText("Invalid login!");
            }
        });

        return panel;
    }

    // ---------- ADMIN PANEL ----------
    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Text area for displaying inventory
        JTextArea inventoryArea = new JTextArea();
        inventoryArea.setEditable(false);

        // Buttons and input fields
        JButton refreshBtn = new JButton("View Inventory");
        JButton restockBtn = new JButton("Restock Selected Item");
        JComboBox<String> itemSelect = new JComboBox<>(inventory.keySet().toArray(new String[0]));
        JTextField quantityField = new JTextField(5);

        // Top panel for controls
        JPanel topPanel = new JPanel();
        topPanel.add(refreshBtn);
        topPanel.add(new JLabel("Item:"));
        topPanel.add(itemSelect);
        topPanel.add(new JLabel("Qty:"));
        topPanel.add(quantityField);
        topPanel.add(restockBtn);

        // ---------- Show inventory when "View Inventory" is clicked ----------
        refreshBtn.addActionListener(e -> {
            inventoryArea.setText("");
            for (String item : inventory.keySet()) {
                inventoryArea.append(item + ": " + inventory.get(item) + " units\n");
            }
        });

        // ---------- Restock item when button is clicked ----------
        restockBtn.addActionListener(e -> {
            try {
                String item = (String) itemSelect.getSelectedItem();
                int qty = Integer.parseInt(quantityField.getText());
                inventory.put(item, inventory.get(item) + qty);
                JOptionPane.showMessageDialog(panel, "Restocked " + item + " by " + qty + " units.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Invalid input!");
            }
        });

        // Add components to main panel
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(inventoryArea), BorderLayout.CENTER);

        return panel;
    }

    // ---------- DRIVER PANEL ----------
    private JPanel createDriverPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea deliveryArea = new JTextArea();
        deliveryArea.setEditable(false);
        JButton refreshBtn = new JButton("View Deliveries");

        // ---------- Show deliveries when clicked ----------
        refreshBtn.addActionListener(e -> {
            deliveryArea.setText("");
            for (String item : deliveries.keySet()) {
                deliveryArea.append(item + ": " + deliveries.get(item) + " units\n");
            }
        });

        // Add components
        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(deliveryArea), BorderLayout.CENTER);
        return panel;
    }

    // ---------- USER PANEL ----------
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea orderArea = new JTextArea();
        orderArea.setEditable(false);

        // Controls for ordering
        JButton viewBtn = new JButton("View Available Drinks");
        JComboBox<String> drinkSelect = new JComboBox<>(inventory.keySet().toArray(new String[0]));
        JTextField qtyField = new JTextField(5);
        JButton orderBtn = new JButton("Place Order");

        JPanel topPanel = new JPanel();
        topPanel.add(viewBtn);
        topPanel.add(new JLabel("Drink:"));
        topPanel.add(drinkSelect);
        topPanel.add(new JLabel("Qty:"));
        topPanel.add(qtyField);
        topPanel.add(orderBtn);

        // ---------- Display current stock ----------
        viewBtn.addActionListener(e -> {
            orderArea.setText("");
            for (String item : inventory.keySet()) {
                orderArea.append(item + ": " + inventory.get(item) + " units\n");
            }
        });

        // ---------- Handle placing an order ----------
        orderBtn.addActionListener(e -> {
            try {
                String item = (String) drinkSelect.getSelectedItem();
                int qty = Integer.parseInt(qtyField.getText());

                if (inventory.get(item) >= qty) {
                    inventory.put(item, inventory.get(item) - qty);
                    JOptionPane.showMessageDialog(panel, "Order placed for " + qty + " " + item + "(s)!");
                } else {
                    JOptionPane.showMessageDialog(panel, "Not enough stock!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Invalid input!");
            }
        });

        // Add components to the main user panel
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(orderArea), BorderLayout.CENTER);
        return panel;
    }

    // ---------- Main method ----------
    public static void main(String[] args) {
        // Run GUI safely on the Swing event thread
        SwingUtilities.invokeLater(() -> new warehouse_management().setVisible(true));
    }
}