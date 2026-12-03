// ============================================
//          INPUT HELPER (SAFE INPUT)
// ============================================
import java.util.Scanner;

//Every method keeps asking until the input is valid.
public class InputHelper {

    // reads from the keyboard
    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    // ============================================
    //                  TEXT INPUT
    // ============================================
    // asks until the text is not blank
    public String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Error: input cannot be empty.");
        }
    }

    // text can be left blank
    public String readOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // waits for Enter before it is cleared.
    public void pause() {
        System.out.print("\nPress Enter to return to the menu...");
        scanner.nextLine();
    }

    // ============================================
    //                 NUMBER INPUT
    // ============================================
    // asks until a valid whole number
    public int readInt(String prompt, int min, int max) {
        while (true) {
            Integer value = parseInt(readNonEmpty(prompt));
            if (value != null && value >= min && value <= max) {
                return value;
            }
            System.out.println("Error: enter a whole number from " + min + " to " + max + ".");
        }
    }

    // asks until a valid price
    public double readDouble(String prompt, double min) {
        while (true) {
            Double value = parseDouble(readNonEmpty(prompt));
            if (value != null && value >= min) {
                return value;
            }
            System.out.println("Error: enter a number that is at least " + min + ".");
        }
    }

    // ============================================
    //        OPTIONAL INPUT (ENTER TO SKIP)
    // ============================================
    // whole number can be skipped
    public Integer readOptionalInt(String prompt, int min, int max) {
        while (true) {
            String line = readOptional(prompt);
            if (line.isEmpty()) {
                return null;
            }
            Integer value = parseInt(line);
            if (value != null && value >= min && value <= max) {
                return value;
            }
            System.out.println("Error: enter a whole number from " + min + " to " + max + ", or press Enter to skip.");
        }
    }

    // price can be skipped
    public Double readOptionalDouble(String prompt, double min) {
        while (true) {
            String line = readOptional(prompt);
            if (line.isEmpty()) {
                return null;
            }
            Double value = parseDouble(line);
            if (value != null && value >= min) {
                return value;
            }
            System.out.println("Error: enter a number that is at least " + min + ", or press Enter to skip.");
        }
    }

    // ============================================
    //                YES / NO INPUT
    // ============================================
    // asks a yes or no question
    public boolean readYesNo(String prompt) {
        while (true) {
            String line = readNonEmpty(prompt + " (Y/N): ");
            if (line.equalsIgnoreCase("Y")) {
                return true;
            }
            if (line.equalsIgnoreCase("N")) {
                return false;
            }
            System.out.println("Error: please type Y or N.");
        }
    }

    // converts text to a whole number
    private Integer parseInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // converts text to a decimal
    private Double parseDouble(String text) {
        try {
            double value = Double.parseDouble(text);
            return (Double.isNaN(value) || Double.isInfinite(value)) ? null : value;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}




