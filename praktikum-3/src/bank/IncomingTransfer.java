package bank;

/** Eine eingehende Überweisung für die Kontostandsberechnung durch Vererbung. */
public class IncomingTransfer extends Transfer {
    /**
     * Initialisiert die Überweisung.
     * @param date das Datum
     * @param amount der positive Betrag
     * @param description die Beschreibung
     * @param sender der Absender
     * @param recipient der Empfänger
     * @throws bank.exceptions.TransactionAttributeException bei ungültigem Betrag
     */
    public IncomingTransfer(String date, double amount, String description,
                            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }
}
