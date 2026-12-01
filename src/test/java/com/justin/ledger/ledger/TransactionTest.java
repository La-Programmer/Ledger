package com.justin.ledger.ledger;

import com.justin.ledger.money.CurrencyUnitEnum;
import com.justin.ledger.money.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionTest {

    /** Decimal places of the currency, read from Money itself so no enum API is assumed. */
    private static int scaleOf(CurrencyUnitEnum currency) {
        return Money.of("0", currency).getAmount().scale();
    }

    /** The smallest representable amount: 0.01 NGN, 1 JPY, 0.001 KWD. */
    private static Money minorUnit(CurrencyUnitEnum currency) {
        return Money.of(BigDecimal.ONE.movePointLeft(scaleOf(currency)), currency);
    }

    private static EntryLine debit(Money amount) {
        return EntryLine.debit(AccountId.generate(), amount);
    }

    private static EntryLine credit(Money amount) {
        return EntryLine.credit(AccountId.generate(), amount);
    }

// ---------------- 1 & 2: off by one minor unit, any currency ----------------

    /** Debits exceed credits by exactly one minor unit. */
    private static EntryLine[] debitsExceedByOneMinorUnit(CurrencyUnitEnum currency) {
        Money base = Money.of("1000", currency);
        return new EntryLine[]{
                debit(base.plus(minorUnit(currency))),
                credit(base)
        };
    }

    /** Credits exceed debits by exactly one minor unit. */
    private static EntryLine[] creditsExceedByOneMinorUnit(CurrencyUnitEnum currency) {
        Money base = Money.of("1000", currency);
        return new EntryLine[]{
                debit(base),
                credit(base.plus(minorUnit(currency)))
        };
    }

// ---------------- 3: one-sided lists ----------------

    private static EntryLine[] onlyDebits(int count, CurrencyUnitEnum currency) {
        requirePositive(count);
        EntryLine[] lines = new EntryLine[count];
        for (int i = 0; i < count; i++) {
            lines[i] = debit(Money.of(BigDecimal.valueOf((i + 1) * 100L), currency));
        }
        return lines;
    }

    private static EntryLine[] onlyCredits(int count, CurrencyUnitEnum currency) {
        requirePositive(count);
        EntryLine[] lines = new EntryLine[count];
        for (int i = 0; i < count; i++) {
            lines[i] = credit(Money.of(BigDecimal.valueOf((i + 1) * 100L), currency));
        }
        return lines;
    }

// ---------------- 4: the abs() trap ----------------

    private static EntryLine[] twoEqualDebits(CurrencyUnitEnum currency) {
        Money amount = Money.of("1000", currency);
        return new EntryLine[]{debit(amount), debit(amount)};
    }

    private static EntryLine[] twoEqualCredits(CurrencyUnitEnum currency) {
        Money amount = Money.of("1000", currency);
        return new EntryLine[]{credit(amount), credit(amount)};
    }

// ---------------- 5: long lists, imbalance at a chosen position ----------------

    /** 2 * pairs lines, alternating debit/credit with matching amounts. Always balanced. */
    private static EntryLine[] balancedLongList(int pairs, CurrencyUnitEnum currency) {
        return longList(pairs, currency, -1);
    }

    /** Same list, but the line at lineIndex is one minor unit too large, so the list is unbalanced. */
    private static EntryLine[] longListOffByOneUnitAt(int pairs, CurrencyUnitEnum currency, int lineIndex) {
        if (lineIndex < 0 || lineIndex >= pairs * 2) {
            throw new IllegalArgumentException("lineIndex out of range: " + lineIndex);
        }
        return longList(pairs, currency, lineIndex);
    }

    private static EntryLine[] longListOffByOneUnitAtFirstLine(int pairs, CurrencyUnitEnum currency) {
        return longListOffByOneUnitAt(pairs, currency, 0);
    }

    private static EntryLine[] longListOffByOneUnitAtLastLine(int pairs, CurrencyUnitEnum currency) {
        return longListOffByOneUnitAt(pairs, currency, pairs * 2 - 1);
    }

    private static EntryLine[] longList(int pairs, CurrencyUnitEnum currency, int offIndex) {
        requirePositive(pairs);
        EntryLine[] lines = new EntryLine[pairs * 2];
        for (int k = 0; k < lines.length; k++) {
            // lines 2i and 2i+1 share an amount, so each debit has a matching credit
            Money amount = Money.of(BigDecimal.valueOf((k / 2 + 1) * 100L), currency);
            if (k == offIndex) {
                amount = amount.plus(minorUnit(currency));
            }
            lines[k] = (k % 2 == 0) ? debit(amount) : credit(amount);
        }
        return lines;
    }

// ---------------- 6: same value, different text ----------------

    /** One debit and one credit built from different strings, e.g. "100.5" and "100.50". */
    private static EntryLine[] sameValueDifferentText(String debitText, String creditText, CurrencyUnitEnum currency) {
        return new EntryLine[]{
                debit(Money.of(debitText, currency)),
                credit(Money.of(creditText, currency))
        };
    }

// ---------------- 7: large amounts ----------------

    /**
     * Hundreds of billions plus a fractional minor unit, balanced across three lines:
     * debit (big + unit) against credits of big and of one unit.
     */
    private static EntryLine[] largeAmountsBalanced(CurrencyUnitEnum currency) {
        Money big = Money.of("500000000000", currency);
        Money unit = minorUnit(currency);
        return new EntryLine[]{
                debit(big.plus(unit)),
                credit(big),
                credit(unit)
        };
    }

// ---------------- 8: many small lines against one ----------------

    /** n debits of one minor unit each, against a single credit of n minor units. Balanced. */
    private static EntryLine[] manySmallLinesAgainstOne(int n, CurrencyUnitEnum currency) {
        requirePositive(n);
        Money unit = minorUnit(currency);
        EntryLine[] lines = new EntryLine[n + 1];
        for (int i = 0; i < n; i++) {
            lines[i] = debit(unit);
        }
        lines[n] = credit(Money.of(unit.getAmount().multiply(BigDecimal.valueOf(n)), currency));
        return lines;
    }

    private static void requirePositive(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("count must be at least 1");
        }
    }

    @Test
    public void balancedTwoLineTransactionAccepted() {
        EntryLine[] entries = balancedLongList(34, CurrencyUnitEnum.KWD);
        assertDoesNotThrow(() -> {
            Transaction.of(
                    TransactionReference.of(UUID.randomUUID().toString()), entries,   ""
            );
        });
    }

