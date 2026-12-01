package com.justin.ledger.ledger;

import com.justin.ledger.money.Money;

import java.util.Objects;

public class EntryLine {
    private final AccountId accountId;
    private final Money money;

    private EntryLine(AccountId accountId, Money money) {
        this.accountId = accountId;
        this.money = money;
    }

    public Money getMoney() {
        return money;
    }

    public AccountId getAccountId() {
        return accountId;
    }

    public static EntryLine debit(AccountId accountId, Money money) {
        LedgerUtils.validateInputForEntry(accountId, money);
        return new EntryLine(accountId, money);
    }

    public static EntryLine credit(AccountId accountId, Money money) {
        LedgerUtils.validateInputForEntry(accountId, money);

        return new EntryLine(accountId, money.negate());
    }

    public boolean isDebit() {
        return this.money.isPositive();
    }

    public boolean isCredit() {
        return this.money.isNegative();
    }

    @Override
    public boolean equals(Object o) {
        return o == this || (o instanceof EntryLine m && money.equals(m.money) && Objects.equals(accountId, m.accountId));
    }

    @Override
    public int hashCode() {
        return 31 * money.hashCode() + accountId.hashCode();
    }

    @Override
    public String toString() {
        EntryTypeEnum direction = isDebit() ? EntryTypeEnum.DEBIT : EntryTypeEnum.CREDIT;
        return "%s %s %s".formatted(accountId, direction, money.toString());
    }
}
