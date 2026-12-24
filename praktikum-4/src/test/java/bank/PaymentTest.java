package bank;

import bank.exceptions.TransactionAttributeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class PaymentTest {

    private Payment deposit;

    private Payment withdrawal;

    private Payment withoutFees;

    @BeforeEach
    void init() {
        deposit = new Payment("10.01.2026", 1000, "Gehalt", 0.05, 0.10);
        withdrawal = new Payment("11.01.2026", -1000, "Miete", 0.05, 0.10);
        withoutFees = new Payment("12.01.2026", 100, "Geschenk");
    }

    @Test
    void constructorStoresAttributes() {

        assertEquals("10.01.2026", deposit.getDate());

        assertEquals(1000, deposit.getAmount());

        assertEquals("Gehalt", deposit.getDescription());

        assertEquals(0.05, deposit.getIncomingInterest());

        assertEquals(0.10, deposit.getOutgoingInterest());

        assertEquals(0, withoutFees.getIncomingInterest());

        assertEquals(0, withoutFees.getOutgoingInterest());
    }

    @Test
    void copyConstructorCreatesIndependentObject() {
        Payment copy = new Payment(deposit);
        assertNotSame(deposit, copy);

        assertEquals(deposit, copy);
        copy.setDescription("Kopie");

        assertEquals("Gehalt", deposit.getDescription());
        assertNotEquals(deposit, copy);
    }

    @Test
    void calculateUsesBothFeeRatesWithoutChangingAmount() {

        assertEquals(950, deposit.calculate(), 0.000001);

        assertEquals(-1100, withdrawal.calculate(), 0.000001);

        assertEquals(100, withoutFees.calculate(), 0.000001);

        assertEquals(1000, deposit.getAmount());

        assertEquals(-1000, withdrawal.getAmount());

        withoutFees.setAmount(0);

        assertEquals(0, withoutFees.calculate());
    }

    @ParameterizedTest

    @ValueSource(doubles = {0, 0.05, 0.5, 1})
    void calculateWithDifferentFeeRates(double interest) {
        assertDoesNotThrow(() -> deposit.setIncomingInterest(interest));
        assertDoesNotThrow(() -> withdrawal.setOutgoingInterest(interest));

        assertEquals(1000 * (1 - interest), deposit.calculate(), 0.000001);

        assertEquals(-1000 * (1 + interest), withdrawal.calculate(), 0.000001);
    }

    @ParameterizedTest

    @ValueSource(doubles = {-0.1, 1.1})
    void invalidFeeRatesThrowException(double interest) {

        assertThrows(TransactionAttributeException.class, () -> deposit.setIncomingInterest(interest));
        assertThrows(TransactionAttributeException.class, () -> deposit.setOutgoingInterest(interest));
        assertThrows(TransactionAttributeException.class,
                () -> new Payment("x", 100, "x", interest, 0));

        assertEquals(0.05, deposit.getIncomingInterest());

        assertEquals(0.10, deposit.getOutgoingInterest());
    }

    @Test
    void equalsChecksAllAttributes() {

        assertEquals(deposit, deposit);

        assertEquals(deposit, new Payment(deposit));
        assertNotEquals(deposit, null);
        assertNotEquals(deposit, "Payment");

        Payment copy = new Payment(deposit);
        copy.setDate("Anderes Datum");

        assertNotEquals(deposit, copy);
        copy = new Payment(deposit);
        copy.setAmount(200);
        assertNotEquals(deposit, copy);
        copy = new Payment(deposit);
        copy.setIncomingInterest(0.2);
        assertNotEquals(deposit, copy);
        copy = new Payment(deposit);
        copy.setOutgoingInterest(0.2);
        assertNotEquals(deposit, copy);
    }

    @Test
    void toStringContainsAllAttributesAndCalculatedAmount() {

        assertEquals("Payment[Date=10.01.2026, Amount=950.0, Description=Gehalt, "
                + "IncomingInterest=0.05, OutgoingInterest=0.1]", deposit.toString());
    }
}
