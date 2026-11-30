import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Represents a car dealership with an inventory of cars, users, and revenue from sales.
 * Gets and updates attributes, and manages car sales.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 4.0
 * @since November 27, 2026
 */
public class CarDealership {
    /** The official name of the car dealership business */
    private String name;

    /** Sorted map storing all invoices in the dealership with the unique invoice IDs as the keys and the Invoice objects as the values */
    private final Map<Integer, Invoice> invoices = new TreeMap<Integer, Invoice>();

    /** The total revenue made by the dealership from car sales, after discounts and refunds and not including sales tax */
    private double revenue = 0.0;

    /** The factory used to create Car objects based on their type. */
    private static final CarFactory CAR_FACTORY = new CarFactory();

    /** The factory used to create User objects based on their type. */
    private static final UserFactory USER_FACTORY = new UserFactory();

    /** The sales tax to apply to car sales. */
    private static final double SALES_TAX_RATE = 0.0625;

    /** The discount to apply to car sales to members */
    private static final double MEMBERSHIP_DISCOUNT = 0.10;

    /** The file storing all users */
    private static final String USERS_FILE = "user_data.csv";

    /** The file storing all cars */
    private static final String CARS_FILE = "car_data.csv";

    /** The file storing all invoices */
    private static final String INVOICES_FILE = "invoices.csv";

    /** Object for storing and managing cars in the dealership inventory */
    private final CarInventory inventory = new CarInventory(CAR_FACTORY);

    /** Object storing and managing all current users in the dealership */
    private final UserRegistry userRegistry = new UserRegistry(USER_FACTORY);

    /**
     * Constructs a new CarDealership with the specified name.
     *
     * @param nameIn official dealership name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public CarDealership(String nameIn) {
        setName(nameIn);
    }

    /**
     * Sets the name of the car dealership.
     *
     * @param nameIn the official dealership name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String nameIn) {
        if (nameIn == null || nameIn.isBlank()) {
            throw new IllegalArgumentException("Dealership name cannot be blank.");
        }
        this.name = nameIn;
    }

    /**
     * Gets the name of the dealership.
     *
     * @return the dealership name
     */
    public String getName() { return this.name; }

    /**
     * Gets the sales tax rate applied to every purchase.
     *
     * @return the sales tax rate as a decimal (0.0625 means 6.25%)
     */
    public static double getSalesTaxRate() { return SALES_TAX_RATE; }

    /**
     * Gets the discount rate given to members on every purchase.
     *
     * @return the membership discount rate as a decimal (0.10 means 10%)
     */
    public static double getMembershipDiscount() { return MEMBERSHIP_DISCOUNT; }

    /**
     * Gets the revenue of the dealership.
     *
     * @return the dollar amount of revenue from car sales
     */
    public double getRevenue() { return this.revenue; }

    /**
     * Gets all invoices in the dealership. The returned map cannot be modified.
     *
     * @return a read-only map of all invoices, keyed by invoice ID
     */
    public Map<Integer, Invoice> getInvoices() { return Collections.unmodifiableMap(this.invoices); }

    /** Gets the dealership's car inventory
    *  @return the car inventory */
    public CarInventory getInventory() { return this.inventory; }

    /** Gets the dealership's user registry
    *  @return the user registry */
    public UserRegistry getUserRegistry() { return this.userRegistry; }

    /** Creates a car from values entered by an admin and adds it to the inventory
     *  @return true if the car was added, false if its VIN is already in the inventory
     *  @throws IllegalArgumentException if any value is invalid */
    public boolean addCar(String carType, String model, String condition, String price, String color,
                          String capacity, String year, String mileage, String transmission,
                          String hasTurbo, String fuelType, String vin, String carsAvailable) {
        return this.inventory.add(CAR_FACTORY.createCar(carType, model, condition, price, color, capacity,
                year, mileage, transmission, hasTurbo, fuelType, vin, carsAvailable));
    }

