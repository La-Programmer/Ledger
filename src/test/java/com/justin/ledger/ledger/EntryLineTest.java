package com.justin.ledger.ledger;

import com.justin.ledger.money.CurrencyUnitEnum;
import com.justin.ledger.money.Money;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


public class EntryLineTest {
    @Test
    public void debitStoresPositiveAmount() {
        EntryLine debitEntry = EntryLine.debit(AccountId.generate("123456-178910-111213"), Money.of("100.00", CurrencyUnitEnum.NGN));
        assertTrue(debitEntry.getMoney().isPositive());
    }

    @Test
    public void creditStoresNegativeAmount() {
        EntryLine creditEntry = EntryLine.credit(AccountId.generate("123456-178910-111213"), Money.of("100.00", CurrencyUnitEnum.NGN));
        assertTrue(creditEntry.getMoney().isNegative());
    }

    @Test
    public void debitRejectsInvalidInputs() {
        assertThrows(
                IllegalArgumentException.class, () -> {
                    EntryLine.debit(AccountId.generate("123456-178910-111213"), Money.of("0", CurrencyUnitEnum.JPY));
                }
        );
        assertThrows(
                IllegalArgumentException.class, () -> {
                    EntryLine.debit(AccountId.generate("123456-178910-111213"), Money.of("-10.00", CurrencyUnitEnum.JPY));
                }
        );
        assertThrows(
                NullPointerException.class, () -> {
                    EntryLine.debit(null, Money.of("-10.00", CurrencyUnitEnum.JPY));
                }
        );
        assertThrows(
                NullPointerException.class, () -> {
                    EntryLine.debit(AccountId.generate("123456-178910-111213"), null);
                }
        );
    }

    @Test
    public void creditRejectsInvalidInputs() {
        assertThrows(
                IllegalArgumentException.class, () -> {
                    EntryLine.credit(AccountId.generate("123456-178910-111213"), Money.of("0.00", CurrencyUnitEnum.JPY));
                }
        );
        assertThrows(
                IllegalArgumentException.class, () -> {
                    EntryLine.credit(AccountId.generate("123456-178910-111213"), Money.of("-10.00", CurrencyUnitEnum.JPY));
                }
        );
        assertThrows(
                NullPointerException.class, () -> {
                    EntryLine.credit(null, Money.of("-10.00", CurrencyUnitEnum.JPY));
                }
        );
        assertThrows(
                NullPointerException.class, () -> {
                    EntryLine.credit(AccountId.generate("123456-178910-111213"), null);
                }
        );
    }

    @Test
    public void debitLineReportsDebit() {
        EntryLine entry = EntryLine.debit(AccountId.generate("123456-178910-111213"), Money.of("100.00", CurrencyUnitEnum.JPY));
        assertTrue(entry.isDebit());
    }

    @Test
    public void creditLineReportsCredit() {
        EntryLine entry = EntryLine.credit(AccountId.generate("123456-178910-111213"), Money.of("100.00", CurrencyUnitEnum.JPY));
        assertTrue(entry.isCredit());
    }

    @Test
    public void testEquality() {
        EntryLine debitEntry1 = EntryLine.debit(AccountId.generate("123456-178910-111213"), Money.of("100.00", CurrencyUnitEnum.JPY));
        EntryLine debitEntry2 = EntryLine.debit(AccountId.generate("123456-178910-111213"), Money.of("100", CurrencyUnitEnum.JPY));

        EntryLine creditEntry1 = EntryLine.credit(AccountId.generate("123456-178910-111213"), Money.of("100.00", CurrencyUnitEnum.USD));
        EntryLine creditEntry2 = EntryLine.credit(AccountId.generate("123456-178910-111213"), Money.of("100", CurrencyUnitEnum.USD));

        assertEquals(debitEntry1, debitEntry2);
        assertEquals(creditEntry1, creditEntry2);

        assertNotEquals(debitEntry1, creditEntry1);
        assertNotEquals(debitEntry2, creditEntry2);
    }

    @Test
    public void worksAsHashMapKey() {
        Map<EntryLine, String> balances = new HashMap<>();
        EntryLine stored = EntryLine.debit(
                AccountId.generate("123e-e89b-f4f4-242f-ed2f"), Money.of("100000", CurrencyUnitEnum.USD)
        );
        EntryLine lookUp = EntryLine.debit(
                AccountId.generate("123e-e89b-f4f4-242f-ed2f"), Money.of("100000.000", CurrencyUnitEnum.USD)
        );

        balances.put(stored, "first");

        assertNotSame(stored, lookUp);
        assertEquals("first", balances.get(lookUp));
        assertTrue(balances.containsKey(lookUp));
    }
}
