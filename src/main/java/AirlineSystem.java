import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AirlineSystem {
    private static final LocalDate MIN_TRAVEL_DATE = LocalDate.of(2027, 1, 1);

    private List<Flight> flights = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private int nextBookingId = 1;

    public void addFlight(Flight f) { flights.add(f); }
    public List<Flight> getFlights() { return flights; }
    public List<Booking> getBookings() { return bookings; }

    public List<Flight> searchFlights(String origin, String destination) throws FlightNotFoundException {
        List<Flight> result = new ArrayList<>();
        for (Flight f : flights) {
            boolean okFrom = origin.isEmpty() || f.getOrigin().equalsIgnoreCase(origin);
            boolean okTo = destination.isEmpty() || f.getDestination().equalsIgnoreCase(destination);
            if (okFrom && okTo) result.add(f);
        }
        if (result.isEmpty()) throw new FlightNotFoundException("No flights found");
        return result;
    }

    public void sortFlights(List<Flight> list, Comparator<Flight> cmp) {
        SortUtil.sort(list, cmp);
    }

    public Booking bookSeat(Passenger p, Flight f, String seatNumber, PaymentMethod payment) throws AirlineException {
        return bookSeat(p, f, seatNumber, MIN_TRAVEL_DATE, payment);
    }

    public Booking bookSeat(Passenger p, Flight f, String seatNumber,
                            LocalDate travelDate, PaymentMethod payment) throws AirlineException {
        LocalDate validDate = travelDate != null ? travelDate : MIN_TRAVEL_DATE;
        if (validDate.isBefore(MIN_TRAVEL_DATE)) {
            throw new InvalidInputException("Travel date cannot be before " + MIN_TRAVEL_DATE);
        }

        Seat seat = f.findSeat(seatNumber);
        if (seat == null) throw new InvalidInputException("Seat not found");
        if (seat.isBooked()) throw new SeatAlreadyBookedException(seatNumber);

        for (Booking existing : bookings) {
            if (!existing.isCancelled()
                    && existing.getFlight().getFlightNumber().equals(f.getFlightNumber())
                    && existing.getSeat().getSeatNumber().equals(seatNumber)
                    && existing.getTravelDate().equals(validDate)) {
                throw new SeatAlreadyBookedException(seatNumber);
            }
        }

        double price = f.calculatePrice(seat);
        payment.pay(price);          // throws PaymentFailedException if payment fails
        seat.book();
        Booking b = new Booking(nextBookingId++, p, f, seat, validDate, price, payment);
        bookings.add(b);
        return b;
    }

    public void cancelBooking(int id) throws InvalidInputException {
        for (Booking b : bookings) {
            if (b.getId() == id) { b.cancel(); return; }
        }
        throw new InvalidInputException("Booking " + id + " not found");
    }
}