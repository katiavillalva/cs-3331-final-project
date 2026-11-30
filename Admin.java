/**
 * Represents an Administrator in the system who can manage users, cars, and view financial revenue.
 * Extends the abstract class {@link User}.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 1.0
 * @since November 10, 2026
 */
public class Admin extends User {

    /**
     * Constructs a new Admin with the specified personal and login details.
     * Automatically sets the user type to "admin".
     * 
     * @param firstNameIn the admin's first name
     * @param lastNameIn  the admin's last name
     * @param userIdIn    the admin's unique ID
     * @param usernameIn  the admin's unique username
     * @param passwordIn  the admin's password
     */
    public Admin(String firstNameIn, String lastNameIn, int userIdIn, String usernameIn, String passwordIn) {
        super(firstNameIn, lastNameIn, userIdIn, "admin", usernameIn, passwordIn);
    }

    /**
     * Returns this admin's data as one row of the users CSV file. The money, cars purchased,
     * and membership columns are left blank because admins do not have them.
     *
     * @return the comma-separated row
     */
    @Override
    public String toCsvRow() {
        return String.format("%d,%s,%s,,,,%s,%s,Admin",
                this.id, this.firstName, this.lastName, this.username, this.password);
    }
}
