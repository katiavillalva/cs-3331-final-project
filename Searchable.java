/**
 * Interface defining search capabilities for objects in the system.
 * 
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.5
 * @since November 25, 2026
 */
public interface Searchable {

    /**
     * Determines whether the entity matches a text or numeric search query.
     * @param query search string entered by the user 
     * @return true if entity matches the query criteria exactly by ID or partially by another field, false otherwise
     */
    boolean matches(String query);
}