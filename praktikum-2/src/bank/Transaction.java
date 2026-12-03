package bank;

/**
 eine abstrakt klasse ist eine klasse, die keinen direkten objekten erzeugt werden können.
 */
public abstract class Transaction implements CalculateBill {
    private String date;
    private double amount;
    private String description;

    /**
     * Initialisiert die gemeinsamen Attribute.
     * @param date das Datum als Text
     * @param amount der gespeicherte Betrag
     * @param description die Beschreibung
     */
    public Transaction(String date, double amount, String description) {
        setDate(date);
        // Die Unterklassen validieren besondere Betragsregeln selbst.
        this.amount = amount;
        setDescription(description);
    }

    /**
     * Kopiert die gemeinsamen Attribute einer Transaktion.
     * @param other die zu kopierende Transaktion, darf nicht null sein
     */
    //mit this methode rufe ich die andere konstruktor derselben klasse auf
    public Transaction(Transaction other) {
        this(other.date, other.amount, other.description);
    }

    /**
     * Liefert die gemeinsamen Daten einschließlich des berechneten Betrags.
     * @return die Textdarstellung der gemeinsamen Attribute
     */
    @Override
    //tostring methode gibt eine lesbare string darstellung eines objekt zurück.
    public String toString() {
        return "Date=" + date + ", Amount=" + calculate()
                + ", Description=" + description;
    }

    /**
     * Vergleicht die konkrete Klasse und alle gemeinsamen Attribute.
     * Der gespeicherte Betrag wird verglichen, nicht der berechnete Betrag.
     * @param obj das Vergleichsobjekt, darf null sein
     * @return true bei gleicher Klasse und gleichen gemeinsamen Attributen
     */
    @Override
    public boolean equals(Object obj) {
        //wenn beide Referenzen auf dasselbe Objekt zeigen.
        if (this == obj) return true;
        //getClass() != obj.getClass() Hier wird geprüft, ob beide Objekte zur gleichen Klasse gehören.
        if (obj == null || getClass() != obj.getClass()) return false;
        Transaction other = (Transaction) obj;
        return Double.compare(amount, other.amount) == 0
                && (date == null ? other.date == null : date.equals(other.date))
                && (description == null ? other.description == null
                    : description.equals(other.description));
    }



    /**
     * Liefert das Datum als Text.
     * @return der gespeicherte Wert von date
     */
    public String getDate() {
        return date;
    }

    /**
     * Setzt das Datum als Text ohne weitere Prüfung.
     * @param date der neue Wert
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * Liefert den gespeicherten Betrag.
     * @return der gespeicherte Wert von amount
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Setzt den gespeicherten Betrag ohne weitere Prüfung.
     * @param amount der neue Wert
     */
    public void setAmount(double amount) {
        this.amount = amount;
    }

    /**
     * Liefert die Beschreibung.
     * @return der gespeicherte Wert von description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Setzt die Beschreibung ohne weitere Prüfung.
     * @param description der neue Wert
     */
    public void setDescription(String description) {
        this.description = description;
    }
}
