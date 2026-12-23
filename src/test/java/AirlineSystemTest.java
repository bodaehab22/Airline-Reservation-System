import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class AirlineSystemTest {
    private AirlineSystem system;
    private Flight dubai;
    private Passenger ali;

    @BeforeEach
    void setUp() throws Exception {
        system = new AirlineSystem();
        dubai = new InternationalFlight("EG200", "Cairo", "Dubai", "14:30", 240, 5000);
        system.addFlight(new DomesticFlight("EG100", "Cairo", "Aswan", "09:00", 90, 1000));
        system.addFlight(dubai);
        system.addFlight(new InternationalFlight("EG201", "Cairo", "London", "11:00", 300, 9000));
        ali = new Passenger("Ali", "ali@mail.com");
    }

    @Test
    void priceDependsOnFlightTypeAndSeat() {   // polymorphism
        assertEquals(11550.0, dubai.calculatePrice(dubai.findSeat("B1")), 0.001);
        assertEquals(5800.0, dubai.calculatePrice(dubai.findSeat("E1")), 0.001);
        Flight aswan = system.getFlights().get(0);
        assertEquals(1050.0, aswan.calculatePrice(aswan.findSeat("E1")), 0.001);
    }

    @Test
    void bookingTheSameSeatTwiceFails() throws Exception {
        system.bookSeat(ali, dubai, "B1", new CashPayment());
        assertThrows(SeatAlreadyBookedException.class,
                () -> system.bookSeat(ali, dubai, "B1", new CashPayment()));
    }

    @Test
    void badCardFailsAndSeatStaysFree() {
        assertThrows(PaymentFailedException.class,
                () -> system.bookSeat(ali, dubai, "E1", new CreditCardPayment("123")));
        assertFalse(dubai.findSeat("E1").isBooked());
    }

    @Test
    void cancelFreesSeatAndSecondCancelFails() throws Exception {
        Booking b = system.bookSeat(ali, dubai, "E2", new CashPayment());
        assertTrue(dubai.findSeat("E2").isBooked());
        system.cancelBooking(b.getId());
        assertFalse(dubai.findSeat("E2").isBooked());
        assertThrows(InvalidInputException.class, () -> system.cancelBooking(b.getId()));
    }

    @Test
    void searchWithNoResultFails() throws Exception {
        assertEquals(1, system.searchFlights("Cairo", "Dubai").size());
        assertThrows(FlightNotFoundException.class, () -> system.searchFlights("Rome", ""));
    }

    @Test
    void genericSortOrdersFlights() {
        List<Flight> list = new ArrayList<>(system.getFlights());
        system.sortFlights(list, Comparator.comparingInt(Flight::getDurationMinutes).reversed());
        assertEquals("EG201", list.get(0).getFlightNumber());
        SortUtil.sort(list);   // natural order = by price
        assertEquals("EG100", list.get(0).getFlightNumber());
    }

    @Test
    void invalidPassengerIsRejected() {
        assertThrows(InvalidInputException.class, () -> new Passenger("", "a@b.com"));
        assertThrows(InvalidInputException.class, () -> new Passenger("Sara", "no-at-sign"));
    }
}
