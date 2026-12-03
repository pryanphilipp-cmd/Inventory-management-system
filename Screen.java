// ============================================
//                  SCREEN
// ============================================
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Screen {

    // size of the screen box
    public static final int WIDTH = 98;
    public static final int INNER = WIDTH - 2;
    // store name shown in headers
    public static final String STORE_NAME = "Sierra\u00F1a Pantiequella Boutique";

    // border characters
    public static final String VERTICAL = "\u2551";   // ║
    private static final String HORIZONTAL = "\u2550"; // ═
    private static final String TOP_LEFT = "\u2554";   // ╔
    private static final String TOP_RIGHT = "\u2557";  // ╗
    private static final String BOTTOM_LEFT = "\u255A";  // ╚
    private static final String BOTTOM_RIGHT = "\u255D"; // ╝
    private static final String MID_LEFT = "\u2560";   // ╠
    private static final String MID_RIGHT = "\u2563";  // ╣
    public static final String JOIN_DOWN = "\u2566";   // ╦  
    public static final String JOIN_UP = "\u2569";     // ╩ 
    public static final String JOIN_CROSS = "\u256C";  // ╬ 

    private Screen() {
    }

    // ============================================
    //                 BOX LINES
    // ============================================
    // top line of the box
    public static String top() {
        return TOP_LEFT + HORIZONTAL.repeat(INNER) + TOP_RIGHT;
    }

    // bottom line of the box
    public static String bottom() {
        return BOTTOM_LEFT + HORIZONTAL.repeat(INNER) + BOTTOM_RIGHT;
    }

    // line in the middle of the box
    public static String divider() {
        return MID_LEFT + HORIZONTAL.repeat(INNER) + MID_RIGHT;
    }

    // divider with columns
    public static String columns(String joint, int... widths) {
        StringBuilder sb = new StringBuilder(MID_LEFT);
        for (int i = 0; i < widths.length; i++) {
            sb.append(HORIZONTAL.repeat(widths[i]));
            if (i < widths.length - 1) {
                sb.append(joint);
            }
        }
        return sb.append(MID_RIGHT).toString();
    }

    // ============================================
    //                 BOX ROWS
    // ============================================
    // one line of text in the box
    public static String row(String text) {
        String fitted = text.length() > INNER ? text.substring(0, INNER) : text;
        return VERTICAL + fitted + " ".repeat(INNER - fitted.length()) + VERTICAL;
    }

    // one centered line
    public static String centerRow(String text) {
        return row(center(text));
    }

    // title section of a screen
    public static String header(String subtitle) {
        return top() + "\n" + centerRow(STORE_NAME) + "\n" + centerRow(subtitle);
    }

    // title section that closes the box
    public static String closedHeader(String subtitle) {
        return header(subtitle) + "\n" + bottom();
    }

    // ============================================
    //                TEXT HELPERS
    // ============================================
    // centers the text
    public static String center(String text) {
        int padding = Math.max(0, (INNER - text.length()) / 2);
        return " ".repeat(padding) + text;
    }

    // cuts long text
    public static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    // makes a number label
    public static String numberLabel(int n) {
        if (n < 100) {
            return n + ".";
        }
        return n < 1000 ? String.valueOf(n) : "1k+";
    }

    // gives the date and time now
    public static String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // clears the screen
    public static void clear() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.print("\n".repeat(40)); // fallback if clearing is not possible
        }
    }
}





