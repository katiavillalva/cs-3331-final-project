import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 test suite for the Miner Cars dealership system.
 * Each test starts with a new dealership that has two cars and two customers, so the tests do not
 * depend on each other or on the real CSV files. Car, user and invoice IDs are assigned automatically,
 * so the tests look objects up instead of assuming specific ID numbers.
 *
 * Areas tested:
 * 1. Buying a car (CarDealership.sellCar), including insufficient funds and out of stock
 * 2. Returning a car (CarDealership.returnCar)
 * 3. Invoice math (10% membership discount, 6.25% sales tax) and revenue
 * 4. Filtering, searching, adding and deleting cars (CarInventory, Car.matches)
 * 5. Registering, searching and deleting users (UserRegistry, User.matches)
 * 6. Saving to and loading from CSV files
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 4.1
 * @since November 30, 2026
 */
public class MinerCarsTestSuite {
    /** VIN of the $20,000 new sedan created for every test */
    private static final String SEDAN_VIN = "1HGCR2F83HA000101";

    /** VIN of the $15,000 used SUV created for every test */
    private static final String SUV_VIN = "2HKRM4H75GH000102";

    /** Allowed difference when comparing money amounts */
    private static final double CENT = 0.001;

    private CarDealership dealership;
    private Car testSedan;
    private Car testSUV;
    private Customer testCustomer;
    private Customer memberCustomer;

    /**
     * Creates a new dealership with two cars and two customers before each test.
     * Fails right away with a clear message if any of them could not be created.
     */
    @BeforeEach
    public void setUp() {
        dealership = new CarDealership("Test Dealership");

        // (car type, model, condition, price, color, capacity, year, mileage, transmission, turbo, fuel type, VIN, stock)
        assertTrue(dealership.getInventory().addNewCar("Sedan", "Toyota Camry", "New", "20000", "Silver", "5", "2022",
                "1500", "Automatic", "Yes", "Gasoline", SEDAN_VIN, "3"), "Setup: the sedan should be added.");
        assertTrue(dealership.getInventory().addNewCar("SUV", "Toyota RAV4", "Used", "15000", "Blue", "5", "2019",
                "45000", "Automatic", "No", "Gasoline", SUV_VIN, "2"), "Setup: the SUV should be added.");
        testSedan = findCarByVin(SEDAN_VIN);
        testSUV = findCarByVin(SUV_VIN);
        assertNotNull(testSedan, "Setup: the sedan should be in the inventory.");
        assertNotNull(testSUV, "Setup: the SUV should be in the inventory.");

        // (user type, first name, last name, username, password, money available, is member)
        assertTrue(dealership.getUserRegistry().addNewUser("customer", "John", "Doe", "johndoe", "password123",
                "30000", "false"), "Setup: John should be added.");
        assertTrue(dealership.getUserRegistry().addNewUser("customer", "Jane", "Smith", "janesmith", "pass456",
                "30000", "true"), "Setup: Jane should be added.");
        testCustomer = (Customer) dealership.getUserRegistry().findByUsername("johndoe");
        memberCustomer = (Customer) dealership.getUserRegistry().findByUsername("janesmith");
        assertNotNull(testCustomer, "Setup: John should be in the user registry.");
        assertNotNull(memberCustomer, "Setup: Jane should be in the user registry.");
    }

    /**
     * Finds a car in the test dealership by its VIN.
     *
     * @param vin the VIN to look for
     * @return the car with that VIN, or null if there is none
     */
    private Car findCarByVin(String vin) {
        for (Car car : dealership.getInventory().getAll()) {
            if (car.getVIN().equals(vin)) {
                return car;
            }
        }
        return null;
    }

    /**
     * Buys a car and fails the test if the customer cannot afford it.
     *
     * @param customer the buyer
     * @param car the car to buy
     * @return the invoice for the purchase
     */
    private Invoice buy(Customer customer, Car car) {
        try {
            return dealership.sellCar(customer, car);
        } catch (InsufficientFundsException e) {
            return fail("The customer should have enough money for this purchase.");
        }
    }

