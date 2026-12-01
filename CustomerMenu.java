import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * The menu shown to a logged-in customer. Lets the customer manage their profile, browse, filter,
 * and purchase cars, view their invoices, and return a purchased car.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 1.0
 * @since November 29, 2026
 */
public class CustomerMenu extends UserMenu {
    /** The customer who is logged in */
    private final Customer customer;

    /**
     * Constructs the menu for a logged-in customer.
     *
     * @param dealershipIn the dealership the customer is working with
     * @param scannerIn    the console scanner
     * @param loggerIn     the logger that records activity
     * @param customerIn   the logged-in customer
     */
    public CustomerMenu(CarDealership dealershipIn, Scanner scannerIn, Log loggerIn, Customer customerIn) {
        super(dealershipIn, scannerIn, loggerIn);
        this.customer = customerIn;
    }

    /** Displays the customer menu until the customer logs out. */
    @Override
    public void run() {
        Menu menu = new Menu(List.of("Manage Profile", "Browse Cars", "View Invoice", "Return a Car", "Logout"),
                             "CUSTOMER MENU");
        boolean running = true;
        while (running) {
            switch (menu.getChoice(this.scanner)) {
                case 1 -> handleManageProfile();
                case 2 -> runBrowseCarsMenu();
                case 3 -> handleViewInvoices();
                case 4 -> handleReturnCar();
                case 5 -> {
                    running = false;
                    System.out.println("Logged out successfully.");
                    this.logger.writeLog(this.customer.getUsername(), "Customer logged out.");
                }
                default -> System.out.println(INVALID_OPTION);
            }
        }
    }

    // ================================= Profile =====================================

    /** Manages the customer profile menu (View Profile, Update Profile, Back). */
    private void handleManageProfile() {
        Menu menu = new Menu(List.of("View Profile", "Update Profile", "Back"), "MANAGE PROFILE");
        boolean managing = true;
        while (managing) {
            switch (menu.getChoice(this.scanner)) {
                case 1 -> {
                    displayUsers(List.of(this.customer));
                    this.logger.writeLog(this.customer.getUsername(), "Viewed profile details.");
                }
                case 2 -> runUpdateProfileMenu();
                case 3 -> managing = false;
                default -> System.out.println(INVALID_OPTION);
            }
        }
    }

    /** Manages the update profile menu (Change Username, Change Password, Update Money, Back). */
    private void runUpdateProfileMenu() {
        Menu menu = new Menu(List.of("Change Username", "Change Password", "Update Money", "Back"), "UPDATE PROFILE");
        boolean updating = true;
        while (updating) {
            int choice = menu.getChoice(this.scanner);
            try {
                switch (choice) {
                    case 1 -> changeUsername(this.customer, this.customer);
                    case 2 -> handleChangePassword();
                    case 3 -> handleUpdateMoney();
                    case 4 -> updating = false;
                    default -> System.out.println(INVALID_OPTION);
                }
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Update cancelled.");
            }
        }
    }

    /**
     * Changes the customer's password after checking their current password.
     *
     * @throws IllegalArgumentException if the new password is invalid
     */
    private void handleChangePassword() {
        if (!this.customer.checkPassword(ask("Enter current password: "))) {
            System.out.println("Incorrect password. Update cancelled.");
            this.logger.writeLog(this.customer.getUsername(), "Failed password change attempt: incorrect current password.");
            return;
        }
        changePassword(this.customer, this.customer);
    }

    /**
     * Adds additional money to the customer's available balance and displays a confirmation.
     *
     * @throws IllegalArgumentException if the amount is not a number greater than 0
     */
    private void handleUpdateMoney() {
        double amount = Validator.validatePositiveDouble(ask("Enter additional money to add ($): "), "Amount");
        this.customer.addFunds(amount);
        save();
        System.out.printf("Money updated successfully! Added $%,.2f. New balance: $%,.2f%n", amount, this.customer.getMoneyAvailable());
        this.logger.writeLog(this.customer.getUsername(), String.format("Added $%.2f to balance.", amount));
    }

    // ================================= Browsing and buying =====================================

    /** Menu for browsing cars (Display All Cars, Filter Cars, Purchase, Back). Only cars in stock are shown. */
    private void runBrowseCarsMenu() {
        Menu menu = new Menu(List.of("Display All Cars", "Filter Cars", "Purchase", "Back"), "BROWSE CARS");
        boolean browsing = true;
        while (browsing) {
            switch (menu.getChoice(this.scanner)) {
                case 1 -> {
                    displayCars(this.dealership.getInventory().getAvailableCars());
                    this.logger.writeLog(this.customer.getUsername(), "Viewed available cars.");
                }
                case 2 -> handleFilterCars();
                case 3 -> handlePurchaseCar();
                case 4 -> browsing = false;
                default -> System.out.println(INVALID_OPTION);
            }
        }
    }

