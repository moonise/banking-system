package bank.exceptions;

/** Das angegebene Konto existiert nicht. */
public class AccountDoesNotExistException extends Exception {
    /**
     * Erstellt die Exception mit einer Fehlerbeschreibung.
     * @param message die Fehlerbeschreibung
     */
    public AccountDoesNotExistException(String message) {
        super(message);
    }
}
