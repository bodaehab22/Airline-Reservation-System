public class SeatAlreadyBookedException extends AirlineException {
    private static final long serialVersionUID = 1L;
    public SeatAlreadyBookedException(String seat) { super("Seat " + seat + " is already booked"); }
}