    /** Reads one filter (car ID, type, condition, or price) and displays the available cars that match it. */
    private void handleFilterCars() {
        Menu menu = new Menu(List.of("Filter by Car ID",
                                     "Filter by Car Type (Sedan, SUV, Hatchback, Pickup)",
                                     "Filter by Condition (New, Used)",
                                     "Filter by Price (within $5,000)",
                                     "Back"), "FILTER CARS");
        CarInventory inventory = this.dealership.getInventory();
        boolean filtering = true;
        while (filtering) {
            int choice = menu.getChoice(this.scanner);
            if (choice == 5) {
                filtering = false;
            } else if (choice < 1) {
                System.out.println(INVALID_OPTION);
            } else {
                try {
                    List<Car> result = switch (choice) {
                        case 1 -> inventory.filter(Validator.validateWholeNumber(ask("Enter Car ID: "), "Car ID"),
                                                   null, null, 0);
                        case 2 -> inventory.filter(0, Validator.validateType(ask("Enter Car Type: "), CarFactory.CAR_TYPES, "car type"),
                                                   null, 0);
                        case 3 -> inventory.filter(0, null,
                                                   Validator.validateType(ask("Enter Condition: "), CarFactory.CONDITION_TYPES, "condition"), 0);
                        default -> inventory.filter(0, null, null,
                                                    Validator.validateNonnegativeDouble(ask("Enter Price ($): ")));
                    };
                    displayCars(result);
                    this.logger.writeLog(this.customer.getUsername(), "Filtered cars.");
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    /**
     * Handles the car purchase workflow: shows the available cars, reads the chosen car ID,
     * and completes the sale through the dealership.
     */
    private void handlePurchaseCar() {
        System.out.println("\nPurchase a car\n");
        displayCars(this.dealership.getInventory().getAvailableCars());

        int carId = 0;
        try {
            carId = Validator.validateNonnegativeInt(
                    ask("\nEnter the ID of the car you wish to purchase (or 0 to cancel): "), "Car ID");
            if (carId == 0) {
                System.out.println("Purchase cancelled.");
                return;
            }
            Car carToSell = this.dealership.getInventory().getById(carId);
            if (carToSell == null) {
                System.out.println("No car with ID " + carId + ". Purchase cancelled.");
                return;
            }

            Invoice invoice = this.dealership.sellCar(this.customer, carToSell);
            save();
            System.out.println(invoice);
            System.out.println("Congratulations! Car purchased successfully. Your Invoice ID is " + invoice.getInvoiceID() + ".");
            this.logger.writeLog(this.customer.getUsername(),
                    "Purchased car ID " + carId + " (invoice #" + invoice.getInvoiceID() + ").");
        } catch (InsufficientFundsException e) {
            System.out.println("\nTransaction error: " + e.getMessage());
            this.logger.writeLog(this.customer.getUsername(), "Purchase failed: insufficient funds for car ID " + carId + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage() + " Purchase cancelled.");
        }
    }

    // ================================= Invoices and returns =====================================

    /** Lists the customer's invoices and displays the one they choose. */
    private void handleViewInvoices() {
        List<Invoice> invoices = getInvoices();
        if (invoices.isEmpty()) {
            System.out.println("No purchase invoices found for this account.");
            return;
        }
        System.out.println("\nYour invoices:");
        displayInvoiceSummaries(invoices);
        Invoice chosen = chooseInvoice(invoices, "\nEnter the Invoice ID of the invoice to view (or 0 to go back): ");
        if (chosen != null) {
            System.out.println(chosen);
            this.logger.writeLog(this.customer.getUsername(), "Viewed invoice #" + chosen.getInvoiceID() + ".");
        }
    }

    /**
     * Handles returning a purchased car: lists the customer's purchases that have not been returned,
     * asks which one to return, and refunds it through the dealership after confirmation.
     */
    private void handleReturnCar() {
        List<Invoice> returnable = new ArrayList<>();
        for (Invoice invoice : getInvoices()) {
            if (!invoice.isReturned()) {
                returnable.add(invoice);
            }
        }
        if (returnable.isEmpty()) {
            System.out.println("You have no purchased cars to return.");
            return;
        }

        System.out.println("\nPurchases you can return:");
        displayInvoiceSummaries(returnable);
        Invoice chosen = chooseInvoice(returnable, "\nEnter the Invoice ID of the purchase to return (or 0 to cancel): ");
        if (chosen == null) {
            return;
        }
        if (!confirm("Are you sure you want to return this car? (y/n): ")) {
            System.out.println("Return cancelled.");
            return;
        }

        try {
            double refund = this.dealership.returnCar(chosen.getInvoiceID());
            save();
            System.out.printf("Car returned. $%,.2f has been refunded to your account.%n", refund);
            this.logger.writeLog(this.customer.getUsername(), "Returned car ID " + chosen.getCarSoldId()
                    + " (invoice #" + chosen.getInvoiceID() + ").");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage() + " Return cancelled.");
        }
    }

    /**
     * Gets all invoices for this customer's purchases, in invoice ID order.
     *
     * @return the customer's invoices (empty if they have none)
     */
    private List<Invoice> getInvoices() {
        List<Invoice> result = new ArrayList<>();
        for (Invoice invoice : this.dealership.getInvoices().values()) {
            if (invoice.getCustomerId() == this.customer.getId()) {
                result.add(invoice);
            }
        }
        return result;
    }

    /**
     * Asks for an invoice ID and returns the matching invoice from the given list.
     *
     * @param invoices the invoices the customer may choose from
     * @param prompt   the question to ask
     * @return the chosen invoice, or null if the customer entered 0 or an ID not in the list
     */
    private Invoice chooseInvoice(List<Invoice> invoices, String prompt) {
        try {
            int id = Validator.validateNonnegativeInt(ask(prompt), "Invoice ID");
            if (id == 0) {
                return null;
            }
            for (Invoice invoice : invoices) {
                if (invoice.getInvoiceID() == id) {
                    return invoice;
                }
            }
            System.out.println("No invoice with that Invoice ID in the list above.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    /**
     * Prints one summary line for each invoice.
     *
     * @param invoices the invoices to list
     */
    private void displayInvoiceSummaries(List<Invoice> invoices) {
        for (Invoice invoice : invoices) {
            System.out.printf("  Invoice ID: %-4d | %s (car ID %d) | VIN %s | Total Paid: $%,.2f%s%n",
                    invoice.getInvoiceID(), invoice.getCarSoldType(), invoice.getCarSoldId(),
                    invoice.getCarSoldVIN(), invoice.getTotalPaid(), invoice.isReturned() ? " | RETURNED" : "");
        }
    }
}
