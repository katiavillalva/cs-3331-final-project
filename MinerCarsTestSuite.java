import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Suite for the Miner Cars Dealership system.
 * Validates core business logic across 6 critical areas:
 * 1. CarDealership.sellCar() (includes InsufficientFundsException and out-of-stock testing)
 * 2. CarDealership.returnCar()
 * 3. CarInventory.filter()
 * 4. Invoice tax (6.25%) and membership discount (10%) calculations
 * 5. CarDealership.addUser() (registration and unique usernames)
 * 6. Searchable.matches() implementation on Car and User
 *
 * Each test starts with a new dealership containing two cars and two customers. Car and user IDs are
 * assigned by the factories, so the tests look the objects up instead of assuming specific ID numbers.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 3.0
 * @since November 26, 2026
 */
public class MinerCarsTestSuite {
    /** VIN of the $20,000 new sedan created for every test */
    private static final String SEDAN_VIN = "1HGCR2F83HA000101";

    /** VIN of the $15,000 used SUV created for every test */
    private static final String SUV_VIN = "2HKRM4H75GH000102";

    private CarDealership dealership;
    private Car testSedan;
    private Car testSUV;
    private Customer testCustomer;
    private Customer memberCustomer;

    /** Creates a new dealership with two cars and two customers before each test. */
    @BeforeEach
    public void setUp() {
        dealership = new CarDealership("Test Dealership");

        // Add cars through the dealership, which validates them and assigns IDs
        // (car type, model, condition, price, color, capacity, year, mileage, transmission, turbo, fuel type, VIN, stock)
        dealership.addCar("Sedan", "Toyota Camry", "New", "20000", "Silver", "5", "2022", "1500",
                          "Automatic", "Yes", "Gasoline", SEDAN_VIN, "3");
        dealership.addCar("SUV", "Toyota RAV4", "Used", "15000", "Blue", "5", "2019", "45000",
                          "Automatic", "No", "Gasoline", SUV_VIN, "2");
        testSedan = findCarByVin(SEDAN_VIN);
        testSUV = findCarByVin(SUV_VIN);

        // Add customers through the dealership: each starts with $30,000; only Jane is a member
        // (user type, first name, last name, username, password, money available, is member)
        dealership.addUser("customer", "John", "Doe", "johndoe", "password123", "30000", "false");
        dealership.addUser("customer", "Jane", "Smith", "janesmith", "pass456", "30000", "true");
        testCustomer = (Customer) dealership.getUserRegistry().findByUsername("johndoe");
        memberCustomer = (Customer) dealership.getUserRegistry().findByUsername("janesmith");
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

    // =========================================================================
    // TEST 1: CarDealership.sellCar() & InsufficientFundsException
    // =========================================================================

    @Test
    @DisplayName("1. sellCar() - Successful Purchase, Insufficient Funds, and Out of Stock")
    public void testSellCar() throws InsufficientFundsException {
        // Non-member purchase total: $20,000 + 6.25% tax = $21,250.00
        Invoice invoice = dealership.sellCar(testCustomer, testSedan);
        assertNotNull(invoice, "A successful purchase should return an invoice.");
        assertEquals(1, testCustomer.getNumCarsPurchased(), "Purchased car count should increment.");
        assertEquals(8750.00, testCustomer.getMoneyAvailable(), 0.01, "Balance should deduct exact total with tax.");
        assertEquals(2, testSedan.getCarsAvailable(), "Stock should decrease by 1 after a sale.");
        assertTrue(dealership.getInvoices().containsKey(invoice.getInvoiceID()), "The invoice should be recorded.");

        // Insufficient funds: try to buy another $21,250 car with the remaining $8,750
        try {
            dealership.sellCar(testCustomer, testSedan);
            fail("Should throw InsufficientFundsException when total cost exceeds available balance.");
        } catch (InsufficientFundsException e) {
            // expected
        }
        assertEquals(8750.00, testCustomer.getMoneyAvailable(), 0.01, "A failed purchase must not change the balance.");
        assertEquals(2, testSedan.getCarsAvailable(), "A failed purchase must not change the stock.");

        // Out of stock: a car with no stock left cannot be sold
        testSUV.setCarsAvailable(0);
        try {
            dealership.sellCar(memberCustomer, testSUV);
            fail("Should throw IllegalStateException when the car is out of stock.");
        } catch (IllegalStateException e) {
            // expected
        }
        assertEquals(30000.00, memberCustomer.getMoneyAvailable(), 0.01, "An out-of-stock purchase must not charge the customer.");
    }

    // =========================================================================
    // TEST 2: CarDealership.returnCar()
    // =========================================================================

    @Test
    @DisplayName("2. returnCar() - Vehicle Return & Full Refund Calculation")
    public void testReturnCar() throws InsufficientFundsException {
        double initialBalance = testCustomer.getMoneyAvailable();
        Invoice invoice = dealership.sellCar(testCustomer, testSUV);
        assertTrue(testCustomer.getMoneyAvailable() < initialBalance, "Balance must decrease after purchase.");
        assertEquals(1, testSUV.getCarsAvailable(), "Stock should decrease after purchase.");

        // Execute return
        double refund = dealership.returnCar(invoice.getInvoiceID());
        assertEquals(invoice.getTotalPaid(), refund, 0.01, "The refund should equal the amount paid.");
        assertEquals(initialBalance, testCustomer.getMoneyAvailable(), 0.01, "Returned car should refund exact amount paid.");
        assertEquals(0, testCustomer.getNumCarsPurchased(), "Purchase count should decrement to 0.");
        assertEquals(2, testSUV.getCarsAvailable(), "Stock should be restored after the return.");
        assertTrue(invoice.isReturned(), "The invoice should be marked as returned.");
        assertEquals(0.00, dealership.getRevenue(), 0.01, "Revenue should go back to 0 after the return.");

        // Edge case: the same purchase cannot be returned twice
        try {
            dealership.returnCar(invoice.getInvoiceID());
            fail("Returning the same purchase twice should throw IllegalStateException.");
        } catch (IllegalStateException e) {
            // expected
        }

        // Edge case: an invoice ID that does not exist
        try {
            dealership.returnCar(-1);
            fail("Returning a purchase with an unknown invoice ID should throw IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // =========================================================================
    // TEST 3: CarInventory.filter()
    // =========================================================================

    @Test
    @DisplayName("3. filter() - Filtering by Price Range (+/- $5000), Condition, and Type")
    public void testFilterCars() {
        CarInventory inventory = dealership.getInventory();

        // Filter cars around $22,000 (+/- $5000 -> range [$17,000, $27,000])
        List<Car> results = inventory.filter(0, null, null, 22000.0);
        assertEquals(1, results.size(), "Only Sedan ($20,000) falls within $17,000-$27,000 range.");
        assertEquals("Toyota Camry", results.get(0).getModel());

        // Filter by Condition ("Used")
        List<Car> usedCars = inventory.filter(0, null, "Used", 0);
        assertEquals(1, usedCars.size(), "Filter by Used condition should return 1 car.");
        assertEquals(testSUV.getId(), usedCars.get(0).getId());

        // Filter by ID
        List<Car> byId = inventory.filter(testSedan.getId(), null, null, 0);
        assertEquals(1, byId.size(), "Filter by ID should return exactly that car.");

        // Filter with 0 matches
        List<Car> noMatches = inventory.filter(0, "Hatchback", null, 0);
        assertTrue(noMatches.isEmpty(), "Filtering for unstocked type should return empty list.");

        // Cars with no stock left are not shown
        testSedan.setCarsAvailable(0);
        assertTrue(inventory.filter(testSedan.getId(), null, null, 0).isEmpty(), "Out-of-stock cars should not be shown.");
    }

    // =========================================================================
    // TEST 4: Invoice Tax (6.25%) & Member Discount (10%)
    // =========================================================================

    @Test
    @DisplayName("4. Invoice - Tax (6.25%) and Membership Discount (10%) Accuracy")
    public void testInvoiceCalculations() throws InsufficientFundsException {
        // Non-member invoice for the $20,000 car
        Invoice nonMemberInv = dealership.sellCar(testCustomer, testSedan);
        assertEquals(20000.00, nonMemberInv.getBasePrice(), 0.01);
        assertEquals(0.00, nonMemberInv.getMembershipDiscount(), 0.01);
        assertEquals(20000.00, nonMemberInv.getSubtotal(), 0.01);
        assertEquals(1250.00, nonMemberInv.getTaxAmount(), 0.01);        // 6.25% of $20,000
        assertEquals(21250.00, nonMemberInv.getTotalPaid(), 0.01);

        // Member invoice for the same $20,000 car (10% discount)
        Invoice memberInv = dealership.sellCar(memberCustomer, testSedan);
        assertEquals(2000.00, memberInv.getMembershipDiscount(), 0.01);  // 10% of $20,000
        assertEquals(18000.00, memberInv.getSubtotal(), 0.01);
        assertEquals(1125.00, memberInv.getTaxAmount(), 0.01);           // 6.25% of $18,000
        assertEquals(19125.00, memberInv.getTotalPaid(), 0.01);

        // Revenue counts the subtotals (after discount, before tax)
        assertEquals(38000.00, dealership.getRevenue(), 0.01, "Revenue should be $20,000 + $18,000.");
    }

    // =========================================================================
    // TEST 5: CarDealership.addUser()
    // =========================================================================

    @Test
    @DisplayName("5. addUser() - User Registration & Unique Username Enforcement")
    public void testRegisterUser() {
        // Register new customer
        boolean registered = dealership.addUser("customer", "Alice", "Brown", "aliceb", "securepass", "5000", "false");
        assertTrue(registered, "New user registration should succeed.");
        User alice = dealership.getUserRegistry().findByUsername("aliceb");
        assertNotNull(alice, "Registered user must exist in the user registry.");
        assertTrue(alice instanceof Customer, "A customer registration should create a Customer.");
        assertEquals(5000.00, ((Customer) alice).getMoneyAvailable(), 0.01, "Starting balance should be saved.");

        // Try registering a duplicate username (usernames ignore capitalization)
        boolean duplicate = dealership.addUser("customer", "Alice", "Smith", "AliceB", "otherpass", "1000", "false");
        assertFalse(duplicate, "addUser() must reject duplicate usernames.");

        // Invalid values are rejected
        try {
            dealership.addUser("customer", "Bob", "Lee", "boblee", "pw", "-50", "false");
            fail("A negative starting balance should be rejected.");
        } catch (IllegalArgumentException e) {
            // expected
        }
        assertNull(dealership.getUserRegistry().findByUsername("boblee"), "A rejected user must not be added.");
    }

    // =========================================================================
    // TEST 6: Searchable.matches() Interface Implementation
    // =========================================================================

    @Test
    @DisplayName("6. Searchable.matches() - Polymorphic Query Matching for Car & User")
    public void testSearchableInterface() {
        // The factory creates the subclass that matches the car type
        assertTrue(testSedan instanceof Sedan, "A Sedan should be created for car type Sedan.");
        assertTrue(testSUV instanceof SUV, "An SUV should be created for car type SUV.");

        // Test Car implementation of Searchable
        Searchable searchableCar = testSedan;
        assertTrue(searchableCar.matches(String.valueOf(testSedan.getId())), "Car should match numerical ID.");
        assertTrue(searchableCar.matches("camry"), "Car should match model query case-insensitively.");
        assertTrue(searchableCar.matches("sedan"), "Car should match car type query.");
        assertFalse(searchableCar.matches("Honda"), "Car should return false for non-matching query.");

        // Test User implementation of Searchable
        Searchable searchableUser = testCustomer;
        assertTrue(searchableUser.matches(String.valueOf(testCustomer.getId())), "User should match numerical User ID.");
        assertTrue(searchableUser.matches("johndoe"), "User should match username.");
        assertTrue(searchableUser.matches("john"), "User should match first name.");
        assertFalse(searchableUser.matches("nonexistent"), "User should return false for non-matching query.");
    }
}
