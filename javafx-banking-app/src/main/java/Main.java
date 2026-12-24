import bank.PrivateBank;

public class Main {

    public static void main(String[] args) throws java.io.IOException {
        PrivateBank bank = new PrivateBank("Meine Bank", 0.05, 0.10, "accounts");
        System.out.println(bank);
        System.out.println("Transaktionen Adam: " + bank.getTransactions("Adam"));
        System.out.println("Saldo Adam: " + bank.getAccountBalance("Adam"));
    }
}
