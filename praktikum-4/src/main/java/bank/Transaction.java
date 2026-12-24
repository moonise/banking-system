package bank;

public abstract class Transaction implements CalculateBill {

    private String date;

    private double amount;

    private String description;

    public Transaction(String date, double amount, String description) {
        setDate(date);

        setDescription(description);
        setAmount(amount);
    }

    public Transaction(Transaction other) {
        this(other.date, other.amount, other.description);
    }

    @Override

    public String toString() {
        return "Date=" + date + ", Amount=" + calculate()
                + ", Description=" + description;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) return true;

        if (obj == null || getClass() != obj.getClass()) return false;
        Transaction other = (Transaction) obj;
        return Double.compare(amount, other.amount) == 0
                && (date == null ? other.date == null : date.equals(other.date))
                && (description == null ? other.description == null
                    : description.equals(other.description));
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
