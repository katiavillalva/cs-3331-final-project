import java.util.Locale;
/**
 * Represents a customer in the system with a budget, membership status, and car purchase counts. Extends {@link User}.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 3.0
 * @since November 25, 2026
 */
public class Customer extends User {
    /** The number of cars purchased from the dealership, default 0 */
    private int numCarsPurchased = 0;

    /** The amount of funds available in the system, default 0.0 */
    private double moneyAvailable = 0.0;

    /** Whether the customer is a member of the dealership, default false*/
    private boolean isMember = false;

    /**
     * Constructs a new Customer with personal and login details.
     * 
     * @param firstNameIn the customer's first name
     * @param lastNameIn  the customer's last name
     * @param userIdIn    the customer's unique ID
     * @param usernameIn  the customer's login username
     * @param passwordIn  the customer's password
     */
    public Customer(String firstNameIn, String lastNameIn, int userIdIn, String usernameIn, String passwordIn) {
        super(firstNameIn, lastNameIn, userIdIn, "customer", usernameIn, passwordIn);
    }

    /** Set the customer's membership status 
     * @param isMember true to activate membership, false otherwise */
    public void setIsMember(boolean isMember) { this.isMember = isMember; }

    /** Sets the number of cars purchased by the customer 
     * @param numIn the number of cars bought at the dealership  */
    public void setNumCarsPurchased(int numIn) { this.numCarsPurchased = numIn; }

    /** Get the number of cars purchased by the customer 
     * @return total count of cars purchased */
    public int getNumCarsPurchased() { return this.numCarsPurchased; }

    /** Get the customer's membership status
     *  @return true if customer is a member, false otherwise */
    public boolean getIsMember() { return this.isMember; }

    /** Get the customer's total available funds 
    * @return current available account balance */
    public double getMoneyAvailable() { return this.moneyAvailable; }


    /**
     * Adds funds to the account balance
     * 
     * @param amountIn dollar amount to add (positive) 
     * @return true if balance updated successfully, false otherwise
     */
    public boolean addFunds(double amountIn) {
        if (!(amountIn > 0)){
            return false;
        } 
        this.moneyAvailable = this.moneyAvailable + amountIn;
        return true;
    }

    /**
     * Deducts funds from the account balance 
     * 
     * @param amountIn dollar amount to remove (positive) 
     * @throws InsufficientFundsException if the balance is less than the amount to deduct
     * @return true if balance updated successfully, false otherwise 
     */
    public boolean deductFunds(double amountIn) throws InsufficientFundsException{
        if (!(amountIn > 0)){
            return false;
        } else if (this.moneyAvailable < amountIn) {
            throw new InsufficientFundsException(amountIn, this.moneyAvailable);
        }
        this.moneyAvailable = this.moneyAvailable - amountIn;
        return true;
    }

    /** Adds one car to the customer's car count */
    public void incrementNumCarsPurchased() {
        this.numCarsPurchased++;
    }

    /** Customer details as a String 
     * @return the formatted String containing the customer's attribute values
     */
    @Override
    public String toString() {
        return  String.format("%-5s %-15s %-15s %-15s %-15s %-13s %-10s %-8s",
            this.id, this.firstName, this.lastName, this.username, this.moneyAvailable, this.isMember, this.userType);
    }

    /**
     * Returns this customer's data as one row of the users CSV file.
     *
     * @return the comma-separated row
     */
    @Override
    public String toCsvRow() {
        return String.format(Locale.US, "%d,%s,%s,%.2f,%d,%s,%s,%s,Customer",
                this.id, this.firstName, this.lastName, this.moneyAvailable, this.numCarsPurchased,
                (this.isMember ? "TRUE" : "FALSE"), this.username, this.password);
    }
}