    /** Creates a user from values entered in the program and adds them to the registry
     *  @return true if the user was added, false if the username is already taken
     *  @throws IllegalArgumentException if any value is invalid */
    public boolean addUser(String userType, String firstName, String lastName, String username,
                           String password, String moneyAvailable, String isMember) {
        return this.userRegistry.add(USER_FACTORY.createUser(userType, firstName, lastName, username,
                password, moneyAvailable, isMember));
    }

    /**
     * Processes a car purchase: calculates the price, charges the customer, updates stock,
     * and returns the invoice.
     *
     * @param customer the customer buying the car
     * @param car the car being bought
     * @return the invoice for the purchase
     * @throws IllegalArgumentException if customer or car is null
     * @throws IllegalStateException if the car is out of stock
     * @throws InsufficientFundsException if the customer cannot afford the total
     */
    public Invoice sellCar(Customer customer, Car car) throws InsufficientFundsException {
        validatePurchase(customer, car);

        double basePrice = car.getPrice();
        double discount = calculateDiscount(customer, basePrice);
        double subtotal = roundToCents(basePrice - discount);
        double taxAmount = calculateTax(subtotal);
        double total = roundToCents(subtotal + taxAmount);

        customer.deductFunds(total);                         // the only step that can fail, so it comes first
        car.setCarsAvailable(car.getCarsAvailable() - 1);
        customer.incrementNumCarsPurchased();
        this.revenue = roundToCents(this.revenue + subtotal);

        Invoice invoice = new Invoice(this.name,
                customer.getId(), customer.getFirstName() + " " + customer.getLastName(),
                car.getId(), car.getCarType(), car.getVIN(),
                basePrice, discount, subtotal, taxAmount, total);
        this.invoices.put(invoice.getInvoiceID(), invoice);
        return invoice;
    }

    /**
     * Checks that a purchase can start
     *
     * @param customer the customer buying the car
     * @param car the car being bought
     * @throws IllegalArgumentException if customer or car is null
     * @throws IllegalStateException if the car is out of stock
     */
    private void validatePurchase(Customer customer, Car car) {
        if (customer == null || car == null) {
            throw new IllegalArgumentException("Customer and car are required.");
        }
        if (car.getCarsAvailable() <= 0) {
            throw new IllegalStateException("This car is no longer available.");
        }
    }

    /**
     * Processes a car return: refunds the customer, restocks the car, and marks the invoice as returned.
     *
     * @param invoiceIdIn the ID of the invoice for the purchase being returned
     * @return the amount refunded to the customer
     * @throws IllegalArgumentException if no invoice has that ID
     * @throws IllegalStateException if the purchase was already returned, or the customer or car no longer exists
     */
    public double returnCar(int invoiceIdIn) {
        validateReturn(invoiceIdIn);

        Invoice invoice = this.invoices.get(invoiceIdIn);
        Customer customer = (Customer) this.userRegistry.getById(invoice.getCustomerId());   // safe: validated above
        Car car = this.inventory.getById(invoice.getCarSoldId());

        double refund = invoice.getTotalPaid();
        customer.addFunds(refund);
        car.setCarsAvailable(car.getCarsAvailable() + 1);
        customer.setNumCarsPurchased(Math.max(0, customer.getNumCarsPurchased() - 1));
        invoice.markReturned();
        this.revenue = roundToCents(this.revenue - invoice.getSubtotal());
        return refund;
    }

    /**
     * Checks that a return can start
     *
     * @param invoiceIdIn the ID of the invoice for the purchase being returned
     * @throws IllegalArgumentException if no invoice has that ID
     * @throws IllegalStateException if the purchase was already returned, or the customer or car no longer exists
     */
    private void validateReturn(int invoiceIdIn) {
        Invoice invoice = this.invoices.get(invoiceIdIn);
        if (invoice == null) {
            throw new IllegalArgumentException("No invoice with ID " + invoiceIdIn + ".");
        }
        if (invoice.isReturned()) {
            throw new IllegalStateException("Invoice " + invoiceIdIn + " has already been returned.");
        }
        if (!(this.userRegistry.getById(invoice.getCustomerId()) instanceof Customer)) {
            throw new IllegalStateException("The customer on this invoice no longer exists.");
        }
        if (this.inventory.getById(invoice.getCarSoldId()) == null) {
            throw new IllegalStateException("The car on this invoice is no longer in the inventory.");
        }
    }

