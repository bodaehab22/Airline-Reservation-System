public class EconomySeat extends Seat {
    public EconomySeat(String seatNumber) { super(seatNumber); }
    @Override public double getMultiplier() { return 1.0; }
    @Override public String getSeatType() { return "Economy"; }
}
