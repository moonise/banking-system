import bank.*;
import bank.exceptions.*;
import java.util.ArrayList;
import java.util.List;

/** Testet die Bankmethoden und die geforderten Fehlerfälle aus Praktikum 3. */
public class Main {
    /**
     * Führt die Tests für Aufgabe 3 aus.
     * @param args wird nicht verwendet
     * @throws Exception bei unerwarteten Fehlern in den gültigen Operationen
     */
    public static void main(String[] args) throws Exception {
        PrivateBank bank = new PrivateBank("Meine Bank", 0.05, 0.10);
        PrivateBank other = new PrivateBank("Meine Bank", 0.05, 0.10);
        System.out.println("Leere Banken gleich (true): " + bank.equals(other));

        // Variante 1: Die Transfer-Unterklassen bestimmen das Vorzeichen.
        bank.createAccount("Adam");
        Payment deposit = new Payment("21.11.2026", 1000, "Gehalt");
        Payment withdrawal = new Payment("21.11.2026", -200, "Bargeld");
        bank.addTransaction("Adam", deposit);
        bank.addTransaction("Adam", withdrawal);
        bank.addTransaction("Adam", new IncomingTransfer("21.11.2026", 300, "Geschenk", "Eva", "Adam"));
        bank.addTransaction("Adam", new OutgoingTransfer("21.11.2026", 100, "Miete", "Adam", "Eva"));
        System.out.println("Banken nach Kontoeintrag gleich (false): " + bank.equals(other));
        System.out.println("Payment vorhanden (true): " + bank.containsTransaction("Adam", deposit));
        System.out.println("Saldo Adam (930): " + bank.getAccountBalance("Adam"));
        System.out.println("Alle: " + bank.getTransactions("Adam"));
        System.out.println("Aufsteigend: " + bank.getTransactionsSorted("Adam", true));
        System.out.println("Absteigend: " + bank.getTransactionsSorted("Adam", false));
        System.out.println("Positiv: " + bank.getTransactionsByType("Adam", true));
        System.out.println("Negativ: " + bank.getTransactionsByType("Adam", false));

        List<Transaction> initial = new ArrayList<>();
        initial.add(new Payment("21.11.2026", 500, "Startguthaben"));
        bank.createAccount("Eva", initial);
        System.out.println("Saldo Eva (475): " + bank.getAccountBalance("Eva"));
        bank.removeTransaction("Adam", withdrawal);
        System.out.println("Nach Entfernen vorhanden (false): " + bank.containsTransaction("Adam", withdrawal));
        System.out.println("Saldo nach Entfernen (1150): " + bank.getAccountBalance("Adam"));

        // Variante 2: Die Bank bestimmt die Richtung normaler Transfers anhand des Absenders.
        PrivateBankAlt alternative = new PrivateBankAlt("Alternative Bank", 0.05, 0.10);
        alternative.createAccount("Adam");
        alternative.addTransaction("Adam", new Payment("21.11.2026", 1000, "Gehalt"));
        alternative.addTransaction("Adam", new Transfer("21.11.2026", 300, "Geschenk", "Eva", "Adam"));
        alternative.addTransaction("Adam", new Transfer("21.11.2026", 100, "Miete", "Adam", "Eva"));
        System.out.println("Alt-Saldo Adam (1150): " + alternative.getAccountBalance("Adam"));
        System.out.println("Beide Salden gleich (true): "
                + (bank.getAccountBalance("Adam") == alternative.getAccountBalance("Adam")));
        alternative.createAccount("Eva", initial);
        System.out.println("Alt-Saldo Eva (475): " + alternative.getAccountBalance("Eva"));
        System.out.println("Alt-Alle: " + alternative.getTransactions("Adam"));
        System.out.println("Alt-Aufsteigend: " + alternative.getTransactionsSorted("Adam", true));
        System.out.println("Alt-Absteigend: " + alternative.getTransactionsSorted("Adam", false));
        System.out.println("Alt-Positiv: " + alternative.getTransactionsByType("Adam", true));
        System.out.println("Alt-Negativ: " + alternative.getTransactionsByType("Adam", false));
        Transaction removed = alternative.getTransactions("Adam").get(0);
        alternative.removeTransaction("Adam", removed);
        System.out.println("Alt-Entfernte Transaktion vorhanden (false): "
                + alternative.containsTransaction("Adam", removed));

        // Jeden geforderten Exception-Typ an einem Fehlerfall zeigen.
        // fängt eine exception ab und behandelt sie
        try {//Hier steht der Code, der eine Exception auslösen kann.
            bank.createAccount("Adam"); //adam zaten varsa catch calisir
        } catch (AccountAlreadyExistsException e) {//catch fängt die Exception ab.
            System.out.println("Erwarteter Fehler: " + e.getMessage());
                                                                      // Mit getMessage geben wir die Fehlermeldung aus
        }
        try {
            bank.addTransaction("Unbekannt", deposit);
        } catch (AccountDoesNotExistException e) {
            System.out.println("Erwarteter Fehler: " + e.getMessage());
        }
        try {
            bank.addTransaction("Adam", deposit);
        } catch (TransactionAlreadyExistException e) {
            System.out.println("Erwarteter Fehler: " + e.getMessage());
        }
        try {
            bank.removeTransaction("Adam", withdrawal);
        } catch (TransactionDoesNotExistException e) {
            System.out.println("Erwarteter Fehler: " + e.getMessage());
        }
        try {
            new Transfer("21.11.2026", -100, "Ungültiger Betrag");
        } catch (TransactionAttributeException e) {
            System.out.println("Erwarteter Fehler: " + e.getMessage());
        }
        try {
            new Payment("21.11.2026", 100, "Ungültige Gebühr", 1.5, 0);
        } catch (TransactionAttributeException e) {
            System.out.println("Erwarteter Fehler: " + e.getMessage());
        }
    }
}
