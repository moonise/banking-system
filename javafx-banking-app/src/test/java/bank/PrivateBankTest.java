package bank;

import bank.exceptions.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class PrivateBankTest {

    private Path directory;

    private PrivateBank bank;

    private Payment deposit;

    private Payment withdrawal;

    private IncomingTransfer incoming;

    private OutgoingTransfer outgoing;

    private List<Transaction> transactions;

    @BeforeEach
    void init() throws Exception {
        directory = Files.createTempDirectory("oos-p4-test-");
        bank = new PrivateBank("Meine Bank", 0.05, 0.10, directory.toString());
        deposit = new Payment("10.01.2026", 1000, "Gehalt");
        withdrawal = new Payment("11.01.2026", -200, "Bargeld");
        incoming = new IncomingTransfer("12.01.2026", 300, "Geschenk", "Eva", "Adam");
        outgoing = new OutgoingTransfer("13.01.2026", 100, "Miete", "Adam", "Eva");
        transactions = new ArrayList<>(Arrays.asList(deposit, withdrawal, incoming, outgoing));
        bank.createAccount("Adam");
    }

    @AfterEach
    void cleanUp() throws IOException {
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory)) {
            for (Path file : files) {
                Files.delete(file);
            }
        }
        Files.delete(directory);
    }

    @Test
    void constructorAndCopyConstructorLoadAccounts() throws Exception {

        assertEquals("Meine Bank", bank.getName());
        assertEquals(0.05, bank.getIncomingInterest());
        assertEquals(0.10, bank.getOutgoingInterest());
        bank.addTransaction("Adam", deposit);

        PrivateBank copy = new PrivateBank(bank);
        assertNotSame(bank, copy);
        assertEquals(bank, copy);
        assertEquals(deposit, copy.getTransactions("Adam").get(0));
    }

    @Test
    void settersUpdateBankSettings() {
        bank.setName("Neue Bank");
        bank.setIncomingInterest(0);
        bank.setOutgoingInterest(1);

        assertEquals("Neue Bank", bank.getName());
        assertEquals(0, bank.getIncomingInterest());
        assertEquals(1, bank.getOutgoingInterest());
    }

    @ParameterizedTest

    @ValueSource(doubles = {-0.1, 1.1})
    void invalidBankFeesThrowException(double interest) {

        assertThrows(TransactionAttributeException.class, () -> bank.setIncomingInterest(interest));
        assertThrows(TransactionAttributeException.class, () -> bank.setOutgoingInterest(interest));
        assertThrows(TransactionAttributeException.class,
                () -> new PrivateBank("x", interest, 0, directory.toString()));
        assertThrows(TransactionAttributeException.class,
                () -> new PrivateBank("x", 0, interest, directory.toString()));
    }

    @Test
    void createEmptyAccountWritesEmptyJsonArray() throws Exception {

        assertDoesNotThrow(() -> bank.createAccount("Eva"));
        assertTrue(Files.exists(directory.resolve("Eva.json")));

        assertEquals("[]", Files.readString(directory.resolve("Eva.json")).trim());

        PrivateBank reloaded = new PrivateBank(bank);
        assertThrows(AccountAlreadyExistsException.class, () -> reloaded.createAccount("Eva"));
        assertThrows(AccountAlreadyExistsException.class, () -> bank.createAccount("Adam"));
    }

    @Test
    void createAccountWithTransactionsWritesAndLoadsAllTypes() throws Exception {
        bank.createAccount("Eva", transactions);

        PrivateBank reloaded = new PrivateBank(bank);

        assertEquals(transactions, reloaded.getTransactions("Eva"));
        assertEquals(Payment.class, reloaded.getTransactions("Eva").get(0).getClass());
        assertEquals(IncomingTransfer.class, reloaded.getTransactions("Eva").get(2).getClass());
        assertEquals(OutgoingTransfer.class, reloaded.getTransactions("Eva").get(3).getClass());
        assertEquals(930, reloaded.getAccountBalance("Eva"), 0.000001);

        assertThrows(AccountAlreadyExistsException.class, () -> bank.createAccount("Eva", transactions));
    }

    @Test
    void duplicateStartTransactionsAreRejected() {

        transactions.add(new Payment(deposit));

        assertThrows(TransactionAlreadyExistException.class, () -> bank.createAccount("Eva", transactions));
        assertFalse(Files.exists(directory.resolve("Eva.json")));
        assertDoesNotThrow(() -> bank.createAccount("Eva"));
    }

    @Test
    void invalidTransactionIsRejectedWhenCreatingAccount() {

        transactions.add(null);

        assertThrows(TransactionAttributeException.class, () -> bank.createAccount("Eva", transactions));
        assertFalse(Files.exists(directory.resolve("Eva.json")));
    }

    @Test
    void addTransactionAppliesBankFeesAndPersists() throws Exception {
        assertFalse(bank.containsTransaction("Adam", deposit));

        assertDoesNotThrow(() -> bank.addTransaction("Adam", deposit));

        assertEquals(0.05, deposit.getIncomingInterest());
        assertEquals(0.10, deposit.getOutgoingInterest());
        assertTrue(bank.containsTransaction("Adam", new Payment(deposit)));

        assertTrue(new PrivateBank(bank).containsTransaction("Adam", deposit));
        assertThrows(TransactionAlreadyExistException.class,
                () -> bank.addTransaction("Adam", new Payment("10.01.2026", 1000, "Gehalt")));
        assertThrows(AccountDoesNotExistException.class, () -> bank.addTransaction("Unbekannt", deposit));
        assertThrows(TransactionAttributeException.class, () -> bank.addTransaction("Adam", null));
    }

    @Test
    void removeTransactionUpdatesStoredAccount() throws Exception {
        bank.addTransaction("Adam", deposit);

        assertDoesNotThrow(() -> bank.removeTransaction("Adam", new Payment(deposit)));
        assertFalse(bank.containsTransaction("Adam", deposit));

        assertTrue(new PrivateBank(bank).getTransactions("Adam").isEmpty());
        assertThrows(TransactionDoesNotExistException.class, () -> bank.removeTransaction("Adam", deposit));
        assertThrows(AccountDoesNotExistException.class, () -> bank.removeTransaction("Unbekannt", deposit));
    }

    @Test
    void balanceSumsCalculatedAmounts() throws Exception {
        bank.createAccount("Eva", transactions);

        assertEquals(930, bank.getAccountBalance("Eva"), 0.000001);
        assertEquals(0, bank.getAccountBalance("Adam"));
        assertEquals(0, bank.getAccountBalance("Unbekannt"));
    }

    @Test
    void getTransactionsReturnsListCopy() throws Exception {
        bank.createAccount("Eva", transactions);
        List<Transaction> result = bank.getTransactions("Eva");

        assertEquals(transactions, result);

        result.clear();
        assertEquals(4, bank.getTransactions("Eva").size());
        assertTrue(bank.getTransactions("Unbekannt").isEmpty());
        assertFalse(bank.containsTransaction("Unbekannt", deposit));
    }

    @ParameterizedTest

    @ValueSource(booleans = {true, false})
    void sortUsesCalculatedAmounts(boolean ascending) throws Exception {
        bank.createAccount("Eva", transactions);
        List<Transaction> sorted = bank.getTransactionsSorted("Eva", ascending);
        List<Transaction> expected = ascending
                ? Arrays.asList(withdrawal, outgoing, incoming, deposit)
                : Arrays.asList(deposit, incoming, outgoing, withdrawal);

        assertEquals(expected, sorted);
        assertEquals(transactions, bank.getTransactions("Eva"));
        assertTrue(bank.getTransactionsSorted("Unbekannt", ascending).isEmpty());
    }

    @ParameterizedTest

    @ValueSource(booleans = {true, false})
    void filterUsesCalculatedSigns(boolean positive) throws Exception {
        bank.createAccount("Eva", transactions);
        bank.addTransaction("Eva", new Payment("x", 0, "Nullbetrag"));
        List<Transaction> expected = positive
                ? Arrays.asList(deposit, incoming) : Arrays.asList(withdrawal, outgoing);

        assertEquals(expected, bank.getTransactionsByType("Eva", positive));
        assertTrue(bank.getTransactionsByType("Unbekannt", positive).isEmpty());
    }

    @Test
    void equalsChecksSettingsDirectoryAndAccounts() throws Exception {
        PrivateBank other = new PrivateBank(bank);

        assertEquals(bank, bank);
        assertEquals(bank, other);
        assertNotEquals(bank, null);
        assertNotEquals(bank, deposit);

        other.setName("Andere Bank");
        assertNotEquals(bank, other);
        other.setName(bank.getName());
        other.setIncomingInterest(0.2);
        assertNotEquals(bank, other);
        other.setIncomingInterest(bank.getIncomingInterest());
        other.setOutgoingInterest(0.2);
        assertNotEquals(bank, other);
        other.setOutgoingInterest(bank.getOutgoingInterest());
        bank.addTransaction("Adam", deposit);
        assertNotEquals(bank, other);
        other = new PrivateBank(bank);
        assertEquals(bank, other);
        assertNotEquals(bank, new PrivateBank("Meine Bank", 0.05, 0.10,
                directory.resolve("andererOrdner").toString()));
        Files.delete(directory.resolve("andererOrdner"));
    }

    @Test
    void toStringContainsAllBankAttributes() {
        String text = bank.toString();
        assertTrue(text.contains("Meine Bank"));
        assertTrue(text.contains("IncomingInterest=0.05"));
        assertTrue(text.contains("OutgoingInterest=0.1"));
        assertTrue(text.contains("Directory=" + directory));
        assertTrue(text.contains("Adam=[]"));
    }

    @Test
    void readMatchesProvidedPersistenceSample() throws Exception {
        try (InputStream sample = getClass().getResourceAsStream("/PersistenceSample.json")) {
            assertNotNull(sample);
            Files.copy(sample, directory.resolve("Beispiel.json"));
        }

        PrivateBank reloaded = new PrivateBank(bank);
        List<Transaction> loaded = reloaded.getTransactions("Beispiel");

        assertEquals(3, loaded.size());
        assertEquals(Payment.class, loaded.get(0).getClass());
        assertEquals(IncomingTransfer.class, loaded.get(1).getClass());
        assertEquals(OutgoingTransfer.class, loaded.get(2).getClass());
        assertEquals(0.025, ((Payment) loaded.get(0)).getIncomingInterest());

        assertEquals(1562.5, reloaded.getAccountBalance("Beispiel"), 0.000001);
        reloaded.addTransaction("Beispiel", deposit);

        JsonArray json = JsonParser.parseString(Files.readString(directory.resolve("Beispiel.json"))).getAsJsonArray();
        assertEquals(4, json.size());
        assertEquals(2, json.get(0).getAsJsonObject().size());
        assertEquals("Payment", json.get(0).getAsJsonObject().get("CLASSNAME").getAsString());
        assertEquals(1500, json.get(0).getAsJsonObject().getAsJsonObject("INSTANCE").get("amount").getAsDouble());
        assertEquals("OutgoingTransfer", json.get(2).getAsJsonObject().get("CLASSNAME").getAsString());
        assertEquals(reloaded, new PrivateBank(reloaded));
    }

    @Test
    void invalidJsonOrUnknownClassProducesIOException() throws Exception {
        Path file = directory.resolve("Defekt.json");

        Files.writeString(file, "keine gültige JSON-Datei");

        assertThrows(IOException.class, () -> new PrivateBank(bank));
        Files.writeString(file, "[{\"CLASSNAME\":\"Unknown\",\"INSTANCE\":{}}]");
        assertThrows(IOException.class, () -> new PrivateBank(bank));
    }

    @Test
    void filesystemErrorsAreReportedWithoutChangingAccount() throws Exception {

        Files.createDirectory(directory.resolve("Eva.json.tmp"));

        assertThrows(IOException.class, () -> bank.createAccount("Eva"));
        assertDoesNotThrow(() -> bank.createAccount("Eva"));
        Files.createDirectory(directory.resolve("Adam.json.tmp"));
        assertThrows(IOException.class, () -> bank.addTransaction("Adam", deposit));
        assertTrue(bank.getTransactions("Adam").isEmpty());
    }

    @Test
    void getAllAccountsReturnsAccountNames() throws Exception {
        bank.createAccount("Eva");
        List<String> names = bank.getAllAccounts();

        assertEquals(2, names.size());
        assertTrue(names.contains("Adam"));
        assertTrue(names.contains("Eva"));
        names.clear();
        assertEquals(2, bank.getAllAccounts().size());
    }

    @Test
    void deleteAccountRemovesFileAndAccount() throws Exception {
        bank.addTransaction("Adam", deposit);
        bank.deleteAccount("Adam");
        assertFalse(bank.getAllAccounts().contains("Adam"));
        assertFalse(Files.exists(directory.resolve("Adam.json")));
        assertFalse(new PrivateBank(bank).getAllAccounts().contains("Adam"));

        assertThrows(AccountDoesNotExistException.class, () -> bank.deleteAccount("Adam"));
    }
}
