package bank;

/** Eine Ein- oder Auszahlung bei einer Bank. */
public class Payment {
    /** Attribut der Zahlung */
    private String date;
    private double amount;
    private String description;
    private double incomingInterest;
    private double outgoingInterest;

    /** Erstellt eine Zahlung mit Datum, Betrag und Beschreibung.
     this.date ist das Attribut des Objekts und date ist der Parameter */
    public Payment(String date, double amount, String description) {
        setDate(date);
        setAmount(amount); /** set methode setzt den wert eines attributs*/
         setDescription(description);
    }

    public Payment(String date, double amount, String description,
                   double incomingInterest, double outgoingInterest) {
        this(date, amount, description); /** rufen wir einen anderen Kontruktor derselben klasse auf*/
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    /** Erstellt eine Kopie einer bestehenden Zahlung. */
    public Payment(Payment other) {
        this(other.date,
                other.amount,
                other.description,
                other.incomingInterest,
                other.outgoingInterest);
    }

    /** Liefert Date. */
    public String getDate() { return date; }
    /** Setzt Date. */
    public void setDate(String date) { this.date = date; }
                                    /**yeni degeri nesnenin date özellgiine kaydeder*/
    /** Liefert Amount. */
    public double getAmount() { return amount; }
    /** Setzt Amount. */
    public void setAmount(double amount) { this.amount = amount; }

    /** Liefert Description. */
    public String getDescription() { return description; }
    /** Setzt Description. */
    public void setDescription(String description) { this.description = description; }
    /** Liefert IncomingInterest. */
    public double getIncomingInterest() { return incomingInterest; }


    /** „Der Setter überprüft, ob der Zinssatz zwischen 0 und 1 liegt.. */
    public void setIncomingInterest(double incomingInterest) {
        if (Double.isFinite(incomingInterest) && incomingInterest >= 0 && incomingInterest <= 1) { /** deger 0 dan kpcpk olamaz */
            this.incomingInterest = incomingInterest;
        } else {
            System.out.println("Fehler: incomingInterest muss zwischen 0 und 1 liegen.");
        }
    }

    /** Liefert OutgoingInterest. */
    public double getOutgoingInterest() { return outgoingInterest; }
    /** Nur Werte zwischen 0 und 1 sind erlaubt. */
    public void setOutgoingInterest(double outgoingInterest) {
        if (Double.isFinite(outgoingInterest) && outgoingInterest >= 0 && outgoingInterest <= 1) {
            this.outgoingInterest = outgoingInterest;
        } else {
            System.out.println("Fehler: outgoingInterest muss zwischen 0 und 1 liegen.");
        }
    }

    /** Die Methode printObject() gibt alle Attribute des Objekts auf der Konsole aus. */
    public void printObject() {
        System.out.println("Payment: date=" + date + ", amount=" + amount
                + ", description=" + description + ", incomingInterest=" + incomingInterest
                + ", outgoingInterest=" + outgoingInterest);
    }
}
