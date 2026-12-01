package com.justin.ledger.money;

public enum CurrencyUnitEnum {
    NGN("Nigerian Naira", 2),
    USD("United States Dollar", 2),
    GBP("Great Britain Pound", 2),
    JPY("Japanese Yen", 0),
    KWD("Kuwaiti Dinar", 3);

    private final String description;
    private final int scale;

    private CurrencyUnitEnum(String description, int scale) {
        this.description = description;
        this.scale = scale;
    }

    public String getDescription() {
        return this.description;
    }
    public int getScale() {
        return this.scale;
    }
}
