package bank; //das interface gehört zum package bank
import bank.exceptions.*;
import java.util.List;

/**die konkrete implementierung steht in PrivateBank und PrivateBankAlt */
public interface Bank {

    /**
     * bankaya hesap ekler varsa throws gibt an, welche
     * exception die methode weitergeben kann. varsa zaten zaten var döndürür
     */

    void createAccount(String account) throws AccountAlreadyExistsException;

    /**
     * Adds an account (with specified transactions) to the bank.
     * Die Liste darf keine doppelten oder ungültigen Transaktionen enthalten.
     * @param account      the account to be added
     * @param transactions a list of already existing transactions which should be added to the newly created account
     * @throws AccountAlreadyExistsException    if the account already exists
     * @throws TransactionAlreadyExistException if the transaction already exists
     * @throws TransactionAttributeException    if the validation check for certain attributes fail
     */
    void createAccount(String account, List<Transaction> transactions)
            throws AccountAlreadyExistsException, TransactionAlreadyExistException, TransactionAttributeException;

    /**
     fügt eine Transaktion zu einem vorhandenen Konto hinzu.
     */
    void addTransaction(String account, Transaction transaction)
            throws TransactionAlreadyExistException, AccountDoesNotExistException, TransactionAttributeException;

    /**
     * Removes a transaction from an account. If the transaction does not exist, an exception is
     * thrown.
     *
     * @param account     the account from which the transaction is removed
     * @param transaction the transaction which is removed from the specified account
     * @throws AccountDoesNotExistException     if the specified account does not exist
     * @throws TransactionDoesNotExistException if the transaction cannot be found
     */
    void removeTransaction(String account, Transaction transaction)
            throws AccountDoesNotExistException, TransactionDoesNotExistException;

    /** ob eine passende Transaktion im Konto vorhanden ist
     bizim implementierung kullanir equals  */
    boolean containsTransaction(String account, Transaction transaction);

    /**
     * Calculates and returns the current account balance.
     *
     * @param account the selected account
     * @return the current account balance
     */
    double getAccountBalance(String account);

    //getTransactions liefert die Transaktionsliste eines Kontos zurück.
    List<Transaction> getTransactions(String account);

    /** interface hangi Sortieralgorithmus olacagini söylemiyor, privatebankta biz bunu yapiyoruz
     * aufsteigend ise true, absteigend ise false bunu da asc ile yaparsin */
    List<Transaction> getTransactionsSorted(String account, boolean asc);

    /**
     * Returns a list of either positive or negative transactions (-> calculated amounts).
     *
     * @param account  the selected account
     * @param positive selects if positive or negative transactions are listed
     * @return the list of all transactions by type
     */
    List<Transaction> getTransactionsByType(String account, boolean positive);
}
