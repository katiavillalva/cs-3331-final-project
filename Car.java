/**
 * Abstract base class representing a generic vehicle in the dealership system.
 * Encapsulates car attributes including year, mileage, transmission, turbo status, 
 * fuel type, VIN, and stock availability. Serves as the superclass for Sedan, SUV, 
 * Hatchback, and Pickup.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.5
 * @since November 25, 2026
 */
public abstract class Car implements Searchable {
    /** The unique car ID */
    private final int id;

    /** The car type (e.g. SUV, Hatchback) */
    private final String carType;

    /** The specific car model */
    private final String model;

    /** The car condition (e.g. new, used) */
    private String condition;

    /** The car base price */
    private double price;

    /** The car exterior color */
    private String color;

    /** The maximum number of people that fit in the car */
    private final int capacity;

    /** The year the car was manufactured  */
    private final int year;

    /** The current mileage of the car */
    private int mileage;

    /** The car transmission (manual, automatic) */
    private final String transmission;

    /** Whether the car has turbo (true if yes, false otherwise) */
    private boolean hasTurbo;

    /** The car's acceptahle fuel type (e.g. Diesel) */
    private final String fuelType;

    /** The car's unique 17-digit Vehicle Identification Number */
    private final String VIN;

    /** The number of cars that are available for sale */
    private int carsAvailable;

    /** Formatted table header string for console output aligned with toString() */
    public static final String HEADER = buildHeader();

    /**
     * Constructs a new Car instance with all specified attributes.
     * 
     * @param id            the unique numerical identifier of the vehicle
     * @param carType       the vehicle category (e.g., Sedan, SUV, Hatchback, Pickup)
     * @param model         the make and model name of the vehicle
     * @param condition     the vehicle condition (e.g., New, Used)
     * @param price         the base retail price of the vehicle in USD
     * @param color         the exterior color of the vehicle
     * @param capacity      the maximum passenger seating capacity
     * @param year          the manufacturing model year of the vehicle
     * @param mileage       the total accumulated mileage in miles
     * @param transmission  the transmission type (e.g., Automatic, Manual)
     * @param hasTurbo      true if the vehicle features a turbocharger, false otherwise
     * @param fuelType      the fuel classification (e.g., Gasoline, Diesel, Hybrid, Electric)
     * @param VIN           the unique 17-character Vehicle Identification Number
     * @param carsAvailable the current inventory stock count available for sale
     */
    protected Car(int id, String carType, String model, String condition, double price, 
                  String color, int capacity, int year, int mileage, String transmission, 
                  boolean hasTurbo, String fuelType, String VIN, int carsAvailable) {
        this.id = id;
        this.carType = carType;
        this.model = model;
        this.condition = condition;
        this.price = price;
        this.color = color;
        this.capacity = capacity;
        this.year = year;
        this.mileage = mileage;
        this.transmission = transmission;
        this.hasTurbo = hasTurbo;
        this.fuelType = fuelType;
        this.VIN = VIN;
        this.carsAvailable = carsAvailable;
    }

    /** @return the unique car integer ID */
    public int getId() { return this.id; }

    /** @return the vehicle classification type */
    public String getCarType() { return this.carType; }

    /** @return the vehicle model name */
    public String getModel() { return this.model; }

    /** @return the current condition (New/Used) */
    public String getCondition() { return this.condition; }

    /** @return the retail base price of the vehicle in USD */
    public double getPrice() { return this.price; }

    /** @return the exterior color string */
    public String getColor() { return this.color; }

    /** @return the passenger seating capacity */
    public int getCapacity() { return this.capacity; }

    /** @return the manufacturing model year */
    public int getYear() { return this.year; }

    /** @return the vehicle mileage in miles */
    public int getMileage() { return this.mileage; }

    /** @return the transmission type string */
    public String getTransmission() { return this.transmission; }

    /** @return true if the vehicle has a turbo engine, false otherwise */
    public boolean hasTurbo() { return this.hasTurbo; }

    /** @return the fuel classification type */
    public String getFuelType() { return this.fuelType; }

    /** @return the Vehicle Identification Number (VIN) */
    public String getVIN() { return this.VIN; }

    /** @return the current stock count in inventory */
    public int getCarsAvailable() { return this.carsAvailable; }

    /**
     * Set the color of the car exterior
     * @param colorIn the color of the car 
     */
    public void setColor(String colorIn){ 
        this.color = colorIn;
    }

    /**
     * Updates the stock count available in inventory.
     * @param carsAvailableIn new inventory stock count
     * @throws IllegalArgumentException if carsAvailableIn is negative
     */
    public void setCarsAvailable(int carsAvailableIn){ 
        if (carsAvailableIn < 0) {
            throw new IllegalArgumentException("Number of cars available cannot be negative.");
        }
        this.carsAvailable = carsAvailableIn;
    }

    /**
     * Updates the retail price of the vehicle.
     * @param priceIn new price value to set
     * @throws IllegalArgumentException if the price is not greater than or equal to 0 
     */
    public void setPrice(double priceIn) { 
        if (!(priceIn > 0)){
             throw new IllegalArgumentException("Price must be greater than 0.");
        }
        this.price = priceIn;
     }

    /**
     * Dynamically builds header column labels aligned with toString() formatting.
     * @return formatted header string followed by a divider line
     */
    private static String buildHeader() {
        String labels = String.format("%-5s %-10s %-24s %-10s $%-11s %-9s %-5s %-6s %-9s %-10s %-6s %-10s %-18s %-5s",
            "ID", "Type", "Model", "Condition", "Price", "Color", "Seats", "Year", "Mileage", "Trans", "Turbo", "Fuel", "VIN", "Stock");
        return labels + "\n" + "-".repeat(labels.length());
    }

    /**
     * Returns a tabular, fixed-width string representation of all car attributes.
     * 
     * @return formatted table row string
     */
    @Override
    public String toString() {
        return String.format("%-5d %-10s %-24s %-10s $%-11.2f %-9s %-5d %-6d %-9d %-10s %-6s %-10s %-18s %-5d",
            this.id, this.carType, this.model, this.condition, this.price, this.color, 
            this.capacity, this.year, this.mileage, this.transmission, 
            (this.hasTurbo ? "Yes" : "No"), this.fuelType, this.VIN, this.carsAvailable);
    }

    /**
     * Checks if this car matches a search query by ID, car type, or model.
     * 
     * @param query search string or numeric ID
     * @return true if car ID, type, or model matches query, false otherwise
     */
    @Override
    public boolean matches(String query) {
        if (query == null || query.trim().isEmpty()) return false;
        String q = query.trim().toLowerCase();

        boolean matchesId = false;
        try {
            int idQuery = Integer.parseInt(q);
            matchesId = (this.id == idQuery);
        } catch (NumberFormatException e) {
            // Not a numeric query
        }
        boolean matchesType = (this.carType != null && this.carType.toLowerCase().contains(q));
        boolean matchesModel = (this.model != null && this.model.toLowerCase().contains(q));
        return matchesId || matchesType || matchesModel;
    }
    /**
     * Abstract method implemented by vehicle subclasses to display type-specific details.
     */
    public abstract void displayCarSpecs();
}