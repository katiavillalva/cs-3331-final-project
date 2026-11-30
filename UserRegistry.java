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
 * Represents a user registry to store users in the system. Allows for searching, adding, removing, and loading users from a CSV file.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.0
 * @since November 27, 2026
 */
public class UserRegistry {
    /** Sorted map storing all users in the dealership with the unique user IDs as the keys and the User objects as the values */
    private Map<Integer, User> users = new TreeMap<Integer, User>();

   /** Factory used to build User objects from CSV rows */
    private final UserFactory userFactory;


    /** Creates an empty user registry that uses the given factory to build users
     *
     * @param userFactoryIn the factory used to create users 
     */
    public UserRegistry(UserFactory userFactoryIn) {
        this.userFactory = userFactoryIn;
    }       

    /** Adds a user to the registry if the ID and username is unique
     * 
     * @param userIn the User object to add
     * @throws IllegalStateException if the ID of the user to add is not unique
     * @throws IllegalArgumentException if userIn is null
     * @return true if the user was added succesfully, false if the username is already in the system
     */
    public boolean add(User userIn) {
        if (userIn == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        String username = userIn.getUsername();
        for (User user : this.users.values()) {
            if (username.equals(user.getUsername())) {
                return false;
            }
        }
        if (this.users.putIfAbsent(userIn.getId(), userIn) != null) {
            throw new IllegalStateException("ID was not assigned correctly in the system. User not added to the system.");
        }
        return true;
    }   


    /**
     * Creates a new user from values entered in the program, assigns them the next user ID, and adds
     * them to the registry. The user factory validates every value.
     *
     * @param userType       the user type (admin or customer)
     * @param firstName      the user's first name
     * @param lastName       the user's last name
     * @param username       the user's username
     * @param password       the user's password
     * @param moneyAvailable the customer's starting funds (0 or more); ignored for admins
     * @param isMember       "true" if the customer is a member; ignored for admins
     * @return true if the user was added, false if the username is already taken
     * @throws IllegalArgumentException if any value other than membership is invalid
     */
    public boolean addNewUser(String userType, String firstName, String lastName, String username,
                              String password, String moneyAvailable, String isMember) {
        return add(this.userFactory.createUser(userType, firstName, lastName, username,
                password, moneyAvailable, isMember));
    }

    /**
     * Makes sure users created later get an ID higher than the given one, such as a customer ID that
     * is still on an invoice even though the user was deleted.
     *
     * @param idIn an ID that must never be given to a new user
     */
    public void reserveId(int idIn) {
        this.userFactory.reserveId(idIn);
    }

    /** Deletes a user from the system
     * 
     * @param userIn the User object to delete 
     * @throws IllegalArgumentException if userIn is null  
     * @return true if the user was removed succesfully, false if the user ID was not in the registry
     */
    public boolean delete(User userIn) {
        if (userIn == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        return this.users.remove(userIn.getId()) != null;
    }

    /** Returns a list of users that match the search query by ID, name, or username (case-insensitive)
     * 
     * @param queryIn the search query inputted by the user  
     * @return the list of users that match the query 
     */
    public List<User> search(String queryIn) {
        List<User> searchResult = new ArrayList<User>();
        for (User user : this.users.values()){
            if (user.matches(queryIn)){
                searchResult.add(user);
            }
        }
        return searchResult;
    }


    /** Gets a list of users that are members of the dealership
     * @return the list of members
     */
    public List<User> getMembers(){
        List<User> result = new ArrayList<User>();
        for (User user : this.users.values()){
            if (user instanceof Customer cust && cust.getIsMember()) {
                result.add(user);
            }
        }
        return result;
    }

    /** Finds a user by username, ignoring capitalization
     * @param usernameIn the username to look up
     * @return the user with that username, or null if there is none */
    public User findByUsername(String usernameIn) {
        if (usernameIn == null) {
            return null;
        }
        String target = usernameIn.trim();
        for (User user : this.users.values()) {
            if (user.getUsername().equalsIgnoreCase(target)) {
                return user;
            }
        }
        return null;
    }

    /** Gets all users in the registry
     * @return a list of all users, in ID order */
    public List<User> getAll() { return new ArrayList<>(this.users.values()); }

    /** Finds a user by ID
    * @param idIn the user ID to look up
    * @return the user with that ID, or null if there is none */
    public User getById(int idIn) { 
        return this.users.get(idIn);
    }

    /** Adds users to the registry from CSV data and prints errors during loading
     *
     * @param fileNameIn the name of the CSV file
     * @return true if at least one user was added, false otherwise
     */
    public boolean loadFromCSV(String fileNameIn) {
        int successes = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileNameIn))) {
            String header = br.readLine();
            if (header == null || header.isBlank()) {
                System.out.println("User file is empty, no users added.");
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
                    User user = userFactory.createUserFromRowData(attributes, values);   // build a user using the column order from the header
                    if (this.add(user)) {
                        successes++;
                    } else {
                        System.out.println("Line " + lineNumber + ": duplicate username, user skipped.");
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Line " + lineNumber + ": user skipped. " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading user file: " + e.getMessage()
                    + " (" + successes + " users loaded before the error)");
        }
        return (successes > 0);
    }


     /** Writes all user data to a CSV file 
      * @param fileNameIn the name of the file to save to 
      * @param dealershipName the name of the dealership
     * @return true if save was successful, false if an I/O error occurs
     */
    public boolean saveToCSV(String dealershipName, String fileNameIn) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileNameIn, false))) {
            // Write the header
            bw.write("ID,First Name,Last Name,Money Available,Cars Purchased,"+ dealershipName +" Membership,Username,Password,User Type\n");

            String line;
            for (User user : this.users.values()) {
                if (user instanceof Admin admin) {
                    line = String.format("%d,%s,%s,,,,%s,%s,Admin\n", 
                        admin.getId(), admin.getFirstName(), admin.getLastName(), 
                        admin.getUsername(), admin.getPassword());
                } else if (user instanceof Customer cust) {
                    line = String.format(Locale.US, "%d,%s,%s,%.2f,%d,%s,%s,%s,Customer\n", 
                        cust.getId(), cust.getFirstName(), cust.getLastName(), 
                        cust.getMoneyAvailable(), cust.getNumCarsPurchased(), 
                        (cust.getIsMember() ? "TRUE" : "FALSE"), 
                        cust.getUsername(), cust.getPassword());
                } else {
                    continue;
                }
                bw.write(line);
            }
            return true;
        } catch (IOException e) {
            System.out.println("Warning: Could not write users to data file: " + e.getMessage());
            return false;
        }
    }
    }