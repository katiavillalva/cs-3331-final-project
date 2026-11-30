/**
 * Custom exception thrown when a customer attempts exceeding their available account balance.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.5
 * @since November 25, 2026
 */
public class InsufficientFundsException extends Exception {
    /** The amount required by the purchase */
    private final double requiredAmount;

    /** The funds available for the purchase */
    private final double availableAmount;

    /**
     * Constructs an InsufficientFundsException with a detailed message and transaction amounts.
     * 
     * @param message         error explanation message
     * @param requiredAmount  the total cost or transaction amount attempted
     * @param availableAmount the customer's available balance at time of failure
     */
    public InsufficientFundsException(String message, double requiredAmount, double availableAmount) {
        super(message);
        this.requiredAmount = requiredAmount;
        this.availableAmount = availableAmount;
    }

    /**
     * Constructs an InsufficientFundsException with default formatted message.
     * 
     * @param requiredAmount  the total cost attempted
     * @param availableAmount the available account balance
     */
    public InsufficientFundsException(double requiredAmount, double availableAmount) {
        this(String.format("Transaction rejected: Required total $%.2f exceeds available balance $%.2f.", 
              requiredAmount, availableAmount), requiredAmount, availableAmount);
    }

    /** @return the total transaction cost attempted */
    public double getRequiredAmount() {
        return this.requiredAmount;
    }

    /** @return the available account balance */
    public double getAvailableAmount() {
        return this.availableAmount;
    }
}