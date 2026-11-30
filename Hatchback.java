/**
 * Concrete subclass representing a Hatchback vehicle in the dealership system.
 * Extends the abstract Car class.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.5
 * @since November 25, 2026
 */
public class Hatchback extends Car {

    /**
     * Constructs a new Hatchback instance with all specified attributes.
     * 
     * @param id            the numerical car ID
     * @param model         the model name
     * @param condition     the vehicle condition (New/Used)
     * @param price         the retail price
     * @param color         the exterior color
     * @param capacity      the seating capacity
     * @param year          the manufacturing model year
     * @param mileage       the accumulated mileage
     * @param transmission  the transmission type
     * @param hasTurbo      true if turbo-equipped
     * @param fuelType      the fuel type
     * @param VIN           the vehicle identification number
     * @param carsAvailable the stock quantity
     */
    public Hatchback(int id, String model, String condition, double price, String color, 
                     int capacity, int year, int mileage, String transmission, 
                     boolean hasTurbo, String fuelType, String VIN, int carsAvailable) {
        super(id, "Hatchback", model, condition, price, color, capacity, year, mileage, transmission, hasTurbo, fuelType, VIN, carsAvailable);
    }

    /**
     * Displays Hatchback-specific specifications and details.
     */
    @Override
    public void displayCarSpecs() {
        System.out.println("[Hatchback Specs] " + toString());
    }
}