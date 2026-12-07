import java.util.Random;

/**
 * Simulates a payment gateway. No real money is charged; it only validates the
 * details the user typed and generates a transaction ID.
 */
public class PaymentProcessor {

    /** Result of a simulated payment. */
    public static class PaymentResult {
        private final boolean success;
        private final String transactionId;
        private final String message;
        private final String method;

        PaymentResult(boolean success, String transactionId, String message, String method) {
            this.success = success;
            this.transactionId = transactionId;
            this.message = message;
            this.method = method;
        }

        public boolean isSuccess() { return success; }
        public String getTransactionId() { return transactionId; }
        public String getMessage() { return message; }
        public String getMethod() { return method; }
    }

    private final Random random = new Random();

    public PaymentResult payByCard(double amount, String cardNumber, String expiry, String cvv) {
        String digits = cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{16}")) {
            return fail("Card number must have 16 digits.");
        }
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return fail("Expiry must be in MM/YY format.");
        }
        if (!cvv.matches("\\d{3}")) {
            return fail("CVV must be 3 digits.");
        }
        simulateProcessing();
        return ok(amount, "Card ending " + digits.substring(12), "CARD-" + digits.substring(12));
    }

    public PaymentResult payByUpi(double amount, String upiId) {
        if (!upiId.matches("[\\w.\\-]+@[\\w]+")) {
            return fail("UPI ID must look like name@bank.");
        }
        simulateProcessing();
        return ok(amount, "UPI " + upiId, "UPI");
    }

    /** Simulates a refund back to the original payment method. */
    public String refund(String originalTransactionId, double amount) {
        simulateProcessing();
        return "RFD" + originalTransactionId.substring(3);
    }

    private PaymentResult ok(double amount, String source, String method) {
        String txn = "TXN" + (100000 + random.nextInt(900000));
        return new PaymentResult(true, txn,
                String.format("Payment of Rs. %.2f received from %s.", amount, source), method);
    }

    private PaymentResult fail(String reason) {
        return new PaymentResult(false, null, "Payment failed: " + reason, null);
    }

    private void simulateProcessing() {
        System.out.print("Processing payment");
        for (int i = 0; i < 3; i++) {
            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.print(".");
        }
        System.out.println();
    }
}
