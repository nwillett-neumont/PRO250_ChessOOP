package site.evilskeleton.chess;

public enum Mode {
    CLASSIC,
    CHESS_960;

    public static String toString(Mode mode) {
        switch(mode) {
            case Mode.CLASSIC:
                return "Classic";
            case Mode.CHESS_960:
                return "Chess 960";
            default:
                return "";
        }
    }

    // Defaults to classic
    public static Mode fromString(String mode) {
        switch(mode.trim().toLowerCase()) {
            case "classic":
                return Mode.CLASSIC;
            case "chess 960", "chess960":
                return Mode.CHESS_960;
            default:
                return Mode.CLASSIC;
        }
    }
}

