package com.justin.ledger.ledger;

public class RoundTripException extends IllegalArgumentException {
    public RoundTripException(String accountId) {
        super(
                "Round tripping on account %s detected".formatted(accountId)
        );
    }
}
