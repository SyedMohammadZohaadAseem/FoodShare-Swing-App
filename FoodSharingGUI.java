
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/* ================= USER ================= */
class User {

    private final String username;
    private final String password;
    private final String name;
    private final String email;

    public User(String username, String password, String name, String email) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}

/* ================= FOOD ITEM ================= */
class FoodItem {

    private final String type;
    private final int quantity;

    public FoodItem(String type, int quantity) {
        this.type = type;
        this.quantity = quantity;
    }

    public String getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }
}

/* ================= APPLICATION LOGIC ================= */
class FoodSharingApp {

    private final Map<String, User> users = new HashMap<>();
    private final Map<User, List<FoodItem>> donations = new HashMap<>();

    public boolean registerUser(String username, String password, String name, String email) {
        if (users.containsKey(username)) {
            return false;
        }
        users.put(username, new User(username, password, name, email));
        return true;
    }

    public User authenticate(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public void donateFood(User user, String type, int quantity) {
        donations.putIfAbsent(user, new ArrayList<>());
        donations.get(user).add(new FoodItem(type, quantity));
    }

    public String listDonations() {
        if (donations.isEmpty()) {
            return "No donations available.";
        }

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<User, List<FoodItem>> entry : donations.entrySet()) {
            User u = entry.getKey();
            sb.append("Donor: ").append(u.getName())
                    .append(" (").append(u.getEmail()).append(")\n");

            for (FoodItem f : entry.getValue()) {
                sb.append("  - ").append(f.getType())
                        .append(" : ").append(f.getQuantity()).append("\n");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}

/* ================= GUI ================= */
public class FoodSharingGUI {

    private static final FoodSharingApp app = new FoodSharingApp();
    private static User currentUser;

    public static void main(String[] args) {

        JFrame frame = new JFrame("Food Sharing App");
        frame.setSize(450, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(loginBtn);
        panel.add(registerBtn);

        frame.add(panel);
        frame.setVisible(true);

        /* ---------- LOGIN ---------- */
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            User user = app.authenticate(username, password);
            if (user != null) {
                currentUser = user;
                JOptionPane.showMessageDialog(frame, "Login Successful!");
                openDashboard(frame);
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid Username or Password");
            }
        });

        /* ---------- REGISTER ---------- */
        registerBtn.addActionListener(e -> openRegisterDialog(frame));
    }

    /* ================= REGISTER DIALOG ================= */
    private static void openRegisterDialog(JFrame frame) {

        JTextField u = new JTextField();
        JPasswordField p = new JPasswordField();
        JTextField n = new JTextField();
        JTextField e = new JTextField();

        Object[] fields = {
            "Username:", u,
            "Password:", p,
            "Name:", n,
            "Email:", e
        };

        int option = JOptionPane.showConfirmDialog(
                frame,
                fields,
                "Register",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {
            boolean success = app.registerUser(
                    u.getText(),
                    new String(p.getPassword()),
                    n.getText(),
                    e.getText()
            );

            if (success) {
                JOptionPane.showMessageDialog(frame, "Registration Successful!");
            } else {
                JOptionPane.showMessageDialog(frame, "Username already exists!");
            }
        }
    }

    /* ================= DASHBOARD ================= */
    private static void openDashboard(JFrame parent) {

        JFrame dashboard = new JFrame("Dashboard");
        dashboard.setSize(400, 200);
        dashboard.setLocationRelativeTo(parent);

        JButton donateBtn = new JButton("Donate Food");
        JButton listBtn = new JButton("List Donations");

        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.add(donateBtn);
        panel.add(listBtn);

        dashboard.add(panel);
        dashboard.setVisible(true);

        donateBtn.addActionListener(e -> {
            String type = JOptionPane.showInputDialog(dashboard, "Food Type:");
            String qtyStr = JOptionPane.showInputDialog(dashboard, "Quantity:");

            try {
                int qty = Integer.parseInt(qtyStr);
                app.donateFood(currentUser, type, qty);
                JOptionPane.showMessageDialog(dashboard, "Donation Successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dashboard, "Invalid Quantity!");
            }
        });

        listBtn.addActionListener(e
                -> JOptionPane.showMessageDialog(dashboard, app.listDonations())
        );
    }
}
