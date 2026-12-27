package org.example.chat;

/**
 * ANSI-коды для цветного вывода в консоль.
 * Клиент раскрашивает ими сообщения, чтобы чат выглядел нагляднее.
 */
public final class Ansi {

    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String GRAY = "\u001B[90m";

    private Ansi() {
    }

    /** Окрашивает текст в указанный цвет и сбрасывает цвет в конце. */
    public static String paint(String text, String color) {
        return color + text + RESET;
    }
}
