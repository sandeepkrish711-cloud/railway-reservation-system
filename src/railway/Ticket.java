package railway;

class Ticket {
    int id;
    Passenger passenger;
    Train train;
    String status;

    Ticket(int id, Passenger p, Train t, String status) {
        this.id = id;
        this.passenger = p;
        this.train = t;
        this.status = status;
    }

    void display() {
        System.out.println("Ticket ID: " + id);
        System.out.println("Name: " + passenger.name);
        System.out.println("Train: " + train.name);
        System.out.println("Status: " + status);
    }
}
