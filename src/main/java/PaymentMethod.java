public interface PaymentMethod {
    void pay(double amount) throws PaymentFailedException;
    void refund(double amount);
    String getMethodName();
}
