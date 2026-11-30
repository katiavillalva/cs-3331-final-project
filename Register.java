
import java.util.Scanner;

/**
 * Abstract base class with template method for registering a user.
 * Subclasses decide the user type, the starting balance, the membership, and how the
 * registration is logged: {@link UserRegister} for guests and {@link AdminRegister} for admins.
 * Each value is checked as soon as it is entered; an invalid value shows the reason and is asked for again.
 * Typing "cancel" at any prompt stops the registration.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.6
 * @since November 17, 2026
 */
public abstract class Register {
    /** The dealership the new user will register with */
    protected final CarDealership dealership;

    /** Records system activity for the dealership */
    protected final Log logger;

    /**
     * Constructs a Register object with a given dealership and logger.
     *
     * @param dealership the dealership that stores the new user
     * @param logger     the logger that records the registration
     */
    protected Register(CarDealership dealership, Log logger) {
        this.dealership = dealership;
        this.logger = logger;
    }

    /**
     * Template method for registration logic. The steps always run in the same order. Each value is
     * checked as soon as it is entered; an invalid value shows the reason and is asked for again.
     * Typing "cancel" at any prompt stops the registration. The user factory checks every value again
     * when the user is created. On success, the new user's ID is displayed.
     *
     * @param scanner the active scanner reading input from the console
     * @return true if the registration was successful, false if it was cancelled or failed
     */
    public final boolean register(Scanner scanner) {
        System.out.println("\nRegistering a new user");
        System.out.println("(Type '" + Menu.CANCEL_WORD + "' at any prompt to cancel.)\n");
        try {
            String userType = getUserType(scanner);
            String firstName = Menu.askUntilValid(scanner, "Enter first name: ", Validator::validateString);
            String lastName = Menu.askUntilValid(scanner, "Enter last name: ", Validator::validateString);
            String username = Menu.askUntilValid(scanner, "Enter username: ", this::validateNewUsername);
            String password = Menu.askUntilValid(scanner, "Enter password: ", Validator::validateString);
            double moneyAvailable = getMoneyAvailable(scanner);
            boolean isMember = getIsMember(scanner);

            boolean success = this.dealership.addUser(userType, firstName, lastName, username, password,
                                                      String.valueOf(moneyAvailable), String.valueOf(isMember));
            if (success) {
                int newId = this.dealership.getUserRegistry().findByUsername(username).getId();
                System.out.println("\nRegistered successfully! Your user ID is " + newId + ".\n");
                logRegistration(username);
            } else {
                System.out.println("\nRegistration failed. That username is already taken.\n");
            }
            return success;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + " No account was created.");
            return false;
        }
    }

    /**
     * Checks that a username is valid and not already used by another user.
     *
     * @param input the username entered
     * @return the username in lowercase
     * @throws IllegalArgumentException if the username is blank, contains a comma, or is already taken
     */
    private String validateNewUsername(String input) {
        String username = Validator.validateString(input).toLowerCase();
        if (this.dealership.getUserRegistry().findByUsername(username) != null) {
            throw new IllegalArgumentException("Invalid. Username already exists.");
        }
        return username;
    }

    /**
     * Gets the type of user to register. Implementations ask again until the input is valid.
     * @param scanner the active scanner reading input from the console
     * @return "admin" or "customer"
     * @throws IllegalArgumentException if the user types "cancel"
     */
    protected abstract String getUserType(Scanner scanner);

    /**
     * Gets the new user's starting balance. Implementations ask again until the input is valid.
     * @param scanner the active scanner reading input from the console
     * @return the initial money available (0 for admins)
     * @throws IllegalArgumentException if the user types "cancel"
     */
    protected abstract double getMoneyAvailable(Scanner scanner);

    /**
     * Gets whether the new user is a member. Implementations ask again until the input is valid.
     * @param scanner the active scanner reading input from the console
     * @return true if the new user is a member, false otherwise
     * @throws IllegalArgumentException if the user types "cancel"
     */
    protected abstract boolean getIsMember(Scanner scanner);

    /**
     * Writes the successful registration to the log.
     * @param username the username of the new user
     */
    protected abstract void logRegistration(String username);
}
