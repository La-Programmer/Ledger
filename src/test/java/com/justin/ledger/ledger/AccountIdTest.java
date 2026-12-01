package com.justin.ledger.ledger;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

public class AccountIdTest {
    @Test
    public void accountIdCreationAlwaysPassesValidation() {
        for (int count = 0; count < 10; count++) {
            assertDoesNotThrow(() -> {
                AccountId.generate();
            });
        }
    }

    @Test
    public void accountIdCreationNeverCollides() {
        for (int count = 0; count < 10; count++) {
            AccountId first = AccountId.generate();
            AccountId second = AccountId.generate();

            assertNotEquals(first, second);
            assertNotEquals(first.hashCode(), second.hashCode());
        }
    }

//    Good inputs pass validation
    @Test
    public void goodInputsPassValidation() {
        UUID fixed = new UUID(1L, 2L);
        UUID fixed2 = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        assertDoesNotThrow(() -> {
            AccountId.generate(() -> fixed);
        });
        assertDoesNotThrow(() -> {
            AccountId.generate(() -> fixed2);
        });
    }
//    Bad inputs fail validation
    @Test
    public void badInputsFailValidation() {
        assertThrows(IllegalArgumentException.class, () -> {
            AccountId.generate("121dde2");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            AccountId.generate("123e-e89b");
        });
        assertThrows(NullPointerException.class, () -> {
            AccountId.generate((Supplier<UUID>) null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            AccountId.generate(" 123e-e89bf4f4242fed2f ");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            AccountId.generate("123e-e89b 3432-df2ef -2f2f -  ");
        });
    }
//    Different inputs create different results
    @Test
    public void differentInputsCreateDifferentResults() {
        for (int count = 0; count < 10; count++) {
            AccountId first = AccountId.generate("123e-e89bf4f4242fed2f");
            AccountId second = AccountId.generate("123e-e89b-f4f4-242f-ed2f");

            assertNotEquals(first, second);
            assertNotEquals(first.hashCode(), second.hashCode());
        }
    }

    @Test
    public void worksAsHashMapKey() {
        Map<AccountId, String> balances = new HashMap<>();
        AccountId stored = AccountId.generate("123e-e89b-f4f4-242f-ed2f");
        AccountId lookUp = AccountId.generate("123e-e89b-f4f4-242f-ed2f");

        balances.put(stored, "first");

        assertNotSame(stored, lookUp);
        assertEquals("first", balances.get(lookUp));
        assertTrue(balances.containsKey(lookUp));
    }
}
