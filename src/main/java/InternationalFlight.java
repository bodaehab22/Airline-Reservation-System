public class InternationalFlight extends Flight {
    public InternationalFlight(String no, String from, String to, String time, int duration, double price) {
        super(no, from, to, time, duration, price);
    }
    @Override public double calculatePrice(Seat seat) { return getBasePrice() * seat.getMultiplier() * 1.15 + 50; } // 15% tax + airport fee
    @Override public String getFlightType() { return "International"; }
}
