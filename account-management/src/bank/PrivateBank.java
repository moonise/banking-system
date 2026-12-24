package bank;

import bank.exceptions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Sie berechnet Kontostände und ermöglicht das Hinzufügen, Entfernen, Sortieren und Filtern von Transaktionen
 * implements ile interface methotlarini kullanmak zorunda
 * neden private attributelar: damit der Zugriff kontrolliert über Getter und Setter erfolgt.*/
//neden peki hem map hem hashmap var
// farki ne: Map ist das Interface, HashMap ist die konkrete Implementierung.
public class PrivateBank implements Bank {
    private String name;
    private double incomingInterest;
    private double outgoingInterest;
    /** anahtar kontoname ve wert transaktionsliste */
    private Map<String, List<Transaction>> accountsToTransactions = new HashMap<>();

    /** set cüknü überprüft ediyor 0-1 arasinda olup olmadigini */
    public PrivateBank(String name, double incomingInterest, double outgoingInterest) {
        setName(name);
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    /**
     * Kopiert wie gefordert nur Name und Gebührensätze, keine Konten.
     * @param other die zu kopierende Bank
     */
    public PrivateBank(PrivateBank other) {
        this(other.name, other.incomingInterest, other.outgoingInterest);
    }

    /** @return der Name der Bank */
    public String getName() {
        return name;
    }

    /** set yeni degeri kaydeder */
    public void setName(String name) {
        this.name = name;
    }

    /** @return der Gebührensatz für Einzahlungen */
    public double getIncomingInterest() {
        return incomingInterest;
    }

    /** Bei einem ungültigen Wert wird eine Exception geworfen.
     Andernfalls wird der Wert gespeichert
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

    public void setOutgoingInterest(double outgoingInterest) {
        if (!(outgoingInterest >= 0 && outgoingInterest <= 1)) {
            throw new TransactionAttributeException("outgoingInterest muss zwischen 0 und 1 liegen.");
        }
        this.outgoingInterest = outgoingInterest;
    }

    /** @return tostring die Textdarstellung aller Bankattribute */
    @Override
    public String toString() {
        return "PrivateBank[Name=" + name + ", IncomingInterest=" + incomingInterest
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
        if (this == obj) return true; //Beide Referenzen zeigen auf dasselbe Objekt
        if (obj == null || getClass() != obj.getClass()) return false;
        PrivateBank other = (PrivateBank) obj;
        return Objects.equals(name, other.name)
                && Double.compare(incomingInterest, other.incomingInterest) == 0
                && Double.compare(outgoingInterest, other.outgoingInterest) == 0
                && accountsToTransactions.equals(other.accountsToTransactions);
    }

    /** createAccount prüft, ob der Kontoname bereits vorhanden ist
     * containsKey: Bu hesap adı var mı?
     * put: Yoksa hesap adını ve boş işlem listesini Map’e ekle. */
    @Override
    public void createAccount(String account) throws AccountAlreadyExistsException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("Konto existiert bereits: " + account);
        }
        accountsToTransactions.put(account, new ArrayList<>());
    }

    /**
     * Diese Variante erstellt ein Konto mit Starttransaktionen
     * containsKey hesap var mi diye bakar
     * erst nach erfolgreicher Prüfung aller Transaktionen wird das konto gespeichert.
     */
    @Override
    public void createAccount(String account, List<Transaction> transactions)
            throws AccountAlreadyExistsException, TransactionAlreadyExistException,
                   TransactionAttributeException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("Konto existiert bereits: " + account);
        }
        List<Transaction> initialTransactions = new ArrayList<>(); //önce islemleri temporären Liste hinzufügen yap. hepsi dogruysa
        for (Transaction transaction : transactions) {
            addToList(initialTransactions, transaction);
        }
        accountsToTransactions.put(account, initialTransactions); //burda mapse ekle
    }

    /**addTransaction prüft die Kontenexistenz und
     * fügt die Transaktion mithilfe
     * von addToList zur zugehörigen Liste hinzu*/
    @Override
    public void addTransaction(String account, Transaction transaction)
            throws TransactionAlreadyExistException, AccountDoesNotExistException, //gibt eine mögliche exception weiter
                   TransactionAttributeException {
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Konto existiert nicht: " + account);
        }
        addToList(accountsToTransactions.get(account), transaction);
    }

    /**
     * addtolist Prüft Attribute, übernimmt Bankgebühren und verhindert doppelte Transaktionen.
     */
    private void addToList(List<Transaction> transactions, Transaction transaction)
            throws TransactionAlreadyExistException, TransactionAttributeException {
       //ungültig degerler nicht akzeptiert
        if (transaction == null) {
            throw new TransactionAttributeException("Die Transaktion darf nicht null sein.");
        }
        //instanceof: ob ein Objekt zum angegebenen Typ gehört.
        //ob das Objekt, auf das transaction zeigt, ein Payment ist.
        if (transaction instanceof Payment) {
            Payment payment = (Payment) transaction;
            if (!(payment.getIncomingInterest() >= 0 && payment.getIncomingInterest() <= 1)
                    || !(payment.getOutgoingInterest() >= 0 && payment.getOutgoingInterest() <= 1)) {
                throw new TransactionAttributeException("Ungültige Payment-Gebühren.");
            }
            payment.setIncomingInterest(incomingInterest);
            payment.setOutgoingInterest(outgoingInterest);
        }
        else if (transaction instanceof Transfer) {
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

    /** Die Methode entfernt eine Transaktion
     * ilk if ob das Konto existiert. Falls nicht, werfen wir eine Exception.
     * ikinci if versuchen, die Transaktion zu entfernen->
     Wird sie nicht gefunden, werfen wir eine Exception.*/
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

    /**  Die Methode prüft, ob das Konto existiert und
     die Transaktion darin enthalten ist.*/
    @Override
    public boolean containsTransaction(String account, Transaction transaction) {
        return accountsToTransactions.containsKey(account)
                && accountsToTransactions.get(account).contains(transaction);
    }
// Methode summiert die berechneten Transaktionsbeträge
// und gibt den aktuellen Kontostand zurück.
    /**durch Polymorphie wird die passend calculate methode aufgerufen*/
    @Override
    public double getAccountBalance(String account) {
        double balance = 0;
        for (Transaction transaction : getTransactions(account)) { //durchlaufen wir alle Transaktionen des Kontos
            balance += transaction.calculate(); //und addieren ihre calcuate ergebnisse
        }
        return balance;
    }

    /** Liefert eine Kopie der Liste, bei unbekanntem Konto eine leere Liste.
     */
    @Override
    public List<Transaction> getTransactions(String account) {
        if (!accountsToTransactions.containsKey(account)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(accountsToTransactions.get(account));
    }

    /** sort-Methode aus der Java-Standardbibliothek
        Der Comparator vergleicht die calculate-Ergebnisse
        Zuerst wird aufsteigend sortiert
        Wenn asc false ist, kehre ich die Liste mit Collections.reverse um.*/
    @Override
    public List<Transaction> getTransactionsSorted(String account, boolean asc) {
        List<Transaction> sorted = getTransactions(account); //get the copy
        sorted.sort(Comparator.comparingDouble(Transaction::calculate)); //sort the copy
        if (!asc) {
            Collections.reverse(sorted);
        }
        return sorted; // return the sorted list
    }

    /** {@inheritDoc} */
    @Override
    public List<Transaction> getTransactionsByType(String account, boolean positive) {
        List<Transaction> result = new ArrayList<>(); //erstellen eine leere liste für die ausgewählten Transaktionen.
        for (Transaction transaction : getTransactions(account)) {
            double amount = transaction.calculate(); //Wir speichern den berechneten Betrag in einer lokalen Variablen.
            if ((positive && amount > 0) || (!positive && amount < 0)) {
                result.add(transaction); //Die passenden Transaktionen werden in einer neuen Liste zurückgegeben.
            }
        }
        return result;
    }
}
