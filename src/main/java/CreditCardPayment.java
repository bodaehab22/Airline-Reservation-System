public class CreditCardPayment implements PaymentMethod {
    private String cardNumber;

    public CreditCardPayment(String cardNumber) { this.cardNumber = cardNumber; }

    @Override
    public void pay(double amount) throws PaymentFailedException {
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new PaymentFailedException("Invalid card number: it must be exactly 16 digits (numbers only)");
        }
    }

    @Override public void refund(double amount) { }
    @Override public String getMethodName() { return "Credit Card"; }
}