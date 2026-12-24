package bank;

import bank.exceptions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Verwaltet Konten; unterscheidet Überweisungen anhand des Absenders durch instanceof und Cast. */
public class PrivateBankAlt implements Bank {
    /** Name der Bank. */
    private String name;
    private double incomingInterest;
    private double outgoingInterest;
    /** Ordnet jedem Konto seine Transaktionen zu. */
    private Map<String, List<Transaction>> accountsToTransactions = new HashMap<>();

    /**
     * Erstellt eine Bank ohne Konten.
     * @param name der Name
     * @param incomingInterest der Gebührensatz für Einzahlungen
     * @param outgoingInterest der Gebührensatz für Auszahlungen
     * @throws TransactionAttributeException bei ungültigen Gebührensätzen
     */
    public PrivateBankAlt(String name, double incomingInterest, double outgoingInterest) {
        setName(name);
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    /**
     * Kopiert wie gefordert nur Name und Gebührensätze, keine Konten.
     * @param other die zu kopierende Bank
     */
    public PrivateBankAlt(PrivateBankAlt other) {
        this(other.name, other.incomingInterest, other.outgoingInterest);
    }

    /** @return der Name der Bank */
    public String getName() {
        return name;
    }

    /** @param name der neue Name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return der Gebührensatz für Einzahlungen */
    public double getIncomingInterest() {
        return incomingInterest;
    }

    /**
     * Setzt den Gebührensatz für Einzahlungen.
     * @param incomingInterest der neue Satz zwischen 0 und 1
     * @throws TransactionAttributeException bei ungültigem Satz
     */
    public void setIncomingInterest(double incomingInterest) {
        if (!(incomingInterest >= 0 && incomingInterest <= 1)) {
            throw new TransactionAttributeException("incomingInterest muss zwischen 0 und 1 liegen.");
        }
        this.incomingInterest = incomingInterest;
    }

    /** @return der Gebührensatz für Auszahlungen */
    public double getOutgoingInterest() {
        return outgoingInterest;
    }

    /**
     * Setzt den Gebührensatz für Auszahlungen.
     * @param outgoingInterest der neue Satz zwischen 0 und 1
     * @throws TransactionAttributeException bei ungültigem Satz
     */
    public void setOutgoingInterest(double outgoingInterest) {
        if (!(outgoingInterest >= 0 && outgoingInterest <= 1)) {
            throw new TransactionAttributeException("outgoingInterest muss zwischen 0 und 1 liegen.");
        }
        this.outgoingInterest = outgoingInterest;
    }

    /** @return die Textdarstellung aller Bankattribute */
    @Override
    public String toString() {
        return "PrivateBankAlt[Name=" + name + ", IncomingInterest=" + incomingInterest
                + ", OutgoingInterest=" + outgoingInterest
                + ", Accounts=" + accountsToTransactions + "]";
    }

    /**
     * Vergleicht alle vier Attribute einschließlich der Konten und Transaktionen.
     * @param obj das Vergleichsobjekt
     * @return true bei gleicher Klasse und gleichen Attributen
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PrivateBankAlt other = (PrivateBankAlt) obj;
        return Objects.equals(name, other.name)
                && Double.compare(incomingInterest, other.incomingInterest) == 0
                && Double.compare(outgoingInterest, other.outgoingInterest) == 0
                && accountsToTransactions.equals(other.accountsToTransactions);
    }

    /** {@inheritDoc} */
    @Override
    public void createAccount(String account) throws AccountAlreadyExistsException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("Konto existiert bereits: " + account);
        }
        accountsToTransactions.put(account, new ArrayList<>());
    }

    /**
     * {@inheritDoc}
     * Das Konto wird erst nach erfolgreicher Prüfung aller Transaktionen gespeichert.
     */
    @Override
    public void createAccount(String account, List<Transaction> transactions)
            throws AccountAlreadyExistsException, TransactionAlreadyExistException,
                   TransactionAttributeException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("Konto existiert bereits: " + account);
        }
        List<Transaction> initialTransactions = new ArrayList<>();
        for (Transaction transaction : transactions) {
            addToList(initialTransactions, transaction);
        }
        accountsToTransactions.put(account, initialTransactions);
    }

    /** {@inheritDoc} */
    @Override
    public void addTransaction(String account, Transaction transaction)
            throws TransactionAlreadyExistException, AccountDoesNotExistException,
                   TransactionAttributeException {
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Konto existiert nicht: " + account);
        }
        addToList(accountsToTransactions.get(account), transaction);
    }

    /**
     * Prüft Attribute, übernimmt Bankgebühren und verhindert doppelte Transaktionen.
     * Wird von beiden Methoden zum Hinzufügen verwendet.
     * @param transactions die Zielliste
     * @param transaction die neue Transaktion
     * @throws TransactionAttributeException bei ungültigen Attributen
     * @throws TransactionAlreadyExistException bei einer gleichen Transaktion
     */
    private void addToList(List<Transaction> transactions, Transaction transaction)
            throws TransactionAlreadyExistException, TransactionAttributeException {
        if (transaction == null) {
            throw new TransactionAttributeException("Die Transaktion darf nicht null sein.");
        }
        if (transaction instanceof Payment) {
            Payment payment = (Payment) transaction;
            if (!(payment.getIncomingInterest() >= 0 && payment.getIncomingInterest() <= 1)
                    || !(payment.getOutgoingInterest() >= 0 && payment.getOutgoingInterest() <= 1)) {
                throw new TransactionAttributeException("Ungültige Payment-Gebühren.");
            }
            payment.setIncomingInterest(incomingInterest);
            payment.setOutgoingInterest(outgoingInterest);
        } else if (transaction instanceof Transfer) {
            if (!Double.isFinite(transaction.getAmount()) || transaction.getAmount() <= 0) {
                throw new TransactionAttributeException("Der Transfer-Betrag muss positiv und endlich sein.");
            }
        }
        // Erst nach dem Setzen der Bankgebühren auf inhaltliche Gleichheit prüfen.
        if (transactions.contains(transaction)) {
            throw new TransactionAlreadyExistException("Transaktion existiert bereits.");
        }
        transactions.add(transaction);
    }

    /** {@inheritDoc} */
    @Override
    public void removeTransaction(String account, Transaction transaction)
            throws AccountDoesNotExistException, TransactionDoesNotExistException {
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Konto existiert nicht: " + account);
        }
        if (!accountsToTransactions.get(account).remove(transaction)) {
            throw new TransactionDoesNotExistException("Transaktion existiert nicht.");
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean containsTransaction(String account, Transaction transaction) {
        return accountsToTransactions.containsKey(account)
                && accountsToTransactions.get(account).contains(transaction);
    }

    /**
     * {@inheritDoc}
     * Transfer-Beträge werden anhand des Kontonamens als Sendung oder Empfang gewertet.
     * Für ein unbekanntes Konto wird 0 zurückgegeben.
     */
    @Override
    public double getAccountBalance(String account) {
        double balance = 0;
        for (Transaction transaction : getTransactions(account)) {
            if (transaction instanceof Transfer) { // prüft mit instanceof, ob die Transaktion ein Transfer ist.
                Transfer transfer = (Transfer) transaction;
                if (Objects.equals(transfer.getSender(), account)) {
                    balance -= transfer.getAmount();
                } else {
                    balance += transfer.getAmount();
                }
            } else {
                balance += transaction.calculate();
            }
        }
        return balance;
    }

    /**
     * {@inheritDoc}
     * Liefert eine Kopie der Liste, bei unbekanntem Konto eine leere Liste.
     */
    @Override
    public List<Transaction> getTransactions(String account) {
        if (!accountsToTransactions.containsKey(account)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(accountsToTransactions.get(account));
    }

    /** {@inheritDoc} */
    @Override
    public List<Transaction> getTransactionsSorted(String account, boolean asc) {
        List<Transaction> sorted = getTransactions(account);
        sorted.sort(Comparator.comparingDouble(Transaction::calculate));
        if (!asc) {
            Collections.reverse(sorted);
        }
        return sorted;
    }

    /** {@inheritDoc} */
    @Override
    public List<Transaction> getTransactionsByType(String account, boolean positive) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction transaction : getTransactions(account)) {
            double amount = transaction.calculate();
            if ((positive && amount > 0) || (!positive && amount < 0)) {
                result.add(transaction);
            }
        }
        return result;
    }
}
