package bank;

/** Eine Überweisung von einem Sender an einen Empfänger. */
/** Attribut: date. amount etc */
public class Transfer {
    private String date;
    private double amount;
    private String description;
    private String sender;
    private String recipient;

    /** Erstellt eine Überweisung mit Datum, Betrag und Beschreibung. */
    public Transfer(String date, double amount, String description) {
setDate(date);
setAmount(amount);
        setDescription(description);
    }

    /** Erstellt eine Überweisung mit allen Attributen. */
    public Transfer(String date, double amount, String description,
                    String sender, String recipient) {
        this(date, amount, description);
        setRecipient(recipient);
        setSender(sender);
    }


    /** Liefert Date. */
    public String getDate() { return date; }
    /** Setzt Date. */ /** Erstellt eine Kopie einer bestehenden Überweisung. */
    public Transfer(Transfer other) {
        this(other.date, other.amount, other.description, other.sender, other.recipient);
    }

    public void setDate(String date) { this.date = date; }

    /** Liefert Amount. */
    public double getAmount() { return amount; }
    /** Der Betrag muss positiv sein. */
    public void setAmount(double amount) {
        if (Double.isFinite(amount) && amount > 0) {
            this.amount = amount;
        } else {
            System.out.println("Fehler: Der Transfer-Betrag muss positiv sein.");
        }
    }

    /** Liefert Description. */
    public String getDescription() { return description; }
    /** Setzt Description. */
    public void setDescription(String description) { this.description = description; }

    /** Liefert Sender. */
    public String getSender() { return sender; }
    /** Setzt Sender. */
    public void setSender(String sender) { this.sender = sender; }

    /** Liefert Recipient. */
    public String getRecipient() { return recipient; }
    /** Setzt Recipient. */
    public void setRecipient(String recipient) { this.recipient = recipient; }

    /** Gibt die Überweisung auf der Konsole aus. */
    public void printObject() {
        System.out.println("Transfer: date=" + date + ", amount=" + amount
                + ", description=" + description + ", sender=" + sender
                + ", recipient=" + recipient);
    }
}

