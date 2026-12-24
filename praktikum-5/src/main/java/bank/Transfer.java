package bank;

import bank.exceptions.TransactionAttributeException;

public class Transfer extends Transaction {

    private String sender;

    private String recipient;

    public Transfer(String date, double amount, String description) {
        super(date, amount, description);
    }

    public Transfer(String date, double amount, String description,
                    String sender, String recipient) {
        this(date, amount, description);
        setSender(sender);
        setRecipient(recipient);
    }

    public Transfer(Transfer other) {
        super(other);
        sender = other.sender;
        recipient = other.recipient;
    }

    @Override
    public void setAmount(double amount) {
        if (Double.isFinite(amount) && amount > 0) {
            super.setAmount(amount);
        } else {
            throw new TransactionAttributeException("Der Transfer-Betrag muss positiv und endlich sein.");
        }
    }

    @Override
    public double calculate() {
        return getAmount();
    }

    @Override
    public String toString() {
        return "Transfer[" + super.toString()
                + ", Sender=" + sender + ", Recipient=" + recipient + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        Transfer other = (Transfer) obj;
        return (sender == null ? other.sender == null : sender.equals(other.sender))
                && (recipient == null ? other.recipient == null
                    : recipient.equals(other.recipient));
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

}
