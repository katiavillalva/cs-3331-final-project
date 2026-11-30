import java.util.List;

/** Class with methods to check if a user input is valid format and throw exceptions with descriptive error messages. */
public class Validator {

    /** No-argument private constructor */
    private Validator() { }

    /** Returns the input if it is a valid ID format
     * @param input the String to validate
     * @param name the attribute name 
     * @return the trimmed input if it is a positive integer
     * @throws IllegalArgumentException if the input is not a positive integer
     */
    public static int validateWholeNumber(String input, String name) {
        int n = validateNonnegativeInt(input, name);
        if (n == 0) {
            throw new IllegalArgumentException("Invalid. " + name + " must be positive.");
        }
        return n;
    }

    /** Returns the input if it is a nonnegative integer
     * @param input the String to validate
     * @param name the attribute name 
     * @return the car ID if the input was a positive integer
     * @throws IllegalArgumentException if the input is not a nonnegative integer
     */
    public static int validateNonnegativeInt(String input, String name) {
        try {
            input = validateNonempty(input);
            int n = Integer.parseInt(input);
            if (n < 0) throw new IllegalArgumentException("Invalid. " + name + " cannot be negative.");
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid. " + name + " must be a whole number.");
        }
    }


    /** Checks that the input is not null or blank
     * @param input the String to validate
     * @return the trimmed input if it is nonempty
     * @throws IllegalArgumentException if the input is null, empty, or only whitespace
     */
    public static String validateNonempty(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid. Input cannot be blank.");
        }
        return input.trim();
    }

    /** Returns the lowercase input if it is one of the allowed options in the list 
     * @param input the String to validate
     * @param options the allowed lowercase values
     * @param name the attribute name used in the error message
     * @return the lowercase input if it is an allowed option
     * @throws IllegalArgumentException if the input is not one of the options
     */
    public static String validateType(String input, List<String> options, String name) {
        input = validateString(input).toLowerCase();
        if (!options.contains(input)) {
            throw new IllegalArgumentException("Invalid " + name + ". Must be one of: " + options);
        }
    return input;
    }

    /** Checks that the input is a yes or no answer, ignoring case and surrounding whitespace
    * @param input the String to validate
    * @return true if the input is "y", false if it is "n" 
    * @throws IllegalArgumentException if the input is not one of those answers
    */
    public static boolean validateConfirmation(String input) {
        String answer = validateType(input, List.of("y", "n"), "confirmation");
        return answer.equals("y");
    }

     /** Returns the input parsed as a double if it greater than or equal to 0
     * @param input the String to validate
     * @return the input as a double if it is a valid price (numeric and nonnegative)
     * @throws IllegalArgumentException if the input is invalid 
     */
    public static double validateNonnegativeDouble(String input) {
        try {
            input = validateNonempty(input);
            double price = Double.parseDouble(input);
            if (price < 0 || Double.isNaN(price) || Double.isInfinite(price)) {
                throw new IllegalArgumentException("Invalid. Amount must be a nonnegative number.");
            }
            return price;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid. Amount must be a nonnegative number.");
        }
    }

    /** Returns the trimmed input if it is nonempty and does not contain commas 
     * @param input the String to validate
     * @return the trimmed String if it is valid 
     * @throws IllegalArgumentException if the String is invalid
     */
    public static String validateString(String input) {
        input = validateNonempty(input);
        if (!input.contains(",")) {
            return input;
        } else {
            throw new IllegalArgumentException("Input cannot contain commas.");
        }
    }

    /** Returns the input as a double if it is a number greater than 0
     * @param input the String to validate
     * @param name the attribute name used in the error message
     * @return the number
     * @throws IllegalArgumentException if the input is blank, not a number, or not greater than 0
     */
    public static double validatePositiveDouble(String input, String name) {
        double number = validateNonnegativeDouble(input);
        if (number == 0) {
            throw new IllegalArgumentException("Invalid. " + name + " must be greater than 0.");
        }
    return number;
    }

    /** Returns the VIN in uppercase if it is exactly 17 letters or digits
     * @param input the String to validate
     * @return the trimmed VIN in uppercase
     * @throws IllegalArgumentException if the VIN is blank or is not exactly 17 letters or digits
     */
    public static String validateVIN(String input) {
        String vin = validateNonempty(input).toUpperCase();
        if (!vin.matches("[A-Z0-9]{17}")) {
            throw new IllegalArgumentException("Invalid. VIN must be exactly 17 letters or digits.");
        }
        return vin;
    }
}