import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates User objects of the correct subclass (Admin or Customer), either from values entered
 * in the program or from a row of a CSV file. Every attribute must be valid except a customer's
 * membership, which is treated as false when blank or unrecognised. An admin's money, cars purchased,
 * and membership values are ignored. Usernames are stored in lowercase so they match regardless of
 * capitalization.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 1.1
 * @since November 29, 2026
 */
public class UserFactory {
    /** The allowed user types, in lowercase */
    public static final List<String> USER_TYPES = List.of("admin", "customer");

    /** The ID to assign to the next user created in the program */
    private int nextId = 1;

    /** No-argument UserFactory constructor */
    public UserFactory() { }

    /**
     * Creates a new user from values entered in the program and assigns it the next available ID.
     * New customers start with 0 cars purchased.
     *
     * @param userTypeIn the user type (Admin or Customer, any capitalization)
     * @param firstNameIn the user's first name
     * @param lastNameIn the user's last name
     * @param usernameIn the user's username (stored in lowercase)
     * @param passwordIn the user's password
     * @param moneyAvailableIn the customer's starting funds (0 or more); ignored for admins
     * @param isMemberIn "true" or "yes" if the customer is a member; anything else, including blank, means no;
     *                   ignored for admins
     * @return the new user, of the subclass matching its type
     * @throws IllegalArgumentException if any attribute other than membership is invalid
     */
    public User createUser(String userTypeIn, String firstNameIn, String lastNameIn, String usernameIn,
                           String passwordIn, String moneyAvailableIn, String isMemberIn) {
        User user = buildUser(String.valueOf(this.nextId), userTypeIn, firstNameIn, lastNameIn, usernameIn,
                              passwordIn, moneyAvailableIn, "0", isMemberIn);
        this.nextId++;                                   
        return user;
    }

    /**
     * Creates a user from one row of a CSV file, keeping the ID saved in the file. Columns are matched
     * by name using the header, so they can be in any order. The membership column is found by any header
     * ending in "membership", since its name includes the dealership name. Also moves the ID counter past
     * this user's ID so users added later never reuse it.
     *
     * @param attributesIn the column names from the header, lowercased with spaces and underscores removed
     * @param valuesIn the values from one row, in the same order as the header
     * @return the user described by the row
     * @throws IllegalArgumentException if the row has the wrong number of values, a column is missing,
     *                                  or any attribute other than membership is invalid
     */
    public User createUserFromRowData(String[] attributesIn, String[] valuesIn) {
        if (valuesIn.length != attributesIn.length) {
            throw new IllegalArgumentException("Expected " + attributesIn.length
                    + " values but found " + valuesIn.length + ".");
        }

        Map<String, String> row = new HashMap<>();
        String membership = "";
        for (int i = 0; i < attributesIn.length; i++) {
            row.put(attributesIn[i], valuesIn[i]);
            if (attributesIn[i].endsWith("membership")) {
                membership = valuesIn[i];
            }
        }

        User user = buildUser(getValue(row, "id"), getValue(row, "usertype"), getValue(row, "firstname"),
                              getValue(row, "lastname"), getValue(row, "username"), getValue(row, "password"),
                              getValue(row, "moneyavailable"), getValue(row, "carspurchased"), membership);

        this.nextId = Math.max(this.nextId, user.getId() + 1);
        return user;
    }

    /**
     * Makes sure users created later get an ID higher than the given one. Used for IDs that are
     * still in use elsewhere, such as the customer IDs on invoices, even if that user was deleted.
     *
     * @param idIn an ID that must never be given to a new user
     */
    public void reserveId(int idIn) {
        this.nextId = Math.max(this.nextId, idIn + 1);
    }

    /**
     * Validates every attribute and creates the user subclass that matches the user type.
     *
     * @return the new user
     * @throws IllegalArgumentException if any attribute other than membership is invalid
     */
    private User buildUser(String idIn, String userTypeIn, String firstNameIn, String lastNameIn,
                           String usernameIn, String passwordIn, String moneyAvailableIn,
                           String carsPurchasedIn, String isMemberIn) {
        int id = Validator.validateWholeNumber(idIn, "ID");
        String userType = Validator.validateType(userTypeIn, USER_TYPES, "user type");
        String firstName = Validator.validateString(firstNameIn);
        String lastName = Validator.validateString(lastNameIn);
        String username = Validator.validateString(usernameIn).toLowerCase();   
        String password = Validator.validateString(passwordIn);

        if (userType.equals("admin")) {
            return new Admin(firstName, lastName, id, username, password);
        }

        double moneyAvailable = Validator.validateNonnegativeDouble(moneyAvailableIn);
        int carsPurchased = Validator.validateNonnegativeInt(carsPurchasedIn, "Cars purchased");
        String member = (isMemberIn == null) ? "" : isMemberIn.trim();
        boolean isMember = member.equalsIgnoreCase("true") || member.equalsIgnoreCase("yes");   // blank or anything else means false

        Customer customer = new Customer(firstName, lastName, id, username, password);
        customer.addFunds(moneyAvailable);               
        customer.setNumCarsPurchased(carsPurchased);
        customer.setIsMember(isMember);
        return customer;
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
