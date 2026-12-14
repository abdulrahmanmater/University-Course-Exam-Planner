package eg.edu.benha.ele331.data;

public class JsonError extends Exception {

    private final String file;
    private final int line;
    private final int column;

    public JsonError(
            String message,
            String file,
            int line,
            int column
    ) {
        super(buildMessage(message, file, line, column));

        this.file = file;
        this.line = line;
        this.column = column;
    }

    private static String buildMessage(
            String message,
            String file,
            int line,
            int column
    ) {
        String result = message;

        if (file != null && !file.isEmpty()) {
            result += " (" + file;

            if (line > 0 && column > 0) {
                result += ":" + line + ":" + column;
            }

            result += ")";
        }

        return result;
    }

    public String file() {
        return file;
    }

    public int line() {
        return line;
    }

    public int column() {
        return column;
    }
}