import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Test Suite for the Miner Cars Dealership system.
 * Validates core business logic across 6 critical system methods:
 * 1. Customer.purchaseCar() (includes InsufficientFundsException testing)
 * 2. Customer.returnCar()
 * 3. CarDealership.filterCars()
 * 4. Invoice tax & membership discount calculations
 * 5. CarDealership.registerUser()
 * 6. Searchable.matchesQuery() implementation on Car & User
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.5
 * @since November 26, 2026
 */
public class MinerCarsTestSuite {

    private CarDealership dealership;
    private CarFactory carFactory;
    private Customer testCustomer;
    private Customer memberCustomer;
    private Sedan testSedan;
    private SUV testSUV;

    @BeforeEach
    public void setUp() {
        dealership = new CarDealership("Test Dealership");
        carFactory = new CarFactory();

        // Create sample cars (id, carType, model, condition, price, color, capacity, year, mileage, transmission, hasTurbo, fuelType, VIN, stock)
        testSedan = (Sedan) carFactory.createCar(101, "Sedan", "Toyota Camry", "New", 20000.00, 
                                                 "Silver", 5, 2022, 1500, "Automatic", true, "Gasoline", "1HGCR2F83HA000101", 3);
        testSUV = (SUV) carFactory.createCar(102, "SUV", "Toyota RAV4", "Used", 15000.00, 
                                             "Blue", 5, 2019, 45000, "Automatic", false, "Gasoline", "2HKRM4H75GH000102", 2);

        dealership.addCar(testSedan);
        dealership.addCar(testSUV);

        // Create sample customers
        testCustomer = new Customer("John", "Doe", 1, "johndoe", "password123");
        testCustomer.updateMoneyAvailable(30000.00); // Balance: $30,000

        memberCustomer = new Customer("Jane", "Smith", 2, "janesmith", "pass456");
        memberCustomer.updateMoneyAvailable(30000.00);
        memberCustomer.setIsMember(true); // Active 10% Member Discount

        dealership.addUser(testCustomer);
        dealership.addUser(memberCustomer);
    }

    // =========================================================================
    // TEST 1: Customer.purchaseCar() & InsufficientFundsException
    // =========================================================================

    @Test
    @DisplayName("1. purchaseCar() - Successful Purchase & Insufficient Funds Exception")
    public void testPurchaseCar() {
        // Non-member purchase total: $20,000 + 6.25% tax = $21,250.00
        assertDoesNotThrow(() -> {
            boolean success = testCustomer.purchaseCar(testSedan);
            assertTrue(success, "Purchase should succeed when balance is sufficient.");
        });

        assertEquals(1, testCustomer.getNumCarsPurchased(), "Purchased car count should increment.");
        assertEquals(1, testCustomer.getPurchasedCars().size(), "Purchased car list size should be 1.");
        assertEquals(8750.00, testCustomer.getMoneyAvailable(), 0.01, "Balance should deduct exact total with tax.");

        // Insufficient funds test: try to buy another $20,000 car with remaining $8,750
        assertThrows(InsufficientFundsException.class, () -> {
            testCustomer.purchaseCar(testSedan);
        }, "Should throw InsufficientFundsException when total cost exceeds available balance.");
    }

    // =========================================================================
    // TEST 2: Customer.returnCar()
    // =========================================================================

    @Test
    @DisplayName("2. returnCar() - Vehicle Return & Full Refund Calculation")
    public void testReturnCar() throws InsufficientFundsException {
        double initialBalance = testCustomer.getMoneyAvailable();
        testCustomer.purchaseCar(testSUV);

        double balanceAfterPurchase = testCustomer.getMoneyAvailable();
        assertTrue(balanceAfterPurchase < initialBalance, "Balance must decrease after purchase.");

        // Execute return
        boolean returned = testCustomer.returnCar(testSUV);
        assertTrue(returned, "returnCar() should return true for owned vehicle.");
        assertEquals(initialBalance, testCustomer.getMoneyAvailable(), 0.01, "Returned car should refund exact amount paid.");
        assertEquals(0, testCustomer.getNumCarsPurchased(), "Purchase count should decrement to 0.");
        assertFalse(testCustomer.getPurchasedCars().contains(testSUV), "Returned car must be removed from customer list.");

        // Edge case: return car not owned
        boolean returnUnowned = testCustomer.returnCar(testSedan);
        assertFalse(returnUnowned, "returnCar() should return false when returning an unowned vehicle.");
    }

