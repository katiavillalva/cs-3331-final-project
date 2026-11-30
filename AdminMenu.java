import java.util.List;
import java.util.Scanner;

/**
 * The menu shown to a logged-in administrator. Lets the admin manage users and cars and see
 * revenue reports.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 1.1
 * @since November 29, 2026
 */
public class AdminMenu extends UserMenu {
    /** The administrator who is logged in */
    private final Admin admin;

    /**
     * Constructs the menu for a logged-in administrator.
     *
     * @param dealershipIn the dealership the admin is managing
     * @param scannerIn    the console scanner
     * @param loggerIn     the logger that records activity
     * @param adminIn      the logged-in admin
     */
    public AdminMenu(CarDealership dealershipIn, Scanner scannerIn, Log loggerIn, Admin adminIn) {
        super(dealershipIn, scannerIn, loggerIn);
        this.admin = adminIn;
    }

    /** Displays the administrator menu (Manage Users, Manage Cars, Get Revenue, Logout) until the admin logs out. */
    @Override
    public void run() {
        Menu menu = new Menu(List.of("Manage Users", "Manage Cars", "Get Revenue", "Logout"), "ADMINISTRATOR MENU");
        boolean running = true;
        while (running) {
            switch (menu.getChoice(this.scanner)) {
                case 1 -> runManageUsersMenu();
                case 2 -> runManageCarsMenu();
                case 3 -> handleGetRevenue();
                case 4 -> {
                    running = false;
                    System.out.println("Logged out successfully.");
                    this.logger.writeLog(this.admin.getUsername(), "Admin logged out.");
                }
                default -> System.out.println(INVALID_OPTION);
            }
        }
    }


    /** Menu for managing users (Add, View, Update, Delete, Back). */
    private void runManageUsersMenu() {
        Menu menu = new Menu(List.of("Add", "View", "Update", "Delete", "Back"), "MANAGE USERS");
        boolean managing = true;
        while (managing) {
            switch (menu.getChoice(this.scanner)) {
                case 1 -> handleAddUser();
                case 2 -> handleViewUsers();
                case 3 -> handleUpdateUser();
                case 4 -> handleDeleteUser();
                case 5 -> managing = false;
                default -> System.out.println(INVALID_OPTION);
            }
        }
    }

    /** Adds a new customer or admin by using the AdminRegister class. */
    private void handleAddUser() {
        new AdminRegister(this.dealership, this.logger, this.admin).register(this.scanner);
        save();
    }

    /**
     * Shows the view options (Display all members, Search for a member), runs the chosen one,
     * and returns to the Manage Users menu.
     */
    private void handleViewUsers() {
        Menu menu = new Menu(List.of("Display all members", "Search for a member", "Back"), "VIEW MEMBERS");
        switch (menu.getChoice(this.scanner)) {
            case 1 -> {
                displayUsers(this.dealership.getUserRegistry().getAll());
                this.logger.writeLog(this.admin.getUsername(), "Displayed all members.");
            }
            case 2 -> {
                String query = ask("Enter ID, name, or username to search: ");
                displayUsers(this.dealership.getUserRegistry().search(query));
                this.logger.writeLog(this.admin.getUsername(), "Searched for member: " + query.trim());
            }
            case 3 -> { }
            default -> System.out.println(INVALID_OPTION);
        }
    }

    /**
     * Searches for a member by ID, name, or username. If found, shows the update options
     * (Change Name, Change Username, Change Password), runs the chosen one, and returns to the
     * Manage Users menu.
     */
    private void handleUpdateUser() {
        User target = findUser("Enter ID, name, or username of the member to update: ");
        if (target == null) {
            return;
        }
        displayUsers(List.of(target));

        Menu menu = new Menu(List.of("Change Name", "Change Username", "Change Password", "Back"), "UPDATE MEMBER");
        try {
            switch (menu.getChoice(this.scanner)) {
                case 1 -> {
                    String firstName = Validator.validateString(ask("Enter new first name: "));
                    String lastName = Validator.validateString(ask("Enter new last name: "));
                    target.setFirstName(firstName);
                    target.setLastName(lastName);
                    save();
                    System.out.println("Name updated successfully!");
                    this.logger.writeLog(this.admin.getUsername(), "Updated name for user ID " + target.getId() + ".");
                }
                case 2 -> changeUsername(target, this.admin);
                case 3 -> changePassword(target, this.admin);
                case 4 -> { }
                default -> System.out.println(INVALID_OPTION);
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + " Update cancelled.");
        }
    }

