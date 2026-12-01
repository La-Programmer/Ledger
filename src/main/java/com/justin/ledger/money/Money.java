package com.justin.ledger.money;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.*;

public final class Money implements Comparable<Money> {
    private final BigDecimal amount;
    private final CurrencyUnitEnum currencyUnit;

    private Money(BigDecimal amount, CurrencyUnitEnum currencyUnit) {
        this.amount = amount;
        this.currencyUnit = currencyUnit;
    }

    //    No setters: Money is immutable
    public BigDecimal getAmount() {
        return this.amount;
    }

    public CurrencyUnitEnum getCurrency() {
        return this.currencyUnit;
    }

    //    Custom static factory method
    public static Money of(BigDecimal amount, CurrencyUnitEnum currencyUnit) {
        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(currencyUnit, "Currency cannot be null");

        try {
            amount = amount.setScale(currencyUnit.getScale(), RoundingMode.UNNECESSARY);
            return new Money(amount, currencyUnit);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Precision '%d' does not match currency scale '%d'.".formatted(amount.scale(), currencyUnit.getScale()), e);
        }
    }

    public static Money of(String strAmount, CurrencyUnitEnum currencyUnit) {
        Objects.requireNonNull(strAmount, "Amount cannot be null");
        BigDecimal parsed;
        try {
            parsed = new BigDecimal(strAmount);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'%s' is not a valid number".formatted(strAmount), e);
        }
        return of(parsed, currencyUnit);
    }

    public boolean isZero()     { return amount.signum() == 0; }
    public boolean isPositive() { return amount.signum() > 0; }
    public boolean isNegative() { return amount.signum() < 0; }

    // scale is preserved by add/subtract/negate, so the private constructor is safe here
    public Money plus(Money other)  { checkCurrencyMatch(other); return new Money(amount.add(other.amount), currencyUnit); }
    public Money minus(Money other) { checkCurrencyMatch(other); return new Money(amount.subtract(other.amount), currencyUnit); }
    public Money negate()           { return new Money(amount.negate(), currencyUnit); }
    public Money abs()              { return isNegative() ? negate() : this; }

    public int compareTo(Money other) {
        checkCurrencyMatch(other);
        return amount.compareTo(other.amount);
    }

    public static Money min(Money a, Money b) { minAndMaxNullCheck(a, b); return a.compareTo(b) <= 0 ? a : b; }
    public static Money max(Money a, Money b) { minAndMaxNullCheck(a, b); return a.compareTo(b) >= 0 ? a : b; }

    @Override
    public boolean equals(Object o) {                  // pattern-matching instanceof needs Java 16+
        return o == this || (o instanceof Money m && amount.equals(m.amount) && currencyUnit == m.currencyUnit);
    }

    @Override
    public int hashCode() {
        return 31 * amount.hashCode() + currencyUnit.hashCode();
    }

    @Override
    public String toString() {
        return "%s %s".formatted(currencyUnit, String.valueOf(amount));
    }

    public Money times(BigDecimal multiplier) {
        return times(multiplier, RoundingMode.HALF_EVEN);
    }

    public Money times(BigDecimal multiplier, RoundingMode roundingMode) {
        Objects.requireNonNull(multiplier, "'multiplier' cannot be null");
        Objects.requireNonNull(roundingMode, "'roundingMode' cannot be null");

        BigDecimal result = amount.multiply(multiplier).setScale(currencyUnit.getScale(), roundingMode);

        return new Money(result, this.currencyUnit);
    }

    public Money divide(BigDecimal quotient) {
        return divide(quotient, RoundingMode.HALF_EVEN);
    }

    public Money divide(BigDecimal quotient, RoundingMode roundingMode) {
        Objects.requireNonNull(quotient, "'quotient' cannot be null");
        Objects.requireNonNull(roundingMode, "'roundingMode' cannot be null");

        BigDecimal result = amount.divide(quotient, roundingMode).setScale(currencyUnit.getScale(), roundingMode);

        return new Money(result, this.currencyUnit);
    }

    public Money percentage(BigDecimal rate) {
        return percentage(rate, RoundingMode.HALF_EVEN);
    }

