package com.justin.ledger.ledger;

import com.justin.ledger.money.Money;

import java.util.Objects;

public class LedgerUtils {
    public static void validateId(String value, int minLength, int maxLength) {
        Objects.requireNonNull(value, "'value' cannot be null");
        int valLength = value.length();
        if (value.isBlank()) {
            throw new IllegalArgumentException("'value' cannot be blank");
        }
        if (valLength < minLength) {
            throw new IllegalArgumentException("'value' is too short");
        } else if (valLength > maxLength) {
            throw new IllegalArgumentException("'value' is too long");
        }

        if (value.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("'value' cannot contain whitespace");
        }
    }

    public static void validateInputForEntry(AccountId accountId, Money money) {
        Objects.requireNonNull(accountId, "'accountId' cannot be null");
        Objects.requireNonNull(money, "'money' cannot be null");

        if (money.isZero()) {
            throw new IllegalArgumentException("An entry with money amount=0 cannot be created");
        } else if(money.isNegative()) {
            throw new IllegalArgumentException("Entries only accept positive money values");
        }
    }
}
