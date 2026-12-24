package bank.exceptions;

/** Ein Transaktionsattribut besitzt einen ungültigen Wert. */
public class TransactionAttributeException extends RuntimeException {
    /**
     * Erstellt die Exception mit einer Fehlerbeschreibung.
     * @param message die Fehlerbeschreibung
     */
    public TransactionAttributeException(String message) {
        super(message);
    }
}
