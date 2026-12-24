package bank;

import bank.exceptions.TransactionAttributeException;

public class Payment extends Transaction {

    private double incomingInterest;

    private double outgoingInterest;

    public Payment(String date, double amount, String description) {
        super(date, amount, description);
    }

    public Payment(String date, double amount, String description,
                   double incomingInterest, double outgoingInterest) {
        this(date, amount, description);
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    public Payment(Payment other) {

        super(other);
        incomingInterest = other.incomingInterest;
        outgoingInterest = other.outgoingInterest;
    }

    @Override

    public double calculate() {
        if (getAmount() > 0) {
            return getAmount() * (1 - incomingInterest);
        }
        return getAmount() * (1 + outgoingInterest);
    }

    @Override
    public String toString() {
        return "Payment[" + super.toString()
                + ", IncomingInterest=" + incomingInterest
                + ", OutgoingInterest=" + outgoingInterest + "]";
    }

    @Override
    public boolean equals(Object obj) {

        if (!super.equals(obj)) return false;
        Payment other = (Payment) obj;
        return Double.compare(incomingInterest, other.incomingInterest) == 0
                && Double.compare(outgoingInterest, other.outgoingInterest) == 0;
    }

    public double getIncomingInterest() {
        return incomingInterest;
    }

    public void setIncomingInterest(double incomingInterest) {
        if (incomingInterest >= 0 && incomingInterest <= 1) {
            this.incomingInterest = incomingInterest;
        } else {
            throw new TransactionAttributeException("incomingInterest muss zwischen 0 und 1 liegen.");
        }
    }

    public double getOutgoingInterest() {
        return outgoingInterest;
    }

    public void setOutgoingInterest(double outgoingInterest) {
        if (outgoingInterest >= 0 && outgoingInterest <= 1) {
            this.outgoingInterest = outgoingInterest;
        } else {
            throw new TransactionAttributeException("outgoingInterest muss zwischen 0 und 1 liegen.");
        }
    }
}
