/**
 * Represents a general registered user in the system. 
 * Extends Person and serves as the superclass for Customer and Admin.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.0
 * @since November 17, 2026
 */
public abstract class User extends Person implements Searchable {
    /** The user's unique ID */
    protected final int id;

    /** The user type (e.g. Admin or Customer) */
    protected final String userType;

    /** The user's unique username */
    protected String username;

    /** The user's password for logging in */
    protected String password;

    /** Header for printing details in the console */
    public static final String HEADER = buildHeader();

    /**
     * Constructs a new User with the specified details.
     * 
     * @param firstNameIn the user's first name
     * @param lastNameIn  the user's last name
     * @param idIn the user's unique ID
     * @param userTypeIn  the type of user (e.g., "Customer" or "Admin")
     * @param usernameIn  the user's unique username
     * @param passwordIn  the user's password
     */
    protected User(String firstNameIn, String lastNameIn, int idIn, String userTypeIn, String usernameIn, String passwordIn) {
        super(firstNameIn, lastNameIn);
        this.id = idIn;
        this.userType = userTypeIn;
        this.username = usernameIn;
        this.password = passwordIn;
    }

    /** Sets the username to the inputted username 
     * @param usernameIn the incoming username
    */
    public void setUsername(String usernameIn) {                   
        this.username = usernameIn;
    }

    /** Sets the password to the inputted password 
     * @param passwordIn the incoming password 
    */
    public void setPassword(String passwordIn) {                   
        this.password = passwordIn;
    }

    /** Gets the user ID
     *  @return the user's unique ID */
    public int getId() { return this.id; }

    /** Gets the user type 
    * @return the user's role in the system */
    public String getUserType() { return this.userType; }

    /** Get the user's username
     * @return the user's unique username */
    public String getUsername() { return this.username; }

    /** Gets the user's password
     * @return the user's password for logging in */
    public String getPassword() { return this.password; }


    /**
     * Builds the column labels for the user table, lined up with toString().
     * @return the labels followed by a divider line
     */
    private static String buildHeader() {
        String labels = String.format("%-5s %-15s %-15s %-15s %-13s %-8s %-8s",
        "ID", "First Name", "Last Name", "Username", "Balance", "Member?", "Type");
        return labels + "\n" + "-".repeat(labels.length());
    }

    /** Checks whether the given password matches this user's password
    * @param passwordIn the password entered at login
    * @return true if it matches exactly, false otherwise */
    public boolean checkPassword(String passwordIn) {
        return passwordIn != null && this.password.equals(passwordIn.trim());
    }

    /**
     * Checks if this user matches a search query by User ID, username, or full name.
     * 
     * @param query search query inputted by the user 
     * @return true if the ID matches exactly, or the username or full name match partially 
     */
    @Override
    public boolean matches(String query) {
        if (query == null || query.trim().isEmpty()){
            return false;
        }
        String q = query.trim().toLowerCase();

        // Try to match by ID 
        boolean matchesId = false; 
        try {
            matchesId = (this.id == Integer.parseInt(q));
        } catch (NumberFormatException e) { }

        // Check username and full name
        boolean matchesUsername = (this.username != null && this.username.toLowerCase().contains(q));
        boolean matchesFirstName = (this.firstName != null && this.firstName.toLowerCase().contains(q));
        boolean matchesLastName = (this.lastName != null && this.lastName.toLowerCase().contains(q));

        return matchesId || matchesUsername || matchesFirstName || matchesLastName;
    }

    /**
     * Returns this user's data as one row of the users CSV file, without a line break, with columns in this order:
     * ID, First Name, Last Name, Money Available, Cars Purchased, Membership, Username, Password, User Type
     *
     * @return the comma-separated row
     */
    public abstract String toCsvRow();


     /** Overridden toString method 
     * @return String containing all user information 
     */
    @Override
    public String toString() {
        return "----------- User Profile: -----------\n"
            + "Name: " + this.getFirstName() + " " + this.getLastName() + "\n"
            + "User Type: " + this.userType + "\n"
            + "User ID: " + this.id + "\n"
            + "Username: " + this.getUsername() + "\n"
            + "-------------------------------------";
    }
}
