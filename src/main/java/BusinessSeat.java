public class BusinessSeat extends Seat {
    public BusinessSeat(String seatNumber) { super(seatNumber); }
    @Override public double getMultiplier() { return 2.0; }
    @Override public String getSeatType() { return "Business"; }
}
