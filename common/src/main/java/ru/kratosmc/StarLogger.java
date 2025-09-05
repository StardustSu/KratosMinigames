package ru.kratosmc;

public class StarLogger {
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_BLACK = "\u001B[30m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_BLUE = "\u001B[34m";
    private static final String ANSI_PURPLE = "\u001B[35m";
    private static final String ANSI_CYAN = "\u001B[36m";
    private static final String ANSI_WHITE = "\u001B[37m";

    public static void log(String msg) {
        Kratos.getLogger().info(msg);
    }

    public static void info(String msg) {
        Kratos.getLogger().info(ANSI_CYAN + msg + ANSI_RESET);
    }

    public static void success(String msg) {
        Kratos.getLogger().info(ANSI_GREEN + msg + ANSI_RESET);
    }

    public static void warn(String msg) {
        Kratos.getLogger().warning(msg);
    }

    public static void error(String msg) {
        Kratos.getLogger().severe(msg);
    }

    public static void fatal(String msg) {
        Kratos.getLogger().severe(ANSI_RED + msg + ANSI_RESET);
    }

    public static void debug(String msg) {
        Kratos.getLogger().info(ANSI_PURPLE + msg + ANSI_RESET);
    }
}
