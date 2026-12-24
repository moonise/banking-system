package bank;

import bank.exceptions.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PrivateBank implements Bank {
    private String name;
    private double incomingInterest;
    private double outgoingInterest;
    private Map<String, List<Transaction>> accountsToTransactions = new HashMap<>();

    private String directoryName;

    public PrivateBank(String name, double incomingInterest, double outgoingInterest,
                       String directoryName) throws IOException {
        setName(name);
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);

        this.directoryName = directoryName;
        readAccounts();
    }

    public PrivateBank(PrivateBank other) throws IOException {
        this(other.name, other.incomingInterest, other.outgoingInterest, other.directoryName);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getIncomingInterest() {
        return incomingInterest;
    }

    public void setIncomingInterest(double incomingInterest) {
        if (!(incomingInterest >= 0 && incomingInterest <= 1)) {
            throw new TransactionAttributeException("incomingInterest muss zwischen 0 und 1 liegen.");
        }
        this.incomingInterest = incomingInterest;
    }

    public double getOutgoingInterest() {
        return outgoingInterest;
    }

    public void setOutgoingInterest(double outgoingInterest) {
        if (!(outgoingInterest >= 0 && outgoingInterest <= 1)) {
            throw new TransactionAttributeException("outgoingInterest muss zwischen 0 und 1 liegen.");
        }
        this.outgoingInterest = outgoingInterest;
    }

    @Override
    public String toString() {
        return "PrivateBank[Name=" + name + ", IncomingInterest=" + incomingInterest
                + ", OutgoingInterest=" + outgoingInterest
                + ", Directory=" + directoryName
                + ", Accounts=" + accountsToTransactions + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PrivateBank other = (PrivateBank) obj;
        return Objects.equals(name, other.name)
                && Double.compare(incomingInterest, other.incomingInterest) == 0
                && Double.compare(outgoingInterest, other.outgoingInterest) == 0
                && Objects.equals(directoryName, other.directoryName)
                && accountsToTransactions.equals(other.accountsToTransactions);
    }

    @Override
    public void createAccount(String account) throws AccountAlreadyExistsException, IOException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("Konto existiert bereits: " + account);
        }
        accountsToTransactions.put(account, new ArrayList<>());
        try {
            writeAccount(account);
        } catch (IOException e) {
            accountsToTransactions.remove(account);
            throw e;
        }
    }

    @Override
    public void createAccount(String account, List<Transaction> transactions)
            throws AccountAlreadyExistsException, TransactionAlreadyExistException,
                   TransactionAttributeException, IOException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("Konto existiert bereits: " + account);
        }
        List<Transaction> initialTransactions = new ArrayList<>();
        for (Transaction transaction : transactions) {
            addToList(initialTransactions, transaction);
        }
        accountsToTransactions.put(account, initialTransactions);
        try {
            writeAccount(account);
        } catch (IOException e) {
            accountsToTransactions.remove(account);
            throw e;
        }
    }

    @Override
    public void addTransaction(String account, Transaction transaction)
            throws TransactionAlreadyExistException, AccountDoesNotExistException,
                   TransactionAttributeException, IOException {

        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Konto existiert nicht: " + account);
        }

        List<Transaction> previous = getTransactions(account);

        addToList(accountsToTransactions.get(account), transaction);
        try {
            writeAccount(account);

        } catch (IOException e) {
            accountsToTransactions.put(account, previous);
            throw e;
        }
    }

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
        }
        else if (transaction instanceof Transfer) {
            if (!Double.isFinite(transaction.getAmount()) || transaction.getAmount() <= 0) {
                throw new TransactionAttributeException("Der Transfer-Betrag muss positiv und endlich sein.");
            }
        }

        if (transactions.contains(transaction)) {
            throw new TransactionAlreadyExistException("Transaktion existiert bereits.");
        }
        transactions.add(transaction);
    }

    @Override
    public void removeTransaction(String account, Transaction transaction)
            throws AccountDoesNotExistException, TransactionDoesNotExistException, IOException {

        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Konto existiert nicht: " + account);
        }
        List<Transaction> previous = getTransactions(account);
        if (!accountsToTransactions.get(account).remove(transaction)) {
            throw new TransactionDoesNotExistException("Transaktion existiert nicht.");
        }
        try {

            writeAccount(account);
        } catch (IOException e) {
            accountsToTransactions.put(account, previous);
            throw e;
        }
    }

    @Override
    public boolean containsTransaction(String account, Transaction transaction) {
        return accountsToTransactions.containsKey(account)
                && accountsToTransactions.get(account).contains(transaction);
    }

    @Override
    public double getAccountBalance(String account) {
        double balance = 0;
        for (Transaction transaction : getTransactions(account)) {
            balance += transaction.calculate();
        }
        return balance;
    }

    @Override
    public List<Transaction> getTransactions(String account) {
        if (!accountsToTransactions.containsKey(account)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(accountsToTransactions.get(account));
    }

    @Override
    public List<Transaction> getTransactionsSorted(String account, boolean asc) {
        List<Transaction> sorted = getTransactions(account);
        sorted.sort(Comparator.comparingDouble(Transaction::calculate));
        if (!asc) {
            Collections.reverse(sorted);
        }
        return sorted;
    }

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

    private void readAccounts() throws IOException {

        Path directory = Path.of(directoryName);
        Files.createDirectories(directory);

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(Transaction.class, new TransactionAdapter())
                .create();

        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.json")) {
            for (Path file : files) {

                String filename = file.getFileName().toString();
                String account = filename.substring(0, filename.length() - 5);

                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    Transaction[] transactions = gson.fromJson(reader, Transaction[].class);
                    if (transactions == null) {
                        throw new IOException("Ungültige Kontodatei: " + file);
                    }

                    accountsToTransactions.put
                            (account,
                                    new ArrayList<>(Arrays.asList(transactions)));
                } catch (JsonParseException e) {
                    throw new IOException("Kontodatei kann nicht gelesen werden: " + file, e);
                }
            }
        }
    }

    private void writeAccount(String account) throws IOException {

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(Transaction.class, new TransactionAdapter())
                .create();

        Path file = Path.of(directoryName, account + ".json");

        Transaction[] transactions =
                accountsToTransactions.get(account).toArray(new Transaction[0]);

        String json = gson.toJson(transactions, Transaction[].class);
        Path temporary = Path.of(directoryName, account + ".json.tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writer.write(json);
            }
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    @Override

    public void deleteAccount(String account) throws AccountDoesNotExistException, IOException {

        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Konto existiert nicht: " + account);
        }

        Files.deleteIfExists(Path.of(directoryName, account + ".json"));
        accountsToTransactions.remove(account);
    }

    @Override
    public List<String> getAllAccounts() {
        return new ArrayList<>(accountsToTransactions.keySet());
    }
}
