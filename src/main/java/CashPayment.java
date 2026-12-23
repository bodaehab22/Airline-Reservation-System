public class CashPayment implements PaymentMethod {
    @Override public void pay(double amount) { /* cash is always accepted */ }
    @Override public void refund(double amount) { }
    @Override public String getMethodName() { return "Cash"; }
}
