package com.justin.ledger.ledger;

import com.justin.ledger.money.CurrencyUnitEnum;

import javax.management.StringValueExp;
import java.math.BigDecimal;
import java.util.*;

public final class Transaction {
    private final TransactionReference reference;
    private final List<EntryLine> listOfEntries;
    private final String description;
    private final Map<EntryLine, Long> countMap;

    private Transaction(TransactionReference reference, EntryLine[] listOfEntries, String description) {
        this.reference = reference;
        this.listOfEntries = List.copyOf(Arrays.asList(listOfEntries));
        this.description = description;
        this.countMap = countMapOfEntries();
    }

//    Getters

    public TransactionReference getReference() {
        return reference;
    }

    public List<EntryLine> getListOfEntries() {
        return listOfEntries;
    }

    public String getDescription() {
        return description;
    }

    public static Transaction of(
            TransactionReference reference, EntryLine[] listOfEntries, String description
    ) {
        Objects.requireNonNull(reference, "'reference' cannot be null");
        Objects.requireNonNull(listOfEntries, "'listOfEntries' cannot be null");
        Objects.requireNonNull(description, "'description' cannot be null");

        if (!description.isEmpty() && description.isBlank()) {
            throw new IllegalArgumentException("'description' cannot contain just whitespace");
        }

        if (description.length() > 100) {
            throw new IllegalArgumentException("'description' cannot be more than 100");
        }

        EntryLine[] securedCopies = listOfEntries.clone();
        validateEntries(securedCopies);

        return new Transaction(reference, securedCopies, description);
    }

    @Override
    public boolean equals(Object other) {
        return (
                other == this || (
                        other instanceof Transaction o
                                && reference.equals(o.reference)
                                && description.equals(o.description)
                                && countMap.equals(o.countMap)
                )
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference, description, countMap);
    }

    @Override
    public String toString() {
        return "Reference: %s, Entries: %s, Description: %s".formatted(
                reference, listOfEntries, description
        );
    }

    //        Validate entries
    public static void validateEntries(EntryLine[] listOfEntries) {
        Objects.requireNonNull(listOfEntries, "'listOfEntries' cannot be null");
        int lengthOfEntries = listOfEntries.length;


        if (lengthOfEntries == 0 || lengthOfEntries == 1) {
            throw new IllegalArgumentException("'listOfEntries' length cannot be %s, must be at least 2".formatted(String.valueOf(lengthOfEntries)));
        }

        if (Arrays.stream(listOfEntries).anyMatch(Objects::isNull)) {
            throw new NullPointerException(("No entry can be null"));
        }

        Map<CurrencyUnitEnum, BigDecimal> runningSum = new EnumMap<>(CurrencyUnitEnum.class);
        Map<AccountId, EntryLine> seenEntries = new HashMap<>();

        for (EntryLine entry : listOfEntries) {
            CurrencyUnitEnum currency = entry.getMoney().getCurrency();
            BigDecimal moneyAmount = entry.getMoney().getAmount();
            runningSum.merge(currency, moneyAmount, BigDecimal::add);

//            Check for roundtrip
            if (seenEntries.containsKey(entry.getAccountId())) {
                EntryLine seenEntry = seenEntries.get(entry.getAccountId());
                if (seenEntry.isDebit() != entry.isDebit()) {
                    throw new RoundTripException(entry.getAccountId().toString());
                }
            }
            seenEntries.put(entry.getAccountId(), entry);
        }

        for (Map.Entry<CurrencyUnitEnum, BigDecimal> e : runningSum.entrySet()) {
            if (e.getValue().signum() != 0) {
                throw new UnbalancedEntriesException("Entries do not balance for %s: net %s".formatted(
                        e.getKey(), e.getValue().toPlainString()
                ));
            }
        }
    }

//    ---------PRIVATE HELPERS---------
    private Map<EntryLine, Long> countMapOfEntries() {
        Map<EntryLine, Long> entriesCountMap = new HashMap<>();

        for (EntryLine entry: listOfEntries) {
            entriesCountMap.merge(entry, 1L, Long::sum);
        }

        return entriesCountMap;
    }
}
