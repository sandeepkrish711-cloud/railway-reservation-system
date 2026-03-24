package railway;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginUI {

    public static void main(String[] args) {

        JFrame frame = new JFrame("Railway Login");
        frame.setSize(400, 300);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        JLabel title = new JLabel("Railway Login");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(120, 20, 200, 30);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 80, 100, 30);

        JTextField userText = new JTextField();
        userText.setBounds(150, 80, 150, 30);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 100, 30);

        JPasswordField passText = new JPasswordField();
        passText.setBounds(150, 120, 150, 30);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(50, 180, 100, 30);

        JButton registerBtn = new JButton("Create Account");
        registerBtn.setBounds(170, 180, 150, 30);

        // LOGIN
        loginBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();

                String query = "SELECT * FROM users WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(query);

                ps.setString(1, userText.getText());
                ps.setString(2, new String(passText.getPassword()));

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(frame, "Login Successful ✅");

                    new BookingUI();   // 👉 OPEN NEXT SCREEN
                    frame.dispose();

                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid Login ❌");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // REGISTER
        registerBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();

                String query = "INSERT INTO users(username, password) VALUES (?, ?)";
                PreparedStatement ps = con.prepareStatement(query);

                ps.setString(1, userText.getText());
                ps.setString(2, new String(passText.getPassword()));

                ps.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Account Created 🎉");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        panel.add(title);
        panel.add(userLabel);
        panel.add(userText);
        panel.add(passLabel);
        panel.add(passText);
        panel.add(loginBtn);
        panel.add(registerBtn);

        frame.add(panel);
        frame.setVisible(true);
    }
}