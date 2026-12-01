package com.justin.ledger.ledger;

import java.util.Objects;

public final class TransactionReference {
    public static final int MIN_LENGTH = 10;
    public static final int MAX_LENGTH = 36;

    private final String reference;

    private TransactionReference(String reference) {
        this.reference = reference;
    }

    public static TransactionReference of(String reference) {
        LedgerUtils.validateId(reference, MIN_LENGTH, MAX_LENGTH);
        return new TransactionReference(reference);
    }

    public String getReference() {
        return this.reference;
    }

    @Override
    public boolean equals(Object o) {
        return (o == this || o instanceof  TransactionReference other && this.reference.equals(other.reference));
    }

    @Override
    public int hashCode() {
        return this.reference.hashCode();
    }

    @Override
    public String toString() {
        return "TXNREF%s".formatted(reference);
    }
}
