public abstract class Seat {
    private String seatNumber;
    private boolean booked;

    public Seat(String seatNumber) { this.seatNumber = seatNumber; }

    public abstract double getMultiplier();
    public abstract String getSeatType();

    public String getSeatNumber() { return seatNumber; }
    public boolean isBooked() { return booked; }
    public void book() { booked = true; }
    public void release() { booked = false; }
}
