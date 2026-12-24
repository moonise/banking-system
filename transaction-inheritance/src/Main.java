import bank.Payment;
import bank.Transfer;

/** Testet die Konstruktoren sowie calculate, toString und equals. */
public class Main {
    /**
     * Führt die Tests für Aufgabe 3 aus.
     * @param args wird nicht verwendet
     */
    public static void main(String[] args) {
        // Alle drei Payment-Konstruktoren; Ein- und Auszahlung.
        Payment p1 = new Payment("10.11.2026", 1000, "Einzahlung ohne Gebühren");
        Payment p2 = new Payment("10.11.2026", 1000, "Einzahlung", 0.05, 0.10);
        Payment p3 = new Payment(p2);
        Payment p4 = new Payment("10.11.2026", -1000, "Auszahlung", 0.05, 0.10);

        // Alle drei Transfer-Konstruktoren.
        Transfer t1 = new Transfer("10.11.2026", 1000, "Überweisung");
        Transfer t2 = new Transfer("10.11.2026", 1000, "Überweisung", "Anna", "Ben");
        Transfer t3 = new Transfer(t2);

        System.out.println("calculate():");
        System.out.println("p1: " + p1.calculate());
        System.out.println("p2: " + p2.calculate());
        System.out.println("p3: " + p3.calculate());
        System.out.println("p4: " + p4.calculate());
        System.out.println("t1: " + t1.calculate());
        System.out.println("t2: " + t2.calculate());
        System.out.println("t3: " + t3.calculate());

        System.out.println("\ntoString():");
        System.out.println(p1.toString());
        System.out.println(p2.toString());
        System.out.println(p3.toString());
        System.out.println(p4.toString());
        System.out.println(t1.toString());
        System.out.println(t2.toString());
        System.out.println(t3.toString());

        // Inhaltliche Gleichheit testen.
        System.out.println("\nequals():");
        System.out.println("p2.equals(p3): " + p2.equals(p3));
        System.out.println("p2.equals(p4): " + p2.equals(p4));
        System.out.println("t2.equals(t3): " + t2.equals(t3));
        System.out.println("t1.equals(t2): " + t1.equals(t2));

    }
}