//    Test entries validation logic
    @Test
    public void nullInputsThrow() {
        EntryLine[] entriesWithNull = {
                null, EntryLine.debit(AccountId.generate(), Money.of("1000000.01", CurrencyUnitEnum.NGN)), null
        };
        assertThrows(NullPointerException.class, () -> {
            Transaction.validateEntries(null);
        });
        assertThrows(NullPointerException.class, () -> {
            Transaction.validateEntries(entriesWithNull);
        });
    }

    @Test
    public void invalidNumberOfEntriesIsRejected() {
        EntryLine[] oneEntry = {
                EntryLine.debit(AccountId.generate(), Money.of("1000000.01", CurrencyUnitEnum.NGN))
        };
        EntryLine[] zeroEntries = {};

        assertThrows(IllegalArgumentException.class, () -> {
            Transaction.validateEntries(oneEntry);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            Transaction.validateEntries(zeroEntries);
        });
    }

    @Test
    public void validNumberOfEntriesIsAccepted() {
        EntryLine[] twoBalancedEntries = balancedLongList(1, CurrencyUnitEnum.NGN);
        EntryLine[] fourBalancedEntries = balancedLongList(2, CurrencyUnitEnum.USD);
        EntryLine[] fiftyBalancedEntries = balancedLongList(25, CurrencyUnitEnum.KWD);

        assertDoesNotThrow(() -> {
            Transaction.validateEntries(twoBalancedEntries);
        });

        assertDoesNotThrow(() -> {
            Transaction.validateEntries(fourBalancedEntries);
        });

        assertDoesNotThrow(() -> {
            Transaction.validateEntries(fiftyBalancedEntries);
        });
    }

    @Test
    public void checkUnbalancedEntriesThrow() {
        EntryLine[] unbalancedEntries1 = longListOffByOneUnitAtFirstLine(43, CurrencyUnitEnum.JPY);
        EntryLine[] unbalancedEntries2 = longListOffByOneUnitAtLastLine(90, CurrencyUnitEnum.KWD);

        assertThrows(UnbalancedEntriesException.class, () -> {
           Transaction.validateEntries(unbalancedEntries1);
        });

        assertThrows(UnbalancedEntriesException.class, () -> {
            Transaction.validateEntries(unbalancedEntries2);
        });
    }

    @Test
    public void debitOnlyEntriesThrow() {
        EntryLine[] debitOnlyEntries = onlyDebits(29, CurrencyUnitEnum.USD);

        assertThrows(UnbalancedEntriesException.class, () -> {
            Transaction.validateEntries(debitOnlyEntries);
        });
    }

    @Test
    public void creditOnlyEntriesThrow() {
        EntryLine[] creditOnlyEntries = onlyCredits(29, CurrencyUnitEnum.USD);

        assertThrows(UnbalancedEntriesException.class, () -> {
            Transaction.validateEntries(creditOnlyEntries);
        });
    }

    @Test
    public void twoEqualDebitEntriesThrow() {
        EntryLine[] equalDebitEntries = twoEqualDebits(CurrencyUnitEnum.JPY);

        assertThrows(UnbalancedEntriesException.class, () -> {
            Transaction.validateEntries(equalDebitEntries);
        });
    }

    @Test
    public void twoEqualCreditEntriesThrow() {
        EntryLine[] equalCreditEntries = twoEqualCredits(CurrencyUnitEnum.KWD);

        assertThrows(UnbalancedEntriesException.class, () -> {
            Transaction.validateEntries(equalCreditEntries);
        });
    }

    @Test
    public void largeAmountsDoNotThrow() {
        EntryLine[] largeEntries = largeAmountsBalanced(CurrencyUnitEnum.USD);

        assertDoesNotThrow(() -> {
            Transaction.validateEntries(largeEntries);
        });
    }

    @Test
    public void manySmallEntriesBalancedAgainstOneLargeEntry() {
        EntryLine[] entries = manySmallLinesAgainstOne(100, CurrencyUnitEnum.JPY);

        assertDoesNotThrow(() -> {
            Transaction.validateEntries(entries);
        });
    }

    @Test
    public void balancedMixedCurrenciesDoNotThrow() {
        EntryLine[] mixedCurrNGNPart = balancedLongList(3, CurrencyUnitEnum.NGN);
        EntryLine[] mixedCurrUSDPart = balancedLongList(6, CurrencyUnitEnum.USD);

        EntryLine[] combined = Arrays.copyOf(mixedCurrNGNPart, mixedCurrNGNPart.length + mixedCurrUSDPart.length);
        System.arraycopy(mixedCurrUSDPart, 0, combined, mixedCurrNGNPart.length, mixedCurrUSDPart.length);

        assertDoesNotThrow(() -> {
            Transaction.validateEntries(combined);
        });
    }

    @Test
    public void unbalancedMixedCurrenciesThrow() {
        EntryLine[] mixedCurrNGNPart = balancedLongList(3, CurrencyUnitEnum.NGN);
        EntryLine[] mixedCurrKWDPart = longList(6, CurrencyUnitEnum.KWD, 9);

        EntryLine[] combined = Arrays.copyOf(mixedCurrNGNPart, mixedCurrNGNPart.length + mixedCurrKWDPart.length);
        System.arraycopy(mixedCurrKWDPart, 0, combined, mixedCurrNGNPart.length, mixedCurrKWDPart.length);

        assertThrows(UnbalancedEntriesException.class, () -> {
           Transaction.validateEntries(combined);
        });
    }

    @Test
    public void mixedCurrenciesSingleEntryEachThrows() {
        EntryLine[] entries = {
                debit(Money.of("10000000", CurrencyUnitEnum.KWD)),
                credit(Money.of("10000000", CurrencyUnitEnum.NGN)),
        };

        assertThrows(UnbalancedEntriesException.class, () -> {
            Transaction.validateEntries(entries);
        });
    }

    @Test
    public void unbalancedThirdCurrencyThrows() {
        EntryLine[] mixedCurrNGNPart = balancedLongList(3, CurrencyUnitEnum.NGN);
        EntryLine[] mixedCurrUSDPart = balancedLongList(6, CurrencyUnitEnum.USD);
        EntryLine[] mixedCurrKWDPart = longListOffByOneUnitAt(4, CurrencyUnitEnum.KWD, 6);

        EntryLine[] combined = Arrays.copyOf(
                mixedCurrNGNPart,
                mixedCurrNGNPart.length + mixedCurrUSDPart.length + mixedCurrKWDPart.length
        );
        System.arraycopy(mixedCurrUSDPart, 0, combined, mixedCurrNGNPart.length, mixedCurrUSDPart.length);
        System.arraycopy(mixedCurrKWDPart, 0, combined, mixedCurrNGNPart.length + mixedCurrUSDPart.length, mixedCurrKWDPart.length);

        assertThrows(UnbalancedEntriesException.class, () -> {
            Transaction.validateEntries(combined);
        });
    }

    @Test
    public void accountRoundTripThrows() {
        EntryLine[] roundTrippingEntries = {
                EntryLine.debit(
                        AccountId.generate("12345-er453-9io98"),
                        Money.of("10000000", CurrencyUnitEnum.USD)
                ),
                EntryLine.credit(
                        AccountId.generate("12345-er453-9io98"),
                        Money.of("10000000", CurrencyUnitEnum.USD)
                )
        };

        assertThrows(RoundTripException.class, () -> {
            Transaction.validateEntries(roundTrippingEntries);
        });
    }

    @Test
    public void entriesThatBalanceDueToRoundTripThrow() {
        EntryLine[] entries = balancedLongList(9, CurrencyUnitEnum.KWD);
        EntryLine[] roundTrippingEntries = {
                EntryLine.debit(
                        AccountId.generate("12345-er453-9io98"),
                        Money.of("10000000", CurrencyUnitEnum.USD)
                ),
                EntryLine.credit(
                        AccountId.generate("12345-er453-9io98"),
                        Money.of("10000000", CurrencyUnitEnum.USD)
                )
        };

        EntryLine[] combined = Arrays.copyOf(
                entries,
                entries.length + roundTrippingEntries.length
        );
        System.arraycopy(roundTrippingEntries, 0, combined, entries.length, roundTrippingEntries.length);
        assertThrows(RoundTripException.class, () -> {
            Transaction.validateEntries(combined);
        });
    }

    @Test
    public void testImmutability() {
        EntryLine[] entries = balancedLongList(9, CurrencyUnitEnum.KWD);
        Transaction transaction = Transaction.of(
                TransactionReference.of("12345-e4r45-o9ij8"),
                entries,
                "A test transaction"
        );

        entries[0] = debit(Money.of("100000000", CurrencyUnitEnum.KWD));

        List<EntryLine> transactionEntries = transaction.getListOfEntries();
        List<EntryLine> originalEntries = Arrays.stream(entries).toList();

        assertNotEquals(transactionEntries, originalEntries);
    }

    @Test
    public void worksAsHashMapKey() {
        Map<Transaction, String> balances = new HashMap<>();
        TransactionReference ref = TransactionReference.of("123e-e89b-f4f4-242f-ed2f");
        EntryLine[] entries = balancedLongList(5, CurrencyUnitEnum.KWD);
        Transaction stored = Transaction.of(ref, entries, "");
        Transaction lookUp = Transaction.of(ref, entries, "");

        balances.put(stored, "first");

        assertNotSame(stored, lookUp);
        assertEquals("first", balances.get(lookUp));
        assertTrue(balances.containsKey(lookUp));
    }
}
