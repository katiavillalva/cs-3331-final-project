import java.util.List;
import java.util.Scanner;

/**
 * Base class for the menus shown to a logged-in user. Holds the dealership, scanner, and logger
 * every menu needs, and the helper methods shared by {@link CustomerMenu} and {@link AdminMenu}.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 1.0
 * @since November 29, 2026
 */
public abstract class UserMenu {
    /** The message shown when a menu choice is not valid */
    protected static final String INVALID_OPTION = "Invalid option. Please try again.";

    /** The column layout used when displaying users */
    private static final String USER_ROW = "%-5s %-12s %-12s %-15s %-15s %-14s %-5s %-7s %-9s";

    /** The dealership the user is working with */
    protected final CarDealership dealership;

    /** Reads the user's input from the console */
    protected final Scanner scanner;

    /** Records the user's activity */
    protected final Log logger;

    /**
     * Constructs a menu for the given dealership, scanner, and logger.
     *
     * @param dealershipIn the dealership the user is working with
     * @param scannerIn    the console scanner
     * @param loggerIn     the logger that records activity
     */
    protected UserMenu(CarDealership dealershipIn, Scanner scannerIn, Log loggerIn) {
        this.dealership = dealershipIn;
        this.scanner = scannerIn;
        this.logger = loggerIn;
    }

    /** Shows this menu until the user logs out. */
    public abstract void run();


    /**
     * Prints a prompt and reads one line of input.
     *
     * @param prompt the text to show before reading
     * @return the line entered
     */
    protected String ask(String prompt) {
        System.out.print(prompt);
        return this.scanner.nextLine();
    }

    /**
     * Asks a yes/no question.
     *
     * @param prompt the question to ask
     * @return true if the answer was "y" or "yes" (any capitalization), false otherwise
     */
    protected boolean confirm(String prompt) {
        String answer = ask(prompt).trim();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }


    /** Saves all data. Called after every change, so it only prints a message if saving fails. */
    protected void save() {
        if (!this.dealership.saveAll()) {
            System.out.println("Warning: some data could not be saved.");
        }
    }


    /**
     * Prints cars as a table with column headings, followed by the number of cars shown.
     * Prints a message instead if the list is empty.
     *
     * @param cars the cars to display
     */
    protected void displayCars(List<Car> cars) {
        if (cars.isEmpty()) {
            System.out.println("Car not found. No cars match your search.");
            return;
        }
        System.out.println(Car.HEADER);
        for (Car car : cars) {
            System.out.println(car);
        }
        System.out.println(cars.size() + (cars.size() == 1 ? " car" : " cars") + " shown.");
    }

    /**
     * Prints users as a table with all their information: ID, first name, last name, username, password,
     * money available, cars purchased, membership, and user type. Admins have no money, cars purchased,
     * or membership, so those columns are shown as "-". Prints a message instead if the list is empty.
     *
     * @param users the users to display
     */
    protected void displayUsers(List<? extends User> users) {
        if (users.isEmpty()) {
            System.out.println("Member not found.");
            return;
        }
        String header = String.format(USER_ROW, "ID", "First Name", "Last Name", "Username", "Password",
                                      "Money", "Cars", "Member", "Type");
        System.out.println(header);
        System.out.println("-".repeat(header.length()));
        for (User user : users) {
            if (user instanceof Customer customer) {
                System.out.println(String.format(USER_ROW, customer.getId(), customer.getFirstName(),
                        customer.getLastName(), customer.getUsername(), customer.getPassword(),
                        String.format("$%,.2f", customer.getMoneyAvailable()), customer.getNumCarsPurchased(),
                        customer.getIsMember() ? "Yes" : "No", customer.getUserType()));
            } else {
                System.out.println(String.format(USER_ROW, user.getId(), user.getFirstName(), user.getLastName(),
                        user.getUsername(), user.getPassword(), "-", "-", "-", user.getUserType()));
            }
        }
    }


    /**
     * Searches for a user by ID, name, or username. If several users match, displays them and asks for an ID.
     *
     * @param prompt the question to ask
     * @return the chosen user, or null if none was found
     */
    protected User findUser(String prompt) {
        String query = ask(prompt);
        List<User> matches = this.dealership.getUserRegistry().search(query);
        if (matches.isEmpty()) {
            System.out.println("Member not found. No member matches '" + query.trim() + "'.");
            return null;
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }

        displayUsers(matches);
        try {
            int id = Validator.validateWholeNumber(ask("Several users match. Enter the user's ID: "), "ID");
            User user = this.dealership.getUserRegistry().getById(id);
            if (user == null) {
                System.out.println("Member not found. No member has ID " + id + ".");
            }
            return user;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    /**
     * Searches for a car by ID, type, or model. If several cars match, displays them and asks for an ID.
     *
     * @param prompt the question to ask
     * @return the chosen car, or null if none was found
     */
    protected Car findCar(String prompt) {
        String query = ask(prompt);
        List<Car> matches = this.dealership.getInventory().search(query);
        if (matches.isEmpty()) {
            System.out.println("Car not found. No car matches '" + query.trim() + "'.");
            return null;
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }

        displayCars(matches);
        try {
            int id = Validator.validateWholeNumber(ask("Several cars match. Enter the car's ID: "), "ID");
            Car car = this.dealership.getInventory().getById(id);
            if (car == null) {
                System.out.println("Car not found. No car has ID " + id + ".");
            }
            return car;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }


    /**
     * Changes a user's username. If the new username is already taken by another user, asks for a
     * different one until a unique username is entered; entering a blank username cancels.
     *
     * @param user  the user whose username changes
     * @param actor the logged-in user making the change, used in the log
     * @throws IllegalArgumentException if the new username is blank or otherwise invalid
     */
    protected void changeUsername(User user, User actor) {
        String newUsername = Validator.validateString(ask("Enter new username: ")).toLowerCase();
        User existing = this.dealership.getUserRegistry().findByUsername(newUsername);
        while (existing != null && existing != user) {
            System.out.println("That username is already taken. Please enter a different username.");
            newUsername = Validator.validateString(ask("Enter new username (or leave blank to cancel): ")).toLowerCase();
            existing = this.dealership.getUserRegistry().findByUsername(newUsername);
        }

        String oldUsername = user.getUsername();
        user.setUsername(newUsername);
        save();
        System.out.println("Username updated successfully to: " + newUsername);
        this.logger.writeLog(actor.getUsername(), "Changed username from " + oldUsername + " to " + newUsername + ".");
    }

    /**
     * Sets a new password for a user.
     *
     * @param user  the user whose password changes
     * @param actor the logged-in user making the change, used in the log
     * @throws IllegalArgumentException if the new password is invalid
     */
    protected void changePassword(User user, User actor) {
        user.setPassword(Validator.validateString(ask("Enter new password: ")));
        save();
        System.out.println("Password updated successfully!");
        this.logger.writeLog(actor.getUsername(), "Changed password for user ID " + user.getId() + ".");
    }
}
