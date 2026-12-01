package com.justin.ledger.ledger;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

public final class AccountId {
    public static final int MIN_LENGTH = 10;
    public static final int MAX_LENGTH = 36;

    private final String value;

    private AccountId(String value) {
        this.value = value;
    }

    public static AccountId of(String value) {
        LedgerUtils.validateId(value, MIN_LENGTH, MAX_LENGTH);

        return new AccountId(value);
    }

    public static AccountId generate() {
        return generate(UUID::randomUUID);
    }

    public static AccountId generate(Supplier<UUID> source) {
        String value = source.get().toString();
        return of(value);
    }

    public static AccountId generate(String value) {
        return of(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return (o == this || (o instanceof AccountId other && value.equals(other.value)));
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return "AccountId [%s]".formatted(value);
    }
}
