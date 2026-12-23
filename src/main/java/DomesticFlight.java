public class DomesticFlight extends Flight {
    public DomesticFlight(String no, String from, String to, String time, int duration, double price) {
        super(no, from, to, time, duration, price);
    }
    @Override public double calculatePrice(Seat seat) { return getBasePrice() * seat.getMultiplier() * 1.05; } // 5% tax
    @Override public String getFlightType() { return "Domestic"; }
}
