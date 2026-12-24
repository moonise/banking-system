package bank.exceptions;

/** Die Transaktion ist bereits vorhanden. */
public class TransactionAlreadyExistException extends Exception {
    /**
     * Erstellt die Exception mit einer Fehlerbeschreibung.
     * @param message die Fehlerbeschreibung
     */
    public TransactionAlreadyExistException(String message) {
        super(message);
    }
}
