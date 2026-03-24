package railway;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BookingUI {

    JFrame frame;
    JTextField trainField, nameField, ageField, boardingField, destinationField, idField;

    BookingUI() {

        frame = new JFrame("Railway Reservation System");

        // Main Panel
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("Railway Booking System", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        // Fields
        trainField = new JTextField();
        nameField = new JTextField();
        ageField = new JTextField();
        boardingField = new JTextField();
        destinationField = new JTextField();
        idField = new JTextField();

        // Add fields
        panel.add(new JLabel("Train No:")); panel.add(trainField);
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Age:")); panel.add(ageField);
        panel.add(new JLabel("Boarding:")); panel.add(boardingField);
        panel.add(new JLabel("Destination:")); panel.add(destinationField);
        panel.add(new JLabel("Ticket ID:")); panel.add(idField);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new GridLayout(2, 3, 10, 10));

        JButton bookBtn = new JButton("Book");
        JButton viewBtn = new JButton("View");
        JButton cancelBtn = new JButton("Cancel");
        JButton searchBtn = new JButton("Search");
        JButton trainBtn = new JButton("Trains");

        // Button Colors
        bookBtn.setBackground(new Color(0, 153, 76));
        viewBtn.setBackground(new Color(0, 102, 204));
        cancelBtn.setBackground(new Color(204, 0, 0));
        searchBtn.setBackground(new Color(255, 153, 0));
        trainBtn.setBackground(new Color(102, 0, 153));

        for (JButton b : new JButton[]{bookBtn, viewBtn, cancelBtn, searchBtn, trainBtn}) {
            b.setForeground(Color.WHITE);
        }

        btnPanel.add(bookBtn);
        btnPanel.add(viewBtn);
        btnPanel.add(cancelBtn);
        btnPanel.add(searchBtn);
        btnPanel.add(trainBtn);

        // Add panels
        frame.setLayout(new BorderLayout());
        frame.add(title, BorderLayout.NORTH);
        frame.add(panel, BorderLayout.CENTER);
        frame.add(btnPanel, BorderLayout.SOUTH);

        // BOOK
        bookBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();
                int trainNo = Integer.parseInt(trainField.getText());

                ResultSet rs = con.createStatement()
                        .executeQuery("SELECT available_seats FROM trains WHERE train_no=" + trainNo);

                if (rs.next()) {
                    int seats = rs.getInt("available_seats");

                    if (seats > 0) {

                        PreparedStatement ps = con.prepareStatement(
                                "INSERT INTO tickets(name, age, train_no, status, boarding, destination) VALUES (?, ?, ?, ?, ?, ?)");

                        ps.setString(1, nameField.getText());
                        ps.setInt(2, Integer.parseInt(ageField.getText()));
                        ps.setInt(3, trainNo);
                        ps.setString(4, "CONFIRMED");
                        ps.setString(5, boardingField.getText());
                        ps.setString(6, destinationField.getText());

                        ps.executeUpdate();

                        con.createStatement().executeUpdate(
                                "UPDATE trains SET available_seats = available_seats - 1 WHERE train_no=" + trainNo);

                        JOptionPane.showMessageDialog(frame, "Ticket Booked 🎉");
                    } else {
                        JOptionPane.showMessageDialog(frame, "No Seats Available ❌");
                    }
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // VIEW
        viewBtn.addActionListener(e -> showTickets());

        // CANCEL
        cancelBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();
                int id = Integer.parseInt(idField.getText());

                int rows = con.createStatement()
                        .executeUpdate("DELETE FROM tickets WHERE id=" + id);

                JOptionPane.showMessageDialog(frame,
                        rows > 0 ? "Ticket Cancelled ❌" : "Not Found ⚠️");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // SEARCH
        searchBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();
                int id = Integer.parseInt(idField.getText());

                ResultSet rs = con.createStatement()
                        .executeQuery("SELECT * FROM tickets WHERE id=" + id);

                if (rs.next()) {
                    JOptionPane.showMessageDialog(frame,
                            "Name: " + rs.getString("name") +
                                    "\nTrain: " + rs.getInt("train_no") +
                                    "\nFrom: " + rs.getString("boarding") +
                                    "\nTo: " + rs.getString("destination"));
                } else {
                    JOptionPane.showMessageDialog(frame, "Not Found ❌");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // TRAINS
        trainBtn.addActionListener(e -> showTrains());

        frame.setSize(500, 500);
        frame.setVisible(true);
    }

    void showTickets() {
        JFrame tf = new JFrame("Tickets");

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Train", "From", "To"}, 0);

        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM tickets");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("train_no"),
                        rs.getString("boarding"),
                        rs.getString("destination")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        tf.add(new JScrollPane(new JTable(model)));
        tf.setSize(600, 300);
        tf.setVisible(true);
    }

    void showTrains() {
        JFrame tf = new JFrame("Trains");

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Train", "Name", "Type", "Available"}, 0);

        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM trains");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("train_no"),
                        rs.getString("train_name"),
                        rs.getString("train_type"),
                        rs.getInt("available_seats")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        tf.add(new JScrollPane(new JTable(model)));
        tf.setSize(600, 300);
        tf.setVisible(true);
    }
}