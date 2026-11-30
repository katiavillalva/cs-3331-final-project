/**
 * Represents a purchase invoice for a vehicle in the dealership system.
 * Records whether the purchase was later returned, and creates a string for nicely displaying the invoice.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 3.0
 * @since November 25, 2026
 */
public class Invoice {
    /** The unique invoice ID */
    private final int invoiceID;

    /** The dealership that sold the car */
    private final String dealershipName;

    /** The ID of the Customer who made the purchase */
    private final int customerId;

    /** The full name of the customer who made the purchase */
    private final String customerName;

    /** The ID of the car sold */
    private final int carSoldId;

    /** The type of the car sold */
    private final String carSoldType;

    /** The VIN of the car sold */
    private final String carSoldVIN;

    /** The car's base price */
    private final double basePrice;

    /** The amount discounted due to membership discount (0 if no discount was applied) */
    private final double membershipDiscount;

    /** The subtotal after applying the membership discount */
    private final double subtotal;

    /** The sales tax accrued on the purchase */
    private final double taxAmount;

    /** The total amount paid for the car */
    private final double totalPaid;

    /** Whether this car has been returned and refunded, default false */
    private boolean refunded = false;

    /** The ID to assign to the next created Invoice */
    private static int nextInvoiceId = 1;


    /**
     * Constructs an Invoice for a car purchase and assigns it the next invoice ID.
     *
     * @param dealershipNameIn the name of the dealership that sold the car
     * @param customerIdIn the ID of the customer who made the purchase
     * @param customerNameIn the full name of the customer who made the purchase
     * @param carIdIn the ID of the car sold
     * @param carTypeIn the type of the car sold
     * @param carVINIn the VIN of the car sold
     * @param basePriceIn the car's price before discount and tax
     * @param membershipDiscountIn the dollar amount discounted for membership (0 if none)
     * @param subtotalIn the price after the membership discount
     * @param taxAmountIn the sales tax charged
     * @param totalPaidIn the total amount paid, including tax
     */
    public Invoice(String dealershipNameIn, int customerIdIn, String customerNameIn,
                   int carIdIn, String carTypeIn, String carVINIn,
                   double basePriceIn, double membershipDiscountIn, double subtotalIn,
                   double taxAmountIn, double totalPaidIn) {
        this(nextInvoiceId, dealershipNameIn, customerIdIn, customerNameIn, carIdIn, carTypeIn, carVINIn,
             basePriceIn, membershipDiscountIn, subtotalIn, taxAmountIn, totalPaidIn, false);
    }

    /**
     * Constructs an Invoice from saved data, keeping its original ID and return status.
     * Moves the ID counter past this ID so new invoices never reuse it.
     *
     * @param invoiceIdIn the invoice's saved ID
     * @param dealershipNameIn the name of the dealership that sold the car
     * @param customerIdIn the ID of the customer who made the purchase
     * @param customerNameIn the full name of the customer who made the purchase
     * @param carIdIn the ID of the car sold
     * @param carTypeIn the type of the car sold
     * @param carVINIn the VIN of the car sold
     * @param basePriceIn the car's price before discount and tax
     * @param membershipDiscountIn the dollar amount discounted for membership (0 if none)
     * @param subtotalIn the price after the membership discount
     * @param taxAmountIn the sales tax charged
     * @param totalPaidIn the total amount paid, including tax
     * @param refundedIn true if the purchase has been returned, false otherwise
     */
    public Invoice(int invoiceIdIn, String dealershipNameIn, int customerIdIn, String customerNameIn,
                   int carIdIn, String carTypeIn, String carVINIn,
                   double basePriceIn, double membershipDiscountIn, double subtotalIn,
                   double taxAmountIn, double totalPaidIn, boolean refundedIn) {
        this.invoiceID = invoiceIdIn;
        this.dealershipName = dealershipNameIn;
        this.customerId = customerIdIn;
        this.customerName = customerNameIn;
        this.carSoldId = carIdIn;
        this.carSoldType = carTypeIn;
        this.carSoldVIN = carVINIn;
        this.basePrice = basePriceIn;
        this.membershipDiscount = membershipDiscountIn;
        this.subtotal = subtotalIn;
        this.taxAmount = taxAmountIn;
        this.totalPaid = totalPaidIn;
        this.refunded = refundedIn;
        nextInvoiceId = Math.max(nextInvoiceId, invoiceIdIn + 1);
    }

