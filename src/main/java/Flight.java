import java.util.ArrayList;
import java.util.List;

public abstract class Flight implements Comparable<Flight> {
    private String flightNumber;
    private String origin;
    private String destination;
    private String departureTime;
    private int durationMinutes;
    private double basePrice;
    private List<Seat> seats = new ArrayList<>();

    public Flight(String flightNumber, String origin, String destination,
                  String departureTime, int durationMinutes, double basePrice) {
        if (basePrice < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.durationMinutes = durationMinutes;
        this.basePrice = basePrice;
        for (int i = 1; i <= 6; i++) seats.add(new BusinessSeat("B" + i));
        for (int i = 1; i <= 18; i++) seats.add(new EconomySeat("E" + i));
    }

    public abstract double calculatePrice(Seat seat);
    public abstract String getFlightType();

    public void addSeat(Seat seat) {
        if (seat != null && findSeat(seat.getSeatNumber()) == null) {
            seats.add(seat);
        }
    }

    public Seat findSeat(String seatNumber) {
        for (Seat s : seats) {
            if (s.getSeatNumber().equals(seatNumber)) return s;
        }
        return null;
    }

    @Override
    public int compareTo(Flight other) {   // default order: by price
        return Double.compare(basePrice, other.basePrice);
    }

    public String getFlightNumber() { return flightNumber; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return departureTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getBasePrice() { return basePrice; }
    public List<Seat> getSeats() { return seats; }

    @Override
    public String toString() {
        return flightNumber + " " + origin + " -> " + destination;
    }
}