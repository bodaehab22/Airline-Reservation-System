import java.time.LocalDate;

public class Booking {
    private int id;
    private Passenger passenger;
    private Flight flight;
    private Seat seat;
    private LocalDate travelDate;
    private double paidAmount;
    private PaymentMethod payment;
    private boolean cancelled;

    public Booking(int id, Passenger passenger, Flight flight, Seat seat,
                   double paidAmount, PaymentMethod payment) {
        this(id, passenger, flight, seat, LocalDate.of(2027, 1, 1), paidAmount, payment);
    }

    public Booking(int id, Passenger passenger, Flight flight, Seat seat,
                   LocalDate travelDate, double paidAmount, PaymentMethod payment) {
        this.id = id;
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
        this.travelDate = travelDate != null ? travelDate : LocalDate.of(2027, 1, 1);
        this.paidAmount = paidAmount;
        this.payment = payment;
    }

    public void cancel() throws InvalidInputException {
        if (cancelled) throw new InvalidInputException("Booking " + id + " is already cancelled");
        seat.release();
        payment.refund(paidAmount);
        cancelled = true;
    }

    public int getId() { return id; }
    public Passenger getPassenger() { return passenger; }
    public Flight getFlight() { return flight; }
    public Seat getSeat() { return seat; }
    public LocalDate getTravelDate() { return travelDate; }
    public double getPaidAmount() { return paidAmount; }
    public String getPaymentName() { return payment.getMethodName(); }
    public boolean isCancelled() { return cancelled; }
}