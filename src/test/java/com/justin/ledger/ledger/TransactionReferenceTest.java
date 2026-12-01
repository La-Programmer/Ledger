package com.justin.ledger.ledger;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


public class TransactionReferenceTest {
    @Test
    public void goodInputPassesValidation() {
        for (int count = 0; count < 10; count++) {
            assertDoesNotThrow(() -> {
                TransactionReference.of(UUID.randomUUID().toString());
            });
        }
    }

    @Test
    public void badInputsFailValidation() {
        assertThrows(IllegalArgumentException.class, () -> {
            TransactionReference.of("12edr4f");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            TransactionReference.of("12edr4f12edr4f12edr4f12edr4f12edr4f12edr4f12edr4f12edr4f");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            TransactionReference.of("");
        });
        assertThrows(NullPointerException.class, () -> {
            TransactionReference.of(null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            TransactionReference.of("        ");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            TransactionReference.of("    12edr4f12edr4f12edr4f12ed    ");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            TransactionReference.of("12ed r4f 12e d r4f12edr4f12ed    ");
        });
    }

    @Test
    public void sameInputsCreateSameResults() {
        TransactionReference first = TransactionReference.of("12edr4f12edr4f12edr4f12edr");
        TransactionReference second = TransactionReference.of("12edr4f12edr4f12edr4f12edr");

        assertTrue(first.equals(second));
    }

    @Test
    public void differentInputsCreateDifferentResults() {
        TransactionReference first = TransactionReference.of("12edr4f12edr4f12edr4f12edr");
        TransactionReference second = TransactionReference.of("d2f324fff3rr3rg4rr4f12edr");

        assertFalse(first.equals(second));
    }

    @Test
    public void sameInputsReturnSameHashCodes() {
        TransactionReference first = TransactionReference.of("12edr4f12edr4f12edr4f12edr");
        TransactionReference second = TransactionReference.of("12edr4f12edr4f12edr4f12edr");

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void differentInputsReturnDifferentHashCodes() {
        TransactionReference first = TransactionReference.of("12edr4f12edr4f12edr4f12edr");
        TransactionReference second = TransactionReference.of("ce244f12edr4f12edr4f12edr");

        assertNotEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void worksAsHashMapKey() {
        Map<TransactionReference, String> balances = new HashMap<>();
        TransactionReference stored = TransactionReference.of("123e-e89b-f4f4-242f-ed2f");
        TransactionReference lookUp = TransactionReference.of("123e-e89b-f4f4-242f-ed2f");

        balances.put(stored, "first");

        assertNotSame(stored, lookUp);
        assertEquals("first", balances.get(lookUp));
        assertTrue(balances.containsKey(lookUp));
    }
}
