import bank.Payment;
import bank.Transfer;

/** Testet Payment und Transfer mit gültigen und ungültigen Werten. */
public class Main {
    public static void main(String[] args) {
        // Payment: drei Konstruktoren
        Payment p1 = new Payment("26.10.2026", 100.0, "Einzahlung");
        Payment p2 = new Payment("26.10.2026", -50.0, "Auszahlung", 0.05, 0.10);
        Payment p3 = new Payment(p2);

        p1.setIncomingInterest(0.02);
        p1.setDescription("Geldeingang");
        System.out.println("Payment-Tests:");
        p1.printObject();
        p2.printObject();
        p3.printObject();

        // Ungültige Zinsen werden abgelehnt.
        p1.setIncomingInterest(1.5);
        p1.setOutgoingInterest(-0.1);
        p1.printObject();

        // Transfer: drei Konstruktoren
        Transfer t1 = new Transfer("26.10.2026", 20.0, "Überweisung");
        Transfer t2 = new Transfer("26.10.2026", 75.0, "Miete", "Anna", "Ben");
        Transfer t3 = new Transfer(t2);

        /**„Mit den Settern setze ich Sender und Recipient.“*/
        t1.setSender("Max");
        t1.setRecipient("Lisa");
        System.out.println("\nTransfer-Tests:");
        t1.printObject();
        t2.printObject();
        t3.printObject();

        // Ungültiger Betrag wird abgelehnt.
        t1.setAmount(-20.0);
        t1.printObject();

        // Getter testen.
        System.out.println("\nGetter-Tests:");
        System.out.println("Payment-Betrag: " + p1.getAmount());
        System.out.println("Transfer-Empfänger: " + t2.getRecipient());
    }
}
