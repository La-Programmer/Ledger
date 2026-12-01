package com.justin.ledger.ledger;

public class UnbalancedEntriesException extends IllegalArgumentException {
    public UnbalancedEntriesException(String message) {
        super(message);
    }
}