    // =========================================================================
    // TEST 3: CarDealership.filterCars()
    // =========================================================================

    @Test
    @DisplayName("3. filterCars() - Filtering by Price Range (+/- $5000)")
    public void testFilterCars() {
        // Filter cars around $22,000 (+/- $5000 -> range [$17,000, $27,000])
        List<Car> results = dealership.filterCars(0, null, null, 22000.0, 5000.0);
        assertEquals(1, results.size(), "Only Sedan ($20,000) falls within $17,000-$27,000 range.");
        assertEquals("Toyota Camry", results.get(0).getModel());

        // Filter by Condition ("Used")
        List<Car> usedCars = dealership.filterCars(0, null, "Used", 0, 0);
        assertEquals(1, usedCars.size(), "Filter by Used condition should return 1 car.");
        assertEquals(102, usedCars.get(0).getId());

        // Filter with 0 matches
        List<Car> noMatches = dealership.filterCars(0, "Hatchback", null, 0, 0);
        assertTrue(noMatches.isEmpty(), "Filtering for unstocked type should return empty list.");
    }

    // =========================================================================
    // TEST 4: Invoice Tax (6.25%) & Member Discount (10%)
    // =========================================================================

    @Test
    @DisplayName("4. Invoice - Tax (6.25%) and Membership Discount (10%) Accuracy")
    public void testInvoiceCalculations() {
        // Test Non-Member Invoice for $20,000 car
        Invoice nonMemberInv = new Invoice(1001, testCustomer.getUserID(), testSedan, false);
        assertEquals(20000.00, nonMemberInv.getBasePrice(), 0.01);
        assertEquals(0.00, nonMemberInv.getDiscountAmount(), 0.01);
        assertEquals(20000.00, nonMemberInv.getSubtotal(), 0.01);
        assertEquals(1250.00, nonMemberInv.getTaxAmount(), 0.01); // 6.25% of $20,000
        assertEquals(21250.00, nonMemberInv.getTotalAmount(), 0.01);

        // Test Member Invoice for $20,000 car (10% discount)
        Invoice memberInv = new Invoice(1002, memberCustomer.getUserID(), testSedan, true);
        assertEquals(2000.00, memberInv.getDiscountAmount(), 0.01); // 10% of $20,000
        assertEquals(18000.00, memberInv.getSubtotal(), 0.01);
        assertEquals(1125.00, memberInv.getTaxAmount(), 0.01); // 6.25% of $18,000
        assertEquals(19125.00, memberInv.getTotalAmount(), 0.01);
    }

    // =========================================================================
    // TEST 5: CarDealership.registerUser()
    // =========================================================================

    @Test
    @DisplayName("5. registerUser() - User Registration & Unique Username Enforcement")
    public void testRegisterUser() {
        // Register new customer
        boolean registered = dealership.registerUser("Alice", "Brown", "aliceb", "securepass", "Customer", 5000.0, false);
        assertTrue(registered, "New user registration should succeed.");
        assertNotNull(dealership.getUsers().get("aliceb"), "Registered user must exist in dealership map.");

        // Try registering duplicate username
        boolean duplicate = dealership.registerUser("Alice", "Smith", "aliceb", "otherpass", "Customer", 1000.0, false);
        assertFalse(duplicate, "registerUser() must reject duplicate usernames.");
    }

    // =========================================================================
    // TEST 6: Searchable.matchesQuery() Interface Implementation
    // =========================================================================

    @Test
    @DisplayName("6. Searchable.matchesQuery() - Polymorphic Query Matching for Car & User")
    public void testSearchableInterface() {
        // Test Car implementation of Searchable
        Searchable searchableCar = testSedan;
        assertTrue(searchableCar.matchesQuery("101"), "Car should match numerical ID.");
        assertTrue(searchableCar.matchesQuery("camry"), "Car should match model query case-insensitively.");
        assertTrue(searchableCar.matchesQuery("sedan"), "Car should match car type query.");
        assertFalse(searchableCar.matchesQuery("Honda"), "Car should return false for non-matching query.");

        // Test User implementation of Searchable
        Searchable searchableUser = testCustomer;
        assertTrue(searchableUser.matchesQuery("1"), "User should match numerical User ID.");
        assertTrue(searchableUser.matchesQuery("johndoe"), "User should match username.");
        assertTrue(searchableUser.matchesQuery("john"), "User should match first name.");
        assertFalse(searchableUser.matchesQuery("nonexistent"), "User should return false for non-matching query.");
    }
}