    /**
     * Calculates the number of cars sold and revenue earned from sales of the specified car type,
     * not counting returned purchases
     *
     * @param carTypeIn car type to filter by (e.g., "Sedan", "SUV")
     * @return the String containing the cars sold and revenue earned
     */
    public String filterRevenue(String carTypeIn) {
        int totalUnitsSold = 0;
        double totalRevenueEarned = 0.0;

        for (Invoice invoice : this.invoices.values()) {
            if (invoice.getCarSoldType().equalsIgnoreCase(carTypeIn) && !invoice.isReturned()) {
                totalUnitsSold++;
                totalRevenueEarned += invoice.getSubtotal();
            }
        }
        return String.format("Number of %s cars sold: %d%nRevenue from sales: $%,.2f",
                carTypeIn, totalUnitsSold, roundToCents(totalRevenueEarned));
    }

    /**
     * Calculates the number of cars sold and revenue earned from sales of the specified car ID,
     * not counting returned purchases
     *
     * @param carIdIn car ID to filter by
     * @return the String containing the cars sold and revenue earned
     */
    public String filterRevenue(int carIdIn) {
        int totalUnitsSold = 0;
        double totalRevenueEarned = 0.0;

        for (Invoice invoice : this.invoices.values()) {
            if (invoice.getCarSoldId() == carIdIn && !invoice.isReturned()) {
                totalUnitsSold++;
                totalRevenueEarned += invoice.getSubtotal();
            }
        }
        return String.format("Number of car ID %d sold: %d%nRevenue from sales: $%,.2f",
                carIdIn, totalUnitsSold, roundToCents(totalRevenueEarned));
    }

    /**
     * Loads invoice purchase history from a CSV file, restores the invoice records,
     * and adds each non-returned invoice to the dealership's total revenue.
     * Prints a message for each skipped line.
     *
     * @param fileNameIn the name of the CSV file to load invoices from
     * @return true if at least one invoice was loaded, false otherwise
     */
    public boolean loadInvoicesFromCSV(String fileNameIn) {
        File file = new File(fileNameIn);
        if (!file.exists()) {
            System.out.println("No invoice file found, starting with no invoices.");
            return false;
        }

        int successes = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.isBlank()) continue;            // skip the header and blank lines

                String[] data = line.split(",", -1);
                if (data.length != 13) {
                    System.out.println("Line " + lineNumber + ": expected 13 columns but found "
                            + data.length + ", invoice skipped.");
                    continue;
                }
                try {
                    Invoice invoice = new Invoice(
                        Integer.parseInt(data[0].trim()),        // invoice ID
                        data[1].trim(),                          // dealership name
                        Integer.parseInt(data[2].trim()),        // customer ID
                        data[3].trim(),                          // customer name
                        Integer.parseInt(data[4].trim()),        // car ID
                        data[5].trim(),                          // car type
                        data[6].trim(),                          // VIN
                        Double.parseDouble(data[7].trim()),      // base price
                        Double.parseDouble(data[8].trim()),      // membership discount
                        Double.parseDouble(data[9].trim()),      // subtotal
                        Double.parseDouble(data[10].trim()),     // tax amount
                        Double.parseDouble(data[11].trim()),     // total paid
                        Boolean.parseBoolean(data[12].trim()));  // returned

                    if (this.invoices.putIfAbsent(invoice.getInvoiceID(), invoice) == null) {
                        successes++;
                        CAR_FACTORY.reserveId(invoice.getCarSoldId());
                        USER_FACTORY.reserveId(invoice.getCustomerId());
                        if (!invoice.isReturned()) {
                            this.revenue = roundToCents(this.revenue + invoice.getSubtotal());
                        }
                    } else {
                        System.out.println("Line " + lineNumber + ": duplicate invoice ID "
                                + invoice.getInvoiceID() + ", invoice skipped.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Line " + lineNumber + ": invalid number, invoice skipped. " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading invoice history: " + e.getMessage()
                    + " (" + successes + " invoices loaded before the error)");
        }
        return successes > 0;
    }

