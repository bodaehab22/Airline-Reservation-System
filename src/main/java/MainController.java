import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MainController {
    private static final LocalDate MIN_TRAVEL_DATE = LocalDate.of(2027, 1, 1);

    private AirlineSystem system;
    private List<Flight> shown;   // flights currently displayed

    public MainController(AirlineSystem system) {
        this.system = system;
        this.shown = new ArrayList<>(system.getFlights());
    }

    public List<Flight> getShownFlights() { return shown; }
    public List<Booking> getBookings() { return system.getBookings(); }

    public void search(String from, String to) throws AirlineException {
        String safeFrom = from == null ? "" : from.trim();
        String safeTo = to == null ? "" : to.trim();
        shown = system.searchFlights(safeFrom, safeTo);
    }

    // 0 = price, 1 = departure time, 2 = duration
    public void sort(int criteria) {
        Comparator<Flight> cmp;
        if (criteria == 0) cmp = Comparator.comparingDouble(Flight::getBasePrice);
        else if (criteria == 1) cmp = Comparator.comparing(Flight::getDepartureTime);
        else cmp = Comparator.comparingInt(Flight::getDurationMinutes);
        system.sortFlights(shown, cmp);   // generic sort
    }

    public List<String> getFreeSeatLabels(Flight f) {
        List<String> labels = new ArrayList<>();
        for (Seat s : f.getSeats()) {
            if (!s.isBooked()) {
                labels.add(s.getSeatNumber() + " - " + s.getSeatType() + " - "
                        + String.format("%.2f", f.calculatePrice(s)));
            }
        }
        return labels;
    }

    public Booking book(Flight flight, String name, String email, String seatLabel,
                        boolean cash, String card) throws AirlineException {
        return book(flight, name, email, MIN_TRAVEL_DATE, seatLabel, cash, card);
    }

    public Booking book(Flight flight, String name, String email, LocalDate travelDate,
                        String seatLabel, boolean cash, String card) throws AirlineException {
        if (flight == null) throw new InvalidInputException("Please select a flight");
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim();
        if (cleanName.isEmpty()) throw new InvalidInputException("Passenger name is required");
        if (!cleanEmail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidInputException("Please enter a valid email address");
        }
        if (seatLabel == null || seatLabel.trim().isEmpty()) {
            throw new InvalidInputException("Please choose a seat");
        }

        LocalDate validDate = travelDate != null ? travelDate : MIN_TRAVEL_DATE;
        if (validDate.isBefore(MIN_TRAVEL_DATE)) {
            throw new InvalidInputException("Travel date cannot be before " + MIN_TRAVEL_DATE);
        }

        Passenger p = new Passenger(cleanName, cleanEmail);
        String seatNumber = seatLabel.split(" ")[0];
        PaymentMethod payment = cash
                ? new CashPayment()
                : new CreditCardPayment(card == null ? "" : card.trim());

        return system.bookSeat(p, flight, seatNumber, validDate, payment);
    }

    public void cancel(int bookingId) throws AirlineException {
        system.cancelBooking(bookingId);
    }
}