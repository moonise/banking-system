package bank.exceptions;

/** Das Konto existiert bereits. */
public class AccountAlreadyExistsException extends Exception {
    /**
     * Erstellt die Exception mit einer Fehlerbeschreibung.
     * @param message die Fehlerbeschreibung
     */
    public AccountAlreadyExistsException(String message) {

        super(message);
    }
}