    /**
     * Loads users, cars, and invoices from their CSV files, in that order. Invoices are loaded last
     * because they refer to users and cars. Having no invoices yet is normal and does not count as a failure.
     *
     * @return true if at least one user and one car were loaded, false otherwise
     */
    public boolean loadAll() {
        boolean usersLoaded = this.userRegistry.loadFromCSV(USERS_FILE);
        boolean carsLoaded = this.inventory.loadFromCSV(CARS_FILE);
        loadInvoicesFromCSV(INVOICES_FILE);
        return usersLoaded && carsLoaded;
    }

    /**
     * Saves users, cars, and invoices to their CSV files. All three are always attempted,
     * even if one fails.
     *
     * @return true if all three files were saved, false if any save failed
     */
    public boolean saveAll() {
        boolean usersSaved = this.userRegistry.saveToCSV(this.name, USERS_FILE);
        boolean carsSaved = this.inventory.saveToCSV(CARS_FILE);
        boolean invoicesSaved = saveInvoicesToCSV(INVOICES_FILE);
        return usersSaved && carsSaved && invoicesSaved;
    }

    /**
     * Saves all invoices to a CSV file, overwriting it if it already exists
     *
     * @param fileNameIn the name of the CSV file to save to
     * @return true if save succeeded, false otherwise
     */
    public boolean saveInvoicesToCSV(String fileNameIn) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileNameIn, false))) {
            bw.write("InvoiceID,DealershipName,CustomerID,CustomerName,CarID,CarType,CarVIN,BasePrice,MembershipDiscount,Subtotal,TaxAmount,TotalPaid,Refunded\n");

            for (Invoice invoice : this.invoices.values()) {
                String line = String.format(Locale.US,
                    "%d,%s,%d,%s,%d,%s,%s,%.2f,%.2f,%.2f,%.2f,%.2f,%b\n",
                    invoice.getInvoiceID(), invoice.getDealershipName(),
                    invoice.getCustomerId(), invoice.getCustomerName(),
                    invoice.getCarSoldId(), invoice.getCarSoldType(), invoice.getCarSoldVIN(),
                    invoice.getBasePrice(), invoice.getMembershipDiscount(), invoice.getSubtotal(),
                    invoice.getTaxAmount(), invoice.getTotalPaid(), invoice.isReturned());
                bw.write(line);
            }
            return true;
        } catch (IOException e) {
            System.out.println("Warning: Could not save invoices: " + e.getMessage());
            return false;
        }
    }

    /**
     * Calculates the member discount on a price
     *
     * @param customer the customer buying the car
     * @param price the price to discount
     * @return the member discount on the given price, or 0 if the customer is not a member
     */
    private double calculateDiscount(Customer customer, double price) {
        if (customer.getIsMember()) {
            return roundToCents(price * MEMBERSHIP_DISCOUNT);
        }
        return 0.0;
    }

    /**
     * Calculates the sales tax on a subtotal
     *
     * @param subtotal the amount to tax
     * @return the sales tax owed on the given subtotal
     */
    private double calculateTax(double subtotal) {
        return roundToCents(subtotal * SALES_TAX_RATE);
    }

    /**
     * Rounds a dollar amount to the nearest cent
     *
     * @param amount the dollar amount to round
     * @return the amount rounded to two decimal places
     */
    private static double roundToCents(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
