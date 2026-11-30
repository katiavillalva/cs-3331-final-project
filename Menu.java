import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Represents an interactive console menu containing a list of selectable options.
 *
 * @author Jean Jose Rendon Sifontes, Katia Villalva
 * @version 2.6
 * @since November 25, 2026
 */
public class Menu {
    /** The String options to choose from in the console */
    private List<String> options;

    /** The name of the menu to put in the header */
    private String name;

    /** The word the user types at a prompt to cancel the current operation */
    public static final String CANCEL_WORD = "cancel";

    /** The character width of the menu in the console */
    public static final int WIDTH = 40;

    /**
     * Constructs a Menu with a given list of options and menu title.
     *
     * @param optionsIn list of string descriptions for menu choices
     * @param nameIn the title of the menu
     */
    public Menu(List<String> optionsIn, String nameIn) {
        this.options = optionsIn;
        this.name = nameIn;
    }

    /** @param optionsIn the new list of menu choices */
    public void setOptions(List<String> optionsIn) { this.options = optionsIn; }

    /** @param nameIn the new menu title */
    public void setName(String nameIn) { this.name = nameIn; }

    /** @return the list of menu choices */
    public List<String> getOptions() { return this.options; }

    /** @return the menu title */
    public String getName() { return this.name; }

    /** @return the number of menu choices */
    public int getNumOptions() { return this.options.size(); }

    /** Prints the menu options formatted in the console. */
    public void displayOptions() {
        String divider = "=".repeat(WIDTH);
        String header = " ".repeat(Math.max(0, (WIDTH - this.name.length()) / 2)) + this.name;
        System.out.println(divider);
        System.out.println(header);
        System.out.println(divider);
        for (int i = 0; i < this.getNumOptions(); i++) {
            System.out.println((i + 1) + ". " + this.options.get(i));
        }
        System.out.println(divider);
        System.out.print("Please select an option (1-" + this.getNumOptions() + "): ");
    }

    /**
     * Displays the options and returns the user's choice if it is valid.
     *
     * @param scanner active console scanner
     * @return the chosen option number (1 to the number of options), or -1 if the input was invalid
     */
    public int getChoice(Scanner scanner) {
        displayOptions();
        String input = scanner.nextLine().trim();
        try {
            int choice = Integer.parseInt(input);
            if (choice > 0 && choice <= this.getNumOptions()) {
                return choice;
            }
        } catch (NumberFormatException e) {
            // not a number, so fall through and return -1
        }
        return -1;
    }


    /**
     * Asks a question until the answer passes the given check. If the check fails, its error message
     * is shown and the same question is asked again, so earlier answers are not lost. Typing
     * {@value #CANCEL_WORD} (any capitalization) stops the whole operation.
     *
     * @param scanner active console scanner
     * @param prompt  the question to ask
     * @param check   the check to run on the answer, which returns the valid value or throws
     *                IllegalArgumentException with a message explaining what is wrong
     * @param <T>     the type of the valid value (worked out by Java from the check)
     * @return the valid value
     * @throws IllegalArgumentException with the message "Cancelled." if the user types "cancel"
     */
    public static <T> T askUntilValid(Scanner scanner, String prompt, Function<String, T> check) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (input.trim().equalsIgnoreCase(CANCEL_WORD)) {
                throw new IllegalArgumentException("Cancelled.");
            }
            try {
                return check.apply(input);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Please try again, or type '" + CANCEL_WORD + "' to stop.");
            }
        }
    }
}