    public Money percentage(BigDecimal rate, RoundingMode roundingMode) {
        Objects.requireNonNull(rate, "'rate' argument cannot be null");
        Objects.requireNonNull(roundingMode, "'roundingMode' argument cannot be null");

        BigDecimal result = amount
                .multiply(rate.movePointLeft(2))
                .setScale(currencyUnit.getScale(), roundingMode);

        return Money.of(result, currencyUnit);
    }

    public List<Money> allocate(int... ratios) {
        Objects.requireNonNull(ratios, "'ratios' argument cannot be null");

        long weightSum = 0;
        for (int w : ratios) {
            if (w < 0) throw new IllegalArgumentException("All ratio arguments must be non-negative");
            weightSum += w;
        }
        if (weightSum == 0) throw new IllegalArgumentException("Sum of ratios cannot be zero");

        // amount's scale always equals the currency scale, so unscaledValue() is in minor units
        BigInteger total = amount.unscaledValue().abs();
        boolean negative = amount.signum() < 0;
        int scale = currencyUnit.getScale();
        Money[] result = new Money[ratios.length];

        if (total.bitLength() <= 63 && total.longValue() <= Long.MAX_VALUE / weightSum) {
            long[] units = allocateUnits(total.longValue(), ratios, weightSum);   // fast path
            for (int i = 0; i < units.length; i++) {
                result[i] = new Money(BigDecimal.valueOf(negative ? -units[i] : units[i], scale), currencyUnit);
            }
        } else {
            BigInteger[] units = allocateUnits(total, ratios, weightSum);         // overflow fallback
            for (int i = 0; i < units.length; i++) {
                result[i] = new Money(new BigDecimal(negative ? units[i].negate() : units[i], scale), currencyUnit);
            }
        }
        return Collections.unmodifiableList(Arrays.asList(result));               // zero-copy wrap
    }

    //    ---------------PRIVATE HELPERS---------------
    private static long[] allocateUnits(long total, int[] ratios, long weightSum) {
        int n = ratios.length;
        long[] parts = new long[n];
        long[] remainders = new long[n];
        long allocated = 0;

        for (int i = 0; i < n; i++) {
            long product = total * ratios[i];            // overflow excluded by the caller's guard
            parts[i] = product / weightSum;
            remainders[i] = product % weightSum;
            allocated += parts[i];
        }

        int leftover = (int) (total - allocated);        // always < n
        if (leftover > 0) {
            Integer[] order = rankByRemainder(remainders);
            for (int k = 0; k < leftover; k++) parts[order[k]]++;
        }
        return parts;
    }

    private static BigInteger[] allocateUnits(BigInteger total, int[] ratios, long weightSum) {
        int n = ratios.length;
        BigInteger divisor = BigInteger.valueOf(weightSum);
        BigInteger[] parts = new BigInteger[n];
        long[] remainders = new long[n];
        BigInteger allocated = BigInteger.ZERO;

        for (int i = 0; i < n; i++) {
            BigInteger[] qr = total.multiply(BigInteger.valueOf(ratios[i])).divideAndRemainder(divisor);
            parts[i] = qr[0];
            remainders[i] = qr[1].longValue();           // < weightSum, so it fits in a long
            allocated = allocated.add(qr[0]);
        }

        int leftover = total.subtract(allocated).intValueExact();
        if (leftover > 0) {
            Integer[] order = rankByRemainder(remainders);
            for (int k = 0; k < leftover; k++) parts[order[k]] = parts[order[k]].add(BigInteger.ONE);
        }
        return parts;
    }

    private static Integer[] rankByRemainder(long[] remainders) {
        Integer[] order = new Integer[remainders.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Long.compare(remainders[b], remainders[a]));   // stable
        return order;
    }

    private void checkCurrencyMatch(Money money) {
        Objects.requireNonNull(money, "'money' argument cannot be null");

        if (this.currencyUnit != money.currencyUnit) {
            throw new IllegalArgumentException("Two different currencies %s & %s cannot be operated on.".formatted(this.currencyUnit, money.currencyUnit));
        }
    }

    private static void minAndMaxNullCheck(Money money1, Money money2) {
        Objects.requireNonNull(money1, "'money1' cannot be null");
        Objects.requireNonNull(money2, "'money2' cannot be null");
    }
}

