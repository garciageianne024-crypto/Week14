package exception;

/**
 * Custom checked exception for one bad line in the data file.
 * The message always begins with the line number so the user can find the problem.
 */
public class MalformedRecordException extends Exception {

    private final int lineNumber;

    public MalformedRecordException(int lineNumber, String reason) {
        super("Line " + lineNumber + ": " + reason);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
