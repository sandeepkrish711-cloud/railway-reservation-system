package railway;

class Train {
    int trainNo;
    String name;
    int totalSeats;
    int availableSeats;
    int waitingList;

    Train(int trainNo, String name, int seats) {
        this.trainNo = trainNo;
        this.name = name;
        this.totalSeats = seats;
        this.availableSeats = seats;
        this.waitingList = 0;
    }

    void display() {
        System.out.println(trainNo + " - " + name +
                " | Available: " + availableSeats +
                " | WL: " + waitingList);
    }
}
