package bank;

/** Eine ausgehende Überweisung für die Kontostandsberechnung durch Vererbung. */
public class OutgoingTransfer extends Transfer {
    /**
     * Initialisiert die Überweisung.
     * @param date das Datum
     * @param amount der positive Betrag
     * @param description die Beschreibung
     * @param sender der Absender
     * @param recipient der Empfänger
     * @throws bank.exceptions.TransactionAttributeException bei ungültigem Betrag
     */
    public OutgoingTransfer(String date, double amount, String description,
                            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    /**
     * Liefert den Betrag mit dem Vorzeichen aus Sicht des Kontos.
     * @return der negative Betrag
     */
    @Override
    public double calculate() {
        return -super.calculate();
    }
}
