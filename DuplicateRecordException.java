package exception;

/**
 * Custom checked exception thrown when a record ID already exists.
 */
public class DuplicateRecordException extends Exception {

    public DuplicateRecordException(String message) {
        super(message);
    }
}
