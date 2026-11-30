import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.Locale;

/**
 * Represents a car inventory to store cars. Allows for searching, adding, and removing from the inventory.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.0
 * @since November 27, 2026
 */
public class CarInventory {
    /** Sorted map storing all cars in the dealership with the unique car IDs as the keys and the Car objects as the values */
    private Map<Integer, Car> cars = new TreeMap<Integer, Car>();

    /** The amount to add and remove from the price to filter cars */
    private static final double FILTER_PRICE_RANGE = 5000.0;

   /** Factory used to build Car objects from CSV rows */
    private final CarFactory carFactory;


    /** Creates an empty inventory that uses the given factory to build cars
     *
     * @param carFactoryIn the factory used to create cars when loading from CSV
     */
    public CarInventory(CarFactory carFactoryIn) {
        this.carFactory = carFactoryIn;
    }       

    /** Adds a car to the inventory if the ID and VIN is unique
     * 
     * @param carIn the Car object to add
     * @throws IllegalStateException if the ID of the car to add is not unique
     * @throws IllegalArgumentException if carIn is null
     * @return true if the car was added succesfully, false if the car VIN is already in the inventory
     */
    public boolean add(Car carIn) {
        if (carIn == null) {
            throw new IllegalArgumentException("Car cannot be null.");
        }

        String vin = carIn.getVIN();
        for (Car car : this.cars.values()) {
            if (vin.equals(car.getVIN())) {
                return false;
            }
        }
        if (this.cars.putIfAbsent(carIn.getId(), carIn) != null) {
            throw new IllegalStateException("ID was not assigned correctly in the system. Car not added to inventory.");
        }
        return true;
    }   


    /** Deletes a car from the inventory
     *
     * @param idIn the ID of the car to delete
     * @return true if the car was removed successfully, false if no car has that ID
     */
    public boolean delete(int idIn) {
        return this.cars.remove(idIn) != null;
    }

    /** Returns a list of cars from the inventory that match the search query by ID, type, or model (case-insensitive)
     * 
     * @param queryIn the search query inputted by the user  
     * @return the list of cars that match the query 
     */
    public List<Car> search(String queryIn) {
        List<Car> searchResult = new ArrayList<Car>();
        for (Car car : this.cars.values()){
            if (car.matches(queryIn)){
                searchResult.add(car);
            }
        }
        return searchResult;
    }


    /** Returns a list of available cars from the inventory that match the search criteria (ID, type, condition, or price) that are valid 
     * 
     * @param idIn the ID entered by the user (or 0 if not searching by ID)
     * @param carTypeIn the car type entered by the user (or null if not searching by type)
     * @param conditionIn the condition entered by the user (or null if not searching by condition)
     * @param priceIn  the price entered by the user (or 0 if not searching by price) 
     * @return the list of available cars that match the chosen criteria 
     */
    public List<Car> filter(int idIn, String carTypeIn, String conditionIn, double priceIn) {
        List<Car> searchResult = new ArrayList<Car>();
        for (Car car : this.cars.values()) {
            if ((idIn <= 0 || car.getId() == idIn) &&
                (carTypeIn == null || car.getCarType().equalsIgnoreCase(carTypeIn)) &&
                (conditionIn == null || car.getCondition().equalsIgnoreCase(conditionIn)) &&
                (priceIn <= 0 || (car.getPrice() >= priceIn - FILTER_PRICE_RANGE && car.getPrice() <= priceIn + FILTER_PRICE_RANGE)) &&
                (car.getCarsAvailable() > 0)) {
                searchResult.add(car);
            }
        }
        return searchResult;
    }

    /** Gets a list of cars available for sale
     * @return the list of available cars in the inventory
     */
    public List<Car> getAvailableCars(){
        List<Car> result = new ArrayList<Car>();
        for (Car car : this.cars.values()){
            if (car.getCarsAvailable() > 0){
                result.add(car);
            }
        }
        return result;
    }

    /** Gets all cars in the inventory
     * @return a list of all cars, in ID order */
    public List<Car> getAll() { return new ArrayList<>(this.cars.values()); }

    /** Finds a car by ID
    * @param idIn the car ID to look up
    * @return the car with that ID, or null if there is none */
    public Car getById(int idIn) { 
        return this.cars.get(idIn); 
    }

    /** Adds cars to the inventory from CSV data and prints errors during loading
     *
     * @param fileNameIn the name of the CSV file
     * @return true if at least one car was added, false otherwise
     */
    public boolean loadFromCSV(String fileNameIn) {
        int successes = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileNameIn))) {
            String header = br.readLine();
            if (header == null || header.isBlank()) {
                System.out.println("Car file is empty, no cars added.");
                return false;
            }
            
            String[] attributes = header.split(",", -1);                             // split as many times as possible
            for (int i = 0; i < attributes.length; i++) {
                attributes[i] = attributes[i].trim().toLowerCase().replaceAll("[ _]", "");
            }

            String line;
            int lineNumber = 1;                                                      // header was line 1
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                String[] values = line.split(",", -1);

                try {
                    Car car = carFactory.createCarFromRowData(attributes, values);   // build a car using the column order from the header
                    if (this.add(car)) {
                        successes++;
                    } else {
                        System.out.println("Line " + lineNumber + ": duplicate VIN, car skipped.");
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Line " + lineNumber + ": car skipped. " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading car file: " + e.getMessage()
                    + " (" + successes + " cars loaded before the error)");
        }
        return (successes > 0);
    }


    /** Saves all car data to a CSV file
     *
     * @param fileNameIn the filename of the CSV file to save to
     * @return true if the data was saved successfully, false otherwise
     */
    public boolean saveToCSV(String fileNameIn) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileNameIn, false))) {
            bw.write("ID,Car Type,Model,Condition,Color,Capacity,Year,Mileage,Price,Transmission,hasTurbo,VIN,Fuel Type,Cars Available\n");

            for (Car car : this.cars.values()) {
                String line = String.format(Locale.US, "%d,%s,%s,%s,%s,%d,%d,%d,%.2f,%s,%s,%s,%s,%d\n",
                    car.getId(), car.getCarType(), car.getModel(), car.getCondition(),
                    car.getColor(), car.getCapacity(), car.getYear(), car.getMileage(),
                    car.getPrice(), car.getTransmission(), (car.hasTurbo() ? "Yes" : "No"),
                    car.getVIN(), car.getFuelType(), car.getCarsAvailable());
                bw.write(line);
            }
            return true;
        } catch (IOException e) {
            System.out.println("Warning: Could not save car data: " + e.getMessage());
            return false;
        }
    }
}