    /**
     * Searches for a member by ID, name, or username and deletes them after confirmation.
     * An admin cannot delete their own account.
     */
    private void handleDeleteUser() {
        User target = findUser("Enter ID, name, or username of the member to delete: ");
        if (target == null) {
            return;
        }
        if (target == this.admin) {
            System.out.println("You cannot delete your own account while logged in.");
            this.logger.writeLog(this.admin.getUsername(), "Attempted to delete own account.");
            return;
        }

        displayUsers(List.of(target));
        if (confirm("Are you sure you want to delete this member? (y/n): ")
                && this.dealership.getUserRegistry().delete(target)) {
            save();
            System.out.println("Member deleted successfully.");
            this.logger.writeLog(this.admin.getUsername(),
                    "Deleted user ID " + target.getId() + " (" + target.getUsername() + ").");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }


    /** Menu for managing cars (Add, View, Update, Delete, Back). */
    private void runManageCarsMenu() {
        Menu menu = new Menu(List.of("Add", "View", "Update", "Delete", "Back"), "MANAGE CARS");
        boolean managing = true;
        while (managing) {
            int choice = menu.getChoice(this.scanner);
            try {
                switch (choice) {
                    case 1 -> handleAddCar();
                    case 2 -> handleViewCars();
                    case 3 -> handleUpdateCar();
                    case 4 -> handleDeleteCar();
                    case 5 -> managing = false;
                    default -> System.out.println(INVALID_OPTION);
                }
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Operation cancelled.");
            }
        }
    }

    /**
     * Reads the details of a new car and adds it to the inventory with a new car ID. Each value is
     * checked as soon as it is entered; an invalid value shows the reason and is asked for again.
     * Typing "cancel" at any prompt stops without adding the car.
     */
    private void handleAddCar() {
        System.out.println("\nAdd a new car to the inventory");
        System.out.println("(Type '" + Menu.CANCEL_WORD + "' at any prompt to cancel.)\n");
        try {
            String carType = Menu.askUntilValid(this.scanner, "Car Type (Sedan, SUV, Hatchback, Pickup): ",
                    this::checkCarType);
            String model = Menu.askUntilValid(this.scanner, "Model: ", Validator::validateString);
            String condition = Menu.askUntilValid(this.scanner, "Condition (New, Used): ", this::checkCondition);
            String color = Menu.askUntilValid(this.scanner, "Color: ", Validator::validateString);
            int capacity = Menu.askUntilValid(this.scanner, "Capacity (passengers): ", this::checkCapacity);
            int mileage = Menu.askUntilValid(this.scanner, "Mileage: ", this::checkMileage);
            String fuelType = Menu.askUntilValid(this.scanner, "Fuel Type: ", Validator::validateString);
            String transmission = Menu.askUntilValid(this.scanner, "Transmission: ", Validator::validateString);
            String vin = Menu.askUntilValid(this.scanner, "VIN (17 characters): ", this::validateNewVin);
            double price = Menu.askUntilValid(this.scanner, "Price ($): ", this::validatePositivePrice);
            int stock = Menu.askUntilValid(this.scanner, "Cars Available: ", this::checkCarsAvailable);
            int year = Menu.askUntilValid(this.scanner, "Year: ", this::checkYear);
            boolean hasTurbo = Menu.askUntilValid(this.scanner, "Turbo? (y/n, blank for no): ", this::checkTurbo);

            // Every value is already valid; the car factory checks them again when it creates the car
            if (this.dealership.addCar(carType, model, condition, String.valueOf(price), color,
                                       String.valueOf(capacity), String.valueOf(year), String.valueOf(mileage),
                                       transmission, hasTurbo ? "Yes" : "No", fuelType, vin, String.valueOf(stock))) {
                save();
                System.out.println("Car added successfully to inventory!");
                this.logger.writeLog(this.admin.getUsername(), "Added new car: " + model);
            } else {
                System.out.println("A car with that VIN is already in the inventory. Car not added.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + " No car was added.");
        }
    }


    /**
     * Checks that a car type is Sedan, SUV, Hatchback, or Pickup (any capitalization).
     *
     * @param input the car type entered
     * @return the car type in lowercase
     * @throws IllegalArgumentException if it is not one of the allowed types
     */
    private String checkCarType(String input) {
        return Validator.validateType(input, CarFactory.CAR_TYPES, "car type");
    }

    /**
     * Checks that a condition is New or Used (any capitalization).
     *
     * @param input the condition entered
     * @return the condition in lowercase
     * @throws IllegalArgumentException if it is not one of the allowed conditions
     */
    private String checkCondition(String input) {
        return Validator.validateType(input, CarFactory.CONDITION_TYPES, "condition");
    }

    /**
     * Checks that a capacity is a whole number greater than 0.
     *
     * @param input the capacity entered
     * @return the capacity
     * @throws IllegalArgumentException if it is not a positive whole number
     */
    private int checkCapacity(String input) {
        return Validator.validateWholeNumber(input, "Capacity");
    }

    /**
     * Checks that a mileage is a whole number of 0 or more.
     *
     * @param input the mileage entered
     * @return the mileage
     * @throws IllegalArgumentException if it is not a whole number of 0 or more
     */
    private int checkMileage(String input) {
        return Validator.validateNonnegativeInt(input, "Mileage");
    }

    /**
     * Checks that the number of cars available is a whole number of 0 or more.
     *
     * @param input the number entered
     * @return the number of cars available
     * @throws IllegalArgumentException if it is not a whole number of 0 or more
     */
    private int checkCarsAvailable(String input) {
        return Validator.validateNonnegativeInt(input, "Cars available");
    }

    /**
     * Checks that a year is a whole number greater than 0.
     *
     * @param input the year entered
     * @return the year
     * @throws IllegalArgumentException if it is not a positive whole number
     */
    private int checkYear(String input) {
        return Validator.validateWholeNumber(input, "Year");
    }

    /**
     * Checks a turbo answer. A blank answer means no turbo.
     *
     * @param input the answer entered
     * @return true for y, false for n or blank
     * @throws IllegalArgumentException if the answer is not y, n, or blank
     */
    private boolean checkTurbo(String input) {
        if (input.isBlank()) {
            return false;
        }
        return Validator.validateConfirmation(input);
    }

    /**
     * Checks that a VIN is 17 characters long and not already used by a car in the inventory.
     *
     * @param input the VIN entered
     * @return the VIN in uppercase
     * @throws IllegalArgumentException if the VIN is blank, the wrong length, or already in use
     */
    private String validateNewVin(String input) {
        String vin = Validator.validateString(input).toUpperCase();
        if (vin.length() != 17) {
            throw new IllegalArgumentException("Invalid. VIN must be exactly 17 characters.");
        }
        for (Car car : this.dealership.getInventory().getAll()) {
            if (car.getVIN().equalsIgnoreCase(vin)) {
                throw new IllegalArgumentException("Invalid. A car with that VIN is already in the inventory.");
            }
        }
        return vin;
    }

    /**
     * Checks that a price is a number greater than 0.
     *
     * @param input the price entered
     * @return the price
     * @throws IllegalArgumentException if the price is not a number or is 0 or less
     */
    private double validatePositivePrice(String input) {
        double price = Validator.validateNonnegativeDouble(input);
        if (price == 0) {
            throw new IllegalArgumentException("Invalid. Price must be greater than 0.");
        }
        return price;
    }

    /**
     * Shows the view options (Display all cars, Search for a car), runs the chosen one,
     * and returns to the Manage Cars menu.
     */
    private void handleViewCars() {
        Menu menu = new Menu(List.of("Display all cars", "Search for a car", "Back"), "VIEW CARS");
        switch (menu.getChoice(this.scanner)) {
            case 1 -> {
                displayCars(this.dealership.getInventory().getAll());
                this.logger.writeLog(this.admin.getUsername(), "Displayed all cars.");
            }
            case 2 -> {
                String query = ask("Enter ID, car type, or model to search: ");
                displayCars(this.dealership.getInventory().search(query));
                this.logger.writeLog(this.admin.getUsername(), "Searched for car: " + query.trim());
            }
            case 3 -> { }
            default -> System.out.println(INVALID_OPTION);
        }
    }

    /**
     * Searches for a car by ID, car type, or model. If found, shows the update options
     * (Change Price, Change Cars Available), runs the chosen one, and returns to the Manage Cars menu.
     *
     * @throws IllegalArgumentException if the new price or count is invalid
     */
    private void handleUpdateCar() {
        Car target = findCar("Enter ID, car type, or model of the car to update: ");
        if (target == null) {
            return;
        }
        displayCars(List.of(target));

        Menu menu = new Menu(List.of("Change Price", "Change Cars Available", "Back"), "UPDATE CAR");
        switch (menu.getChoice(this.scanner)) {
            case 1 -> {
                target.setPrice(Validator.validateNonnegativeDouble(ask("Enter new price ($): ")));
                save();
                System.out.println("Price updated successfully!");
                this.logger.writeLog(this.admin.getUsername(), "Updated price for car ID " + target.getId() + ".");
            }
            case 2 -> {
                target.setCarsAvailable(Validator.validateNonnegativeInt(ask("Enter new count of cars available: "), "Cars available"));
                save();
                System.out.println("Cars available updated successfully!");
                this.logger.writeLog(this.admin.getUsername(), "Updated cars available for car ID " + target.getId() + ".");
            }
            case 3 -> { }
            default -> System.out.println(INVALID_OPTION);
        }
    }

    /** Searches for a car by ID, car type, or model and deletes it after confirmation. */
    private void handleDeleteCar() {
        Car target = findCar("Enter ID, car type, or model of the car to delete: ");
        if (target == null) {
            return;
        }

        displayCars(List.of(target));
        if (confirm("Are you sure you want to delete car with ID " + target.getId() + "? (y/n): ")
                && this.dealership.getInventory().delete(target.getId())) {
            save();
            System.out.println("Car " + target.getId() + " deleted successfully from inventory.");
            this.logger.writeLog(this.admin.getUsername(), "Deleted car ID " + target.getId() + ".");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }


    /**
     * Displays the dealership's total revenue, then the number of cars sold and revenue earned
     * for a car ID or car type entered by the administrator. Returned purchases are not counted.
     */
    private void handleGetRevenue() {
        System.out.println("\n--- GET REVENUE REPORT ---\n");
        System.out.printf("Total revenue: $%,.2f%n%n", this.dealership.getRevenue());
        String query = ask("Enter Car ID (e.g., 1) or Car Type (e.g., Sedan, SUV), or press Enter to go back: ").trim();

        if (query.isEmpty()) {
            System.out.println("Search cancelled.");
            return;
        }

        try {
            String report;
            if (query.matches("\\d+")) {                         // only digits, so treat it as a car ID
                report = this.dealership.filterRevenue(Validator.validateWholeNumber(query, "Car ID"));
            } else {
                report = this.dealership.filterRevenue(Validator.validateType(query, CarFactory.CAR_TYPES, "car type"));
            }
            System.out.println(report);
            this.logger.writeLog(this.admin.getUsername(), "Generated revenue report for query: " + query);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + " Search cancelled.");
        }
    }
}
