package railway;

import java.util.*;
import java.sql.*;

public class Main {

    static ArrayList<Train> trains = new ArrayList<>();
    static ArrayList<Ticket> tickets = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static int ticketId = 1;

    public static void main(String[] args) {

        trains.add(new Train(101, "Express", 2));
        trains.add(new Train(102, "Superfast", 1));

        while (true) {
            System.out.println("\n1. View Trains");
            System.out.println("2. Book Ticket");
            System.out.println("3. Cancel Ticket");
            System.out.println("4. View Tickets");
            System.out.println("5. Exit");

            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> viewTrains();
                case 2 -> bookTicket();
                case 3 -> cancelTicket();
                case 4 -> viewTickets();
                case 5 -> System.exit(0);
            }
        }
    }

    static void viewTrains() {
        for (Train t : trains) {
            t.display();
        }
    }

    static void bookTicket() {
        System.out.print("Enter Train No: ");
        int no = sc.nextInt();
        sc.nextLine();

        Train selected = null;
        for (Train t : trains) {
            if (t.trainNo == no) {
                selected = t;
                break;
            }
        }

        if (selected == null) {
            System.out.println("Train not found!");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();

        Passenger p = new Passenger(name, age);
        Ticket t;

        if (selected.availableSeats > 0) {
            selected.availableSeats--;
            t = new Ticket(ticketId++, p, selected, "CONFIRMED");
            tickets.add(t);
            System.out.println("Ticket Confirmed!");
        } else {
            selected.waitingList++;
            t = new Ticket(ticketId++, p, selected, "WAITING");
            tickets.add(t);

            double prediction = predictChance(selected);

            System.out.println("Added to Waiting List!");
            System.out.println("Chance of Confirmation: " + prediction + "%");
        }

        t.display();

        // 🔥 DATABASE INSERT CODE
        try {
            Connection con = DBConnection.getConnection();

            String query = "INSERT INTO tickets(name, age, train_no, status) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setInt(3, selected.trainNo);
            ps.setString(4, t.status);

            ps.executeUpdate();

            System.out.println("Data inserted into DB ✅");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void cancelTicket() {
        System.out.print("Enter Ticket ID: ");
        int id = sc.nextInt();

        Iterator<Ticket> it = tickets.iterator();

        while (it.hasNext()) {
            Ticket t = it.next();

            if (t.id == id) {
                if (t.status.equals("CONFIRMED")) {
                    t.train.availableSeats++;

                    for (Ticket wl : tickets) {
                        if (wl.train == t.train && wl.status.equals("WAITING")) {
                            wl.status = "CONFIRMED";
                            wl.train.waitingList--;
                            wl.train.availableSeats--;
                            break;
                        }
                    }
                } else {
                    t.train.waitingList--;
                }

                it.remove();
                System.out.println("Ticket Cancelled!");
                return;
            }
        }

        System.out.println("Ticket not found!");
    }

    static void viewTickets() {
        for (Ticket t : tickets) {
            t.display();
            System.out.println("----------------");
        }
    }

    static double predictChance(Train t) {
        if (t.waitingList == 0) return 100;
        return (double) t.availableSeats / (t.waitingList + 1) * 100;
    }
}