    /**
     * Creates an empty temporary file that is deleted when the tests finish.
     *
     * @param name the start of the file name
     * @return the path of the temporary file
     */
    private String tempFile(String name) {
        try {
            File file = File.createTempFile(name, ".csv");
            file.deleteOnExit();
            return file.getPath();
        } catch (IOException e) {
            return fail("Could not create a temporary file: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("1. sellCar() - successful purchase, insufficient funds and out of stock")
    public void testSellCar() {
        Invoice invoice = buy(testCustomer, testSedan);
        assertNotNull(invoice, "A successful purchase should return an invoice.");
        assertEquals(8750.00, testCustomer.getMoneyAvailable(), CENT, "$30,000 - $21,250 should leave $8,750.");
        assertEquals(2, testSedan.getCarsAvailable(), "Stock should go down by 1.");
        assertEquals(1, testCustomer.getNumCarsPurchased(), "Cars purchased should go up by 1.");
        assertEquals(invoice, dealership.getInvoices().get(invoice.getInvoiceID()), "The invoice should be recorded.");
        assertEquals(testSedan.getId(), invoice.getCarSoldId());

        // Not enough money: nothing changes
        try {
            dealership.sellCar(testCustomer, testSedan);
            fail("Buying a $21,250 car with $8,750 should throw InsufficientFundsException.");
        } catch (InsufficientFundsException e) {
            assertEquals(21250.00, e.getRequiredAmount(), CENT, "The exception should hold the total price.");
            assertEquals(8750.00, e.getAvailableAmount(), CENT, "The exception should hold the customer's balance.");
        }
        assertEquals(8750.00, testCustomer.getMoneyAvailable(), CENT, "A failed purchase must not change the balance.");
        assertEquals(2, testSedan.getCarsAvailable(), "A failed purchase must not change the stock.");
        assertEquals(1, dealership.getInvoices().size(), "A failed purchase must not create an invoice.");

        // Out of stock: nothing changes
        testSUV.setCarsAvailable(0);
        try {
            dealership.sellCar(memberCustomer, testSUV);
            fail("Buying a car with no stock left should throw IllegalStateException.");
        } catch (IllegalStateException e) {
            // expected
        } catch (InsufficientFundsException e) {
            fail("The out-of-stock check should happen before the money check.");
        }
        assertEquals(30000.00, memberCustomer.getMoneyAvailable(), CENT, "An out-of-stock purchase must not charge.");
        assertEquals(1, dealership.getInvoices().size(), "An out-of-stock purchase must not create an invoice.");
    }

    @Test
    @DisplayName("2. returnCar() - full refund, double returns and unknown invoice IDs")
    public void testReturnCar() {
        Invoice invoice = buy(testCustomer, testSUV);

        double refund = dealership.returnCar(invoice.getInvoiceID());
        assertEquals(invoice.getTotalPaid(), refund, CENT, "The refund should equal the amount paid.");
        assertEquals(30000.00, testCustomer.getMoneyAvailable(), CENT, "The balance should be back to $30,000.");
        assertEquals(2, testSUV.getCarsAvailable(), "Stock should be restored.");
        assertEquals(0, testCustomer.getNumCarsPurchased(), "Cars purchased should go back to 0.");
        assertTrue(invoice.isReturned(), "The invoice should be marked as returned.");
        assertEquals(0.00, dealership.getRevenue(), CENT, "Revenue should go back to $0.");

        // The same purchase cannot be returned twice
        try {
            dealership.returnCar(invoice.getInvoiceID());
            fail("Returning the same purchase twice should throw IllegalStateException.");
        } catch (IllegalStateException e) {
            // expected
        }
        assertEquals(30000.00, testCustomer.getMoneyAvailable(), CENT, "A second return must not refund again.");
        assertEquals(2, testSUV.getCarsAvailable(), "A second return must not add stock again.");

        // An invoice that does not exist cannot be returned
        try {
            dealership.returnCar(-1);
            fail("Returning an invoice that does not exist should throw IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    @DisplayName("3. Invoice and revenue - 10% membership discount, 6.25% sales tax and revenue totals")
    public void testInvoiceAndRevenue() {
        // Not a member: $20,000, no discount, $1,250 tax
        Invoice regular = buy(testCustomer, testSedan);
        assertEquals(20000.00, regular.getBasePrice(), CENT);
        assertEquals(0.00, regular.getMembershipDiscount(), CENT);
        assertEquals(20000.00, regular.getSubtotal(), CENT);
        assertEquals(1250.00, regular.getTaxAmount(), CENT);
        assertEquals(21250.00, regular.getTotalPaid(), CENT);

        // Member: $20,000 - $2,000 discount = $18,000, then $1,125 tax
        Invoice member = buy(memberCustomer, testSedan);
        assertEquals(2000.00, member.getMembershipDiscount(), CENT);
        assertEquals(18000.00, member.getSubtotal(), CENT);
        assertEquals(1125.00, member.getTaxAmount(), CENT);
        assertEquals(19125.00, member.getTotalPaid(), CENT);
        assertTrue(member.toString().contains("TEST DEALERSHIP PURCHASE INVOICE"), "The invoice title should show the dealership name.");

        // Revenue is the sum of the subtotals, without returned purchases
        memberCustomer.addFunds(10000);                 // Jane has $10,875 left, so add enough for the SUV
        Invoice suvSale = buy(memberCustomer, testSUV); // $13,500 subtotal (member)
        assertEquals(51500.00, dealership.getRevenue(), CENT, "Revenue should be $20,000 + $18,000 + $13,500.");
        dealership.returnCar(suvSale.getInvoiceID());
        assertEquals(38000.00, dealership.getRevenue(), CENT, "A return should remove its subtotal from revenue.");

        String byType = dealership.filterRevenue("sedan");
        assertTrue(byType.contains("sold: 2") && byType.contains("38,000.00"), "Two sedans for $38,000: " + byType);
        String bySuvId = dealership.filterRevenue(testSUV.getId());
        assertTrue(bySuvId.contains("sold: 0"), "The returned SUV should not be counted: " + bySuvId);
    }

    @Test
    @DisplayName("4. CarInventory - filter, search, add and delete cars")
    public void testCarInventory() {
        CarInventory inventory = dealership.getInventory();

        // Filter: $22,000 +/- $5,000 -> $17,000 to $27,000, so only the $20,000 sedan
        List<Car> byPrice = inventory.filter(0, null, null, 22000.0);
        assertEquals(1, byPrice.size(), "Only the sedan is in the $17,000-$27,000 range.");
        assertEquals(testSedan.getId(), byPrice.get(0).getId());
        assertEquals(1, inventory.filter(0, null, "Used", 0).size(), "Only the SUV is used.");
        assertEquals(1, inventory.filter(0, "suv", null, 0).size(), "The type filter should ignore capitalization.");
        assertEquals(1, inventory.filter(testSedan.getId(), null, null, 0).size(), "Filter by ID finds one car.");
        assertTrue(inventory.filter(0, "Hatchback", null, 0).isEmpty(), "No hatchbacks are in stock.");

        // Search uses Car.matches(): ID, model or type
        assertTrue(testSedan.matches(String.valueOf(testSedan.getId())), "A car should match its ID.");
        assertTrue(testSedan.matches("camry"), "A car should match its model, ignoring capitalization.");
        assertTrue(testSedan.matches("sedan"), "A car should match its type.");
        assertEquals(1, inventory.search("rav4").size(), "Search should find the RAV4.");
        assertTrue(inventory.search("Honda").isEmpty(), "Search should find nothing for an unknown model.");

        // Add: the factory creates the right subclass, and a blank turbo means no turbo
        assertTrue(inventory.addNewCar("Pickup", "Ford F-150", "New", "35000", "Black", "3", "2023", "0",
                "Automatic", "", "Gasoline", "1FTFW1E50NFA00003", "1"), "A valid pickup should be added.");
        Car pickup = findCarByVin("1FTFW1E50NFA00003");
        assertTrue(pickup instanceof Pickup, "The factory should create a Pickup.");
        assertFalse(pickup.hasTurbo(), "A blank turbo value should mean no turbo.");

        // Add: duplicate VINs and invalid values are rejected
        assertFalse(inventory.addNewCar("Sedan", "Honda Civic", "New", "22000", "Red", "5", "2023", "10",
                "Manual", "No", "Gasoline", SEDAN_VIN.toLowerCase(), "1"), "A duplicate VIN should be rejected.");
        try {
            inventory.addNewCar("Sedan", "Honda Civic", "New", "0", "Red", "5", "2023", "10",
                    "Manual", "No", "Gasoline", "1HGCR2F83HA000202", "1");
            fail("A price of $0 should be rejected.");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            inventory.addNewCar("Sedan", "Honda Civic", "New", "22000", "Red", "5", "2023", "10",
                    "Manual", "No", "Gasoline", "TOO-SHORT", "1");
            fail("A VIN that is not 17 letters or digits should be rejected.");
        } catch (IllegalArgumentException e) {
            // expected
        }
        assertEquals(3, inventory.getAll().size(), "Rejected cars must not be added.");

        // Delete, and out-of-stock cars are hidden from filtering
        assertTrue(inventory.delete(pickup.getId()), "Deleting an existing car should work.");
        assertFalse(inventory.delete(pickup.getId()), "Deleting the same car again should return false.");
        testSedan.setCarsAvailable(0);
        assertTrue(inventory.filter(testSedan.getId(), null, null, 0).isEmpty(), "Out-of-stock cars are hidden.");
        assertEquals(2, inventory.getAll().size(), "getAll() still includes out-of-stock cars.");
    }

    @Test
    @DisplayName("5. UserRegistry - register, unique usernames, passwords, search and delete")
    public void testUserRegistry() {
        UserRegistry registry = dealership.getUserRegistry();

        assertTrue(registry.addNewUser("customer", "Alice", "Brown", "AliceB", "securepass", "5000", "false"),
                "A new customer should be registered.");
        User alice = registry.findByUsername("aliceb");
        assertTrue(alice instanceof Customer, "A customer registration should create a Customer.");
        assertEquals("aliceb", alice.getUsername(), "Usernames should be stored in lowercase.");
        assertEquals(5000.00, ((Customer) alice).getMoneyAvailable(), CENT, "The starting balance should be saved.");
        assertTrue(alice.checkPassword("securepass"), "The correct password should be accepted.");
        assertFalse(alice.checkPassword("wrong"), "A wrong password should be rejected.");

        assertFalse(registry.addNewUser("customer", "Alice", "Smith", "ALICEB", "other", "1000", "false"),
                "A duplicate username (any capitalization) should be rejected.");
        try {
            registry.addNewUser("customer", "Bob", "Lee", "boblee", "pw", "-50", "false");
            fail("A negative starting balance should be rejected.");
        } catch (IllegalArgumentException e) {
            // expected
        }
        assertNull(registry.findByUsername("boblee"), "A rejected user must not be added.");

        assertTrue(registry.addNewUser("admin", "Ada", "Admin", "ada", "adminpw", "", ""),
                "An admin should be registered without money or membership.");
        assertTrue(registry.findByUsername("ada") instanceof Admin, "An admin registration should create an Admin.");

        // Search uses User.matches(): ID, username, first or last name
        assertTrue(testCustomer.matches(String.valueOf(testCustomer.getId())), "A user should match their ID.");
        assertTrue(testCustomer.matches("johndoe"), "A user should match their username.");
        assertTrue(testCustomer.matches("Doe"), "A user should match their last name.");
        assertFalse(testCustomer.matches("nonexistent"), "A user should not match an unrelated word.");
        assertEquals(1, registry.search("smith").size(), "Search should find Jane Smith.");
        assertEquals(1, registry.getMembers().size(), "Only Jane is a member.");

        assertTrue(registry.delete(alice), "Deleting an existing user should work.");
        assertNull(registry.findByUsername("aliceb"), "A deleted user should be gone.");
        assertFalse(registry.delete(alice), "Deleting the same user again should return false.");
    }

    @Test
    @DisplayName("6. CSV files - cars, users and invoices save and load back correctly")
    public void testSaveAndLoad() {
        Invoice sale = buy(memberCustomer, testSedan);
        Invoice returned = buy(testCustomer, testSUV);
        dealership.returnCar(returned.getInvoiceID());

        String carsFile = tempFile("cars");
        String usersFile = tempFile("users");
        String invoicesFile = tempFile("invoices");
        assertTrue(dealership.getInventory().saveToCSV(carsFile), "Cars should be saved.");
        assertTrue(dealership.getUserRegistry().saveToCSV(dealership.getName(), usersFile), "Users should be saved.");
        assertTrue(dealership.saveInvoicesToCSV(invoicesFile), "Invoices should be saved.");

        CarDealership loaded = new CarDealership("Test Dealership");
        assertTrue(loaded.getInventory().loadFromCSV(carsFile), "Cars should load.");
        assertTrue(loaded.getUserRegistry().loadFromCSV(usersFile), "Users should load.");
        assertTrue(loaded.loadInvoicesFromCSV(invoicesFile), "Invoices should load.");

        Car loadedSedan = loaded.getInventory().getById(testSedan.getId());
        assertNotNull(loadedSedan, "The sedan should keep its ID.");
        assertEquals(SEDAN_VIN, loadedSedan.getVIN());
        assertEquals(2, loadedSedan.getCarsAvailable(), "The sedan's stock after the sale should be saved.");
        assertTrue(loadedSedan.hasTurbo(), "The turbo value should be saved.");

        User loadedJane = loaded.getUserRegistry().findByUsername("janesmith");
        assertTrue(loadedJane instanceof Customer, "Jane should load as a Customer.");
        Customer jane = (Customer) loadedJane;
        assertEquals(memberCustomer.getMoneyAvailable(), jane.getMoneyAvailable(), CENT, "Jane's balance should be saved.");
        assertEquals(1, jane.getNumCarsPurchased(), "Jane's purchase count should be saved.");
        assertTrue(jane.getIsMember(), "Jane's membership should be saved.");
        assertTrue(jane.checkPassword("pass456"), "Jane's password should be saved.");

        assertEquals(2, loaded.getInvoices().size(), "Both invoices should load.");
        assertTrue(loaded.getInvoices().get(returned.getInvoiceID()).isReturned(), "The returned flag should be saved.");
        assertEquals(sale.getTotalPaid(), loaded.getInvoices().get(sale.getInvoiceID()).getTotalPaid(), CENT);
        assertEquals(18000.00, loaded.getRevenue(), CENT, "Revenue should be rebuilt from non-returned invoices.");

        // New IDs must not reuse IDs that are already taken
        assertTrue(loaded.getInventory().addNewCar("Hatchback", "Honda Fit", "Used", "9000", "Red", "5", "2018",
                "60000", "Manual", "No", "Gasoline", "3HGGK5H59JM000104", "1"), "A new car should be added after loading.");
        Car newCar = null;
        for (Car car : loaded.getInventory().getAll()) {
            if (car.getVIN().equals("3HGGK5H59JM000104")) {
                newCar = car;
            }
        }
        assertNotNull(newCar);
        assertTrue(newCar.getId() > testSUV.getId(), "A new car after loading should get an unused ID.");
    }
}
