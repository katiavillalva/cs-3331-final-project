import java.util.List;
import java.util.Scanner;

/**
 * Class which handles the logic for a logged-in admin registering a new user in the system.
 * Admins can register both customer and admin accounts.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 1.6
 * @since November 17, 2026
 */
public class AdminRegister extends Register {
    /** The allowed user types, in lowercase */
    private static final List<String> USER_TYPES = List.of("admin", "customer");

    /** The logged-in admin who is registering the new user */
    private final Admin admin;

    /** The type of user being registered, set in getUserType */
    private String userType;

    /**
     * Constructs an AdminRegister object with a given dealership, logger, and admin.
     *
     * @param dealership the dealership that stores the new user
     * @param logger     the logger that records the registration
     * @param admin      the logged-in admin registering the new user
     */
    public AdminRegister(CarDealership dealership, Log logger, Admin admin) {
        super(dealership, logger);
        this.admin = admin;
    }

    /**
     * Gets the type of user to register from the user input, asking again until it is valid.
     * @param scanner the scanner reading input from the console
     * @return "admin" or "customer"
     * @throws IllegalArgumentException if the user types "cancel"
     */
    @Override
    protected String getUserType(Scanner scanner) {
        this.userType = Menu.askUntilValid(scanner, "Enter user type (admin or customer): ", this::checkUserType);
        return this.userType;
    }

    /**
     * Checks that a user type is admin or customer (any capitalization).
     *
     * @param input the user type entered
     * @return the user type in lowercase
     * @throws IllegalArgumentException if it is not one of the allowed types
     */
    private String checkUserType(String input) {
        return Validator.validateType(input, USER_TYPES, "user type");
    }

    /**
     * Gets the new user's starting balance from the user input, asking again until it is valid.
     * Only customers have a balance, so admins start at 0.
     * @param scanner the scanner reading input from the console
     * @return the initial money available (0 or more)
     * @throws IllegalArgumentException if the user types "cancel"
     */
    @Override
    protected double getMoneyAvailable(Scanner scanner) {
        if (this.userType.equals("admin")) {
            return 0.0;
        }
        return Menu.askUntilValid(scanner, "Enter initial money available ($): ", Validator::validateNonnegativeDouble);
    }

    /**
     * Gets whether the new user is a member, asking again until the answer is y or n.
     * Only customers can be members, so admins are never members.
     * @param scanner the scanner reading input from the console
     * @return true if the new user is a member, false otherwise
     * @throws IllegalArgumentException if the user types "cancel"
     */
    @Override
    protected boolean getIsMember(Scanner scanner) {
        if (this.userType.equals("admin")) {
            return false;
        }
        return Menu.askUntilValid(scanner, "Make this customer a member? (y/n): ", Validator::validateConfirmation);
    }

    /**
     * Writes the successful registration to the log under the admin's username.
     * @param username the username of the new user
     */
    @Override
    protected void logRegistration(String username) {
        this.logger.writeLog(this.admin.getUsername(), "Added new " + this.userType + " account with username: " + username);
    }
}
