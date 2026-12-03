package bank.exceptions;

/** Die gesuchte Transaktion existiert nicht. */
public class TransactionDoesNotExistException extends Exception {
    /**
     * Erstellt die Exception mit einer Fehlerbeschreibung.
     * @param message die Fehlerbeschreibung
     */
    public TransactionDoesNotExistException(String message) {
        super(message);
    }
}
