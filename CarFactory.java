import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates Car objects of the correct subclass (Sedan, SUV, Hatchback, or Pickup), either from values
 * entered by an admin or from a row of a CSV file. Every attribute except hasTurbo must be valid;
 * a blank or unrecognised hasTurbo value is treated as false.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 1.4
 * @since November 29, 2026
 */
public class CarFactory {
    /** The allowed car types, in lowercase */
    public static final List<String> CAR_TYPES = List.of("sedan", "suv", "hatchback", "pickup");

    /** The allowed car conditions, in lowercase */
    public static final List<String> CONDITION_TYPES = List.of("new", "used");

    /** The ID to assign to the next car added by an admin */
    private int nextId = 1;

    /** No-argument CarFactory constructor */
    public CarFactory() { }

    /**
     * Creates a new car from values entered by an admin and assigns it the next available ID.
     *
     * @param carTypeIn the car type (Sedan, SUV, Hatchback, or Pickup, any capitalization)
     * @param modelIn the make and model name
     * @param conditionIn the condition (New or Used, any capitalization)
     * @param priceIn the base price in USD (greater than 0)
     * @param colorIn the exterior color
     * @param capacityIn the passenger seating capacity (greater than 0)
     * @param yearIn the model year (greater than 0)
     * @param mileageIn the mileage in miles (0 or more)
     * @param transmissionIn the transmission type (e.g. Automatic, Manual)
     * @param hasTurboIn "Yes" or "true" if the car has a turbocharger; anything else, including blank, means no
     * @param fuelTypeIn the fuel type (e.g. Gasoline, Diesel)
     * @param vinIn the 17-character Vehicle Identification Number
     * @param carsAvailableIn the number of cars available for sale (0 or more)
     * @return the new car, of the subclass matching its type
     * @throws IllegalArgumentException if any attribute other than hasTurbo is invalid
     */
    public Car createCar(String carTypeIn, String modelIn, String conditionIn, String priceIn,
                         String colorIn, String capacityIn, String yearIn, String mileageIn,
                         String transmissionIn, String hasTurboIn, String fuelTypeIn,
                         String vinIn, String carsAvailableIn) {
        Car car = buildCar(String.valueOf(this.nextId), carTypeIn, modelIn, conditionIn, priceIn, colorIn,
                           capacityIn, yearIn, mileageIn, transmissionIn, hasTurboIn, fuelTypeIn,
                           vinIn, carsAvailableIn);
        this.nextId++;                                   // only used up once the car is valid
        return car;
    }

    /**
     * Creates a car from one row of a CSV file, keeping the ID saved in the file. Columns are matched
     * by name using the header, so they can be in any order. Also moves the ID counter past this car's
     * ID so cars added later never reuse it.
     *
     * @param attributesIn the column names from the header, lowercased with spaces and underscores removed
     * @param valuesIn the values from one row, in the same order as the header
     * @return the car described by the row
     * @throws IllegalArgumentException if the row has the wrong number of values, a column is missing,
     *                                  or any attribute other than hasTurbo is invalid
     */
    public Car createCarFromRowData(String[] attributesIn, String[] valuesIn) {
        if (valuesIn.length != attributesIn.length) {
            throw new IllegalArgumentException("Expected " + attributesIn.length
                    + " values but found " + valuesIn.length + ".");
        }

        Map<String, String> row = new HashMap<>();
        for (int i = 0; i < attributesIn.length; i++) {
            row.put(attributesIn[i], valuesIn[i]);
        }

        Car car = buildCar(getValue(row, "id"), getValue(row, "cartype"), getValue(row, "model"),
                           getValue(row, "condition"), getValue(row, "price"), getValue(row, "color"),
                           getValue(row, "capacity"), getValue(row, "year"), getValue(row, "mileage"),
                           getValue(row, "transmission"), row.getOrDefault("hasturbo", ""),
                           getValue(row, "fueltype"), getValue(row, "vin"), getValue(row, "carsavailable"));

        this.nextId = Math.max(this.nextId, car.getId() + 1);
        return car;
    }

    /**
     * Makes sure cars created later get an ID higher than the given one. Used for IDs that are
     * still in use elsewhere, such as the car IDs on invoices, even if that car was deleted.
     *
     * @param idIn an ID that must never be given to a new car
     */
    public void reserveId(int idIn) {
        this.nextId = Math.max(this.nextId, idIn + 1);
    }

    /**
     * Validates every attribute and creates the car subclass that matches the car type.
     *
     * @return the new car
     * @throws IllegalArgumentException if any attribute other than hasTurbo is invalid
     */
    private Car buildCar(String idIn, String carTypeIn, String modelIn, String conditionIn, String priceIn,
                         String colorIn, String capacityIn, String yearIn, String mileageIn,
                         String transmissionIn, String hasTurboIn, String fuelTypeIn,
                         String vinIn, String carsAvailableIn) {
        int id = Validator.validateWholeNumber(idIn, "ID");
        String carType = Validator.validateType(carTypeIn, CAR_TYPES, "car type");
        String model = Validator.validateString(modelIn);
        String condition = Validator.validateType(conditionIn, CONDITION_TYPES, "condition");
        condition = condition.substring(0, 1).toUpperCase() + condition.substring(1);   // "new" becomes "New"
        double price = Validator.validateNonnegativeDouble(priceIn);
        if (price == 0) {
            throw new IllegalArgumentException("Invalid. Price must be greater than 0.");
        }
        String color = Validator.validateString(colorIn);
        int capacity = Validator.validateWholeNumber(capacityIn, "Capacity");
        int year = Validator.validateWholeNumber(yearIn, "Year");
        int mileage = Validator.validateNonnegativeInt(mileageIn, "Mileage");
        String transmission = Validator.validateString(transmissionIn);
        String fuelType = Validator.validateString(fuelTypeIn);
        String vin = Validator.validateString(vinIn).toUpperCase();
        if (vin.length() != 17) {
            throw new IllegalArgumentException("Invalid. VIN must be exactly 17 characters.");
        }
        int carsAvailable = Validator.validateNonnegativeInt(carsAvailableIn, "Cars available");

        String turbo = (hasTurboIn == null) ? "" : hasTurboIn.trim();
        boolean hasTurbo = turbo.equalsIgnoreCase("yes") || turbo.equalsIgnoreCase("true");   // blank or anything else means false

        return switch (carType) {
            case "sedan" -> new Sedan(id, model, condition, price, color, capacity, year,
                                      mileage, transmission, hasTurbo, fuelType, vin, carsAvailable);
            case "suv" -> new SUV(id, model, condition, price, color, capacity, year,
                                  mileage, transmission, hasTurbo, fuelType, vin, carsAvailable);
            case "hatchback" -> new Hatchback(id, model, condition, price, color, capacity, year,
                                              mileage, transmission, hasTurbo, fuelType, vin, carsAvailable);
            case "pickup" -> new Pickup(id, model, condition, price, color, capacity, year,
                                        mileage, transmission, hasTurbo, fuelType, vin, carsAvailable);
            default -> throw new IllegalArgumentException("Unknown car type: " + carTypeIn);
        };
    }

    /**
     * Gets a value from a CSV row by column name.
     *
     * @param row the row's values, keyed by column name
     * @param column the column name to look up
     * @return the value in that column
     * @throws IllegalArgumentException if the file has no column with that name
     */
    private static String getValue(Map<String, String> row, String column) {
        String value = row.get(column);
        if (value == null) {
            throw new IllegalArgumentException("Missing column '" + column + "' in the file header.");
        }
        return value;
    }
}
