package bank;

/** Thrown when a withdrawal or transfer exceeds the available balance. */
public class InsufficientFundsException extends Exception {
    private static final long serialVersionUID = 1L;
    public InsufficientFundsException(String message) { super(message); }
}
