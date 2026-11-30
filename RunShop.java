
import java.util.List;
import java.util.Scanner;

/**
 * Driver class for the dealership system. Loads the data, shows the main menu (Register, Login, Exit),
 * handles registration and login, opens the menu for the logged-in user's role, and saves the data on exit.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 6.0
 * @since November 28, 2026
 */
public class RunShop {
    /** The file storing the activity log */
    private static final String LOG_FILENAME = "log.txt";

    /** The number of login attempts allowed before returning to the main menu */
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    /** Writes user and system activity to the log file */
    private static final Log LOGGER = new Log(LOG_FILENAME);

    /** The dealership managed by the system */
    private static final CarDealership DEALERSHIP = new CarDealership("MinerCars");

    /**
     * Main method which loads the dealership data, runs the main menu loop, and opens the
     * customer or admin menu after a successful login. Typing "exit" also leaves the main menu.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        try {
            System.out.println("Starting " + DEALERSHIP.getName() + " Dealership System...");
            if (DEALERSHIP.loadAll()) {
                LOGGER.writeLog("System", "Loaded inventory, user, and invoice data.");
            } else {
                System.out.println("Warning: users or cars could not be loaded.");
            }

            Scanner scanner = new Scanner(System.in);
            Menu mainMenu = new Menu(List.of("Register", "Login", "Exit"), DEALERSHIP.getName() + " - MAIN MENU");
            boolean running = true;
            while (running) {
                mainMenu.displayOptions();
                String input = scanner.nextLine().trim();

                switch (input.toLowerCase()) {
                    case "1" -> runRegisterMenu(scanner);
                    case "2" -> {
                        User user = login(scanner);
                        if (user instanceof Admin admin) {
                            new AdminMenu(DEALERSHIP, scanner, LOGGER, admin).run();
                        } else if (user instanceof Customer customer) {
                            new CustomerMenu(DEALERSHIP, scanner, LOGGER, customer).run();
                        }
                    }
                    case "3", "exit" -> running = false;
                    default -> System.out.println("Invalid option. Please try again.");
                }
            }

            if (DEALERSHIP.saveAll()) {
                System.out.println("All data saved.");
                LOGGER.writeLog("System", "Saved car inventory, users, and invoices.");
            } else {
                System.out.println("Warning: some data could not be saved.");
            }
            System.out.println("Exiting system. Thank you for visiting " + DEALERSHIP.getName() + "!");
            LOGGER.writeLog("System", "Exited application.");
            scanner.close();
        } catch (Exception e) {
            System.out.println("A critical error occurred, exiting the system.");
            e.printStackTrace();
        }
    }

    /**
     * Displays the register menu (As a Customer, Back). Registering a customer uses the UserRegister class,
     * then shows this menu again; Back returns to the main menu.
     *
     * @param scanner active console scanner
     */
    private static void runRegisterMenu(Scanner scanner) {
        Menu menu = new Menu(List.of("As a Customer", "Back"), "REGISTER");
        boolean registering = true;
        while (registering) {
            switch (menu.getChoice(scanner)) {
                case 1 -> {
                    new UserRegister(DEALERSHIP, LOGGER).register(scanner);
                    if (!DEALERSHIP.saveAll()) {
                        System.out.println("Warning: some data could not be saved.");
                    }
                }
                case 2 -> registering = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Asks for a username and password until they match a user or the attempts run out.
     *
     * @param scanner active console scanner
     * @return the logged-in user, or null if every attempt failed
     */
    private static User login(Scanner scanner) {
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();

            User user = DEALERSHIP.getUserRegistry().findByUsername(username);
            if (user != null && user.checkPassword(password)) {
                System.out.println("Welcome, " + user.getFirstName() + "!");
                LOGGER.writeLog(user.getUsername(), "Logged in.");
                return user;
            }
            System.out.println("Incorrect username or password. Attempts left: " + (MAX_LOGIN_ATTEMPTS - attempt));
        }
        System.out.println("Too many failed attempts.");
        LOGGER.writeLog("System", "Failed login: too many attempts.");
        return null;
    }
}
