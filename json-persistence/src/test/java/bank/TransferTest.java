package bank;

import bank.exceptions.TransactionAttributeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {

    private Transfer transfer;

    private Transfer withoutNames;

    @BeforeEach
    void init() {
        transfer = new Transfer("10.01.2026", 300, "Miete", "Adam", "Eva");
        withoutNames = new Transfer("11.01.2026", 100, "Überweisung");
    }

    @Test
    void constructorsStoreAttributes() {

        assertEquals("10.01.2026", transfer.getDate());

        assertEquals(300, transfer.getAmount());

        assertEquals("Miete", transfer.getDescription());

        assertEquals("Adam", transfer.getSender());

        assertEquals("Eva", transfer.getRecipient());

        assertNull(withoutNames.getSender());
        assertNull(withoutNames.getRecipient());
    }

    @Test
    void copyConstructorCreatesIndependentObject() {
        Transfer copy = new Transfer(transfer);

        assertNotSame(transfer, copy);

        assertEquals(transfer, copy);

        copy.setSender("Andere Person");

        assertEquals("Adam", transfer.getSender());
        assertNotEquals(transfer, copy);
    }

    @ParameterizedTest

    @ValueSource(doubles = {1, 100, 300})
    void calculateForAllTransferTypes(double amount) {
        transfer.setAmount(amount);

        IncomingTransfer incoming = new IncomingTransfer("x", amount, "x", "Eva", "Adam");

        OutgoingTransfer outgoing = new OutgoingTransfer("x", amount, "x", "Adam", "Eva");

        assertEquals(amount, transfer.calculate());

        assertEquals(amount, incoming.calculate());

        assertEquals(-amount, outgoing.calculate());

        assertEquals(amount, outgoing.getAmount());
    }

    @ParameterizedTest

    @ValueSource(doubles = {0, -1})
    void invalidAmountThrowsException(double amount) {

        assertThrows(TransactionAttributeException.class, () -> transfer.setAmount(amount));

        assertThrows(TransactionAttributeException.class, () -> new Transfer("x", amount, "x"));

        assertEquals(300, transfer.getAmount());
    }

    @Test
    void equalsChecksAllAttributes() {

        assertEquals(transfer, transfer);

        assertEquals(transfer, new Transfer(transfer));
        assertNotEquals(transfer, null);
        assertNotEquals(transfer, "Transfer");
        Transfer copy = new Transfer(transfer);
        copy.setRecipient("Andere Person");
        assertNotEquals(transfer, copy);
        copy = new Transfer(transfer);
        copy.setDate("Anderes Datum");
        assertNotEquals(transfer, copy);
        copy = new Transfer(transfer);
        copy.setAmount(1);
        assertNotEquals(transfer, copy);
        copy = new Transfer(transfer);
        copy.setDescription("Anderer Zweck");
        assertNotEquals(transfer, copy);

        assertEquals(withoutNames, new Transfer(withoutNames));
    }

    @Test
    void toStringContainsAllAttributes() {

        assertEquals("Transfer[Date=10.01.2026, Amount=300.0, Description=Miete, "
                + "Sender=Adam, Recipient=Eva]", transfer.toString());
    }
}