    /** @return the unique invoice ID */
    public int getInvoiceID() { return this.invoiceID; }

    /** @return the dealership that sold the car */
    public String getDealershipName() { return this.dealershipName; }

    /** @return the ID of the customer who made the purchase */
    public int getCustomerId() { return this.customerId; }

    /** @return the full name of the customer who made the purchase */
    public String getCustomerName() { return this.customerName; }

    /** @return the ID of the car sold */
    public int getCarSoldId() { return this.carSoldId; }

    /** @return the type of the car sold */
    public String getCarSoldType() { return this.carSoldType; }

    /** @return the VIN of the car sold */
    public String getCarSoldVIN() { return this.carSoldVIN; }

    /** @return the base retail price before discount and tax */
    public double getBasePrice() { return this.basePrice; }

    /** @return the dollar amount discounted for membership */
    public double getMembershipDiscount() { return this.membershipDiscount; }

    /** @return the price after applying membership discount */
    public double getSubtotal() { return this.subtotal; }

    /** @return the calculated state sales tax amount */
    public double getTaxAmount() { return this.taxAmount; }

    /** @return the total amount paid by the Customer, including tax */
    public double getTotalPaid() { return this.totalPaid; }

    /** @return true if this purchase has been returned, false otherwise */
    public boolean isReturned() { return this.refunded; }

    /**
     * Marks this purchase as returned
     * @throws IllegalStateException if the purchase has already been returned
     */
    public void markReturned() {
        if (this.refunded) {
            throw new IllegalStateException("Invoice " + this.invoiceID + " has already been returned.");
        }
        this.refunded = true;
    }

    /**
     * Returns a formatted invoice receipt containing the customer and vehicle details,
     * the sales amounts, and the return status
     * @return the Invoice as a formatted String
     */
    @Override
    public String toString() {
        String title = this.dealershipName.toUpperCase() + " PURCHASE INVOICE";
        int padding = Math.max(0, (Menu.WIDTH - title.length()) / 2);       // centres the title
        String discountLabel = String.format("Member Discount (%.0f%%):", CarDealership.getMembershipDiscount() * 100);
        String taxLabel = String.format("State Sales Tax (%.2f%%):", CarDealership.getSalesTaxRate() * 100);

        String invoice =
            "\n" + "=".repeat(Menu.WIDTH) +
            "\n" + " ".repeat(padding) + title +
            "\n" + "=".repeat(Menu.WIDTH) +
            "\n" + "Invoice ID:        " + this.invoiceID +
            "\n" + "Customer ID:       " + this.customerId +
            "\n" + "Customer Name:     " + this.customerName +
            "\n" + "-".repeat(Menu.WIDTH) +
            "\n" + "VEHICLE DETAILS:" +
            "\n" + "Car ID:            " + this.carSoldId +
            "\n" + "Car Type:          " + this.carSoldType +
            "\n" + "VIN:               " + this.carSoldVIN +
            "\n" + "-".repeat(Menu.WIDTH) +
            "\n" + String.format("%-26s%14s", "Base Retail Price:", String.format("$%,.2f", this.basePrice));

        if (this.membershipDiscount > 0) {
            invoice += "\n" + String.format("%-26s%14s", discountLabel, String.format("-$%,.2f", this.membershipDiscount))
                    + "\n" + String.format("%-26s%14s", "Discounted Subtotal:", String.format("$%,.2f", this.subtotal));
        }
        invoice += "\n" + String.format("%-26s%14s", taxLabel, String.format("+$%,.2f", this.taxAmount))
                + "\n" + "-".repeat(Menu.WIDTH)
                + "\n" + String.format("%-26s%14s", "TOTAL AMOUNT PAID:", String.format("$%,.2f", this.totalPaid));

        if (this.refunded) {
            invoice += "\n" + "-".repeat(Menu.WIDTH)
                    + "\n" + String.format("%-26s%14s", "RETURNED - REFUNDED:", String.format("$%,.2f", this.totalPaid));
        }

        invoice += "\n" + "=".repeat(Menu.WIDTH) + "\n";
        return invoice;
    }
}
