package com.justin.ledger.money;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MoneyTest {
    @Test
    public void throwsOnAddingDifferentCurrencies() {
        Money a = Money.of("100.25", CurrencyUnitEnum.NGN);
        Money b = Money.of("250.50", CurrencyUnitEnum.USD);

        assertThrows(IllegalArgumentException.class, () -> {
            a.plus(b);
        });
    }

    @Test
    public void testNGNPrecision() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    Money.of("100.001", CurrencyUnitEnum.NGN);
                }
        );

        Money a = Money.of("-100.120000", CurrencyUnitEnum.NGN);
        assertEquals(a, Money.of("-100.12", CurrencyUnitEnum.NGN));

        Money b = Money.of("100", CurrencyUnitEnum.NGN);
        assertEquals(b, Money.of("100.00", CurrencyUnitEnum.NGN));
    }

    @Test
    public void testJPYPrecision() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    Money.of("100.01", CurrencyUnitEnum.JPY);
                }
        );

        Money a = Money.of("100.000000", CurrencyUnitEnum.JPY);
        assertEquals(a, Money.of("100", CurrencyUnitEnum.JPY));
    }

    @Test
    public void testEqualityAndHashCode() {
        Money a = Money.of("100.2", CurrencyUnitEnum.NGN);
        Money b = Money.of("100.20", CurrencyUnitEnum.NGN);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void addNairaAmounts() {
        Money a = Money.of("100.25", CurrencyUnitEnum.NGN);
        Money b = Money.of("250.50", CurrencyUnitEnum.NGN);
        assertEquals(Money.of("350.75", CurrencyUnitEnum.NGN), a.plus(b));

        Money c = Money.of("100.25", CurrencyUnitEnum.NGN);
        Money d = Money.of("-250.50", CurrencyUnitEnum.NGN);
        assertEquals(Money.of("-150.25", CurrencyUnitEnum.NGN), c.plus(d));
    }

    @Test
    public void subtractYenAmounts() {
        Money a = Money.of("120.00", CurrencyUnitEnum.JPY);
        Money b = Money.of("37.0000", CurrencyUnitEnum.JPY);

        Money c = Money.of("120.00", CurrencyUnitEnum.JPY);
        Money d = Money.of("137.0000", CurrencyUnitEnum.JPY);

        Money e = Money.of("-120.00", CurrencyUnitEnum.JPY);
        Money f = Money.of("-37.0000", CurrencyUnitEnum.JPY);

        Money result1 = a.minus(b);
        Money result2 = c.minus(d);
        Money result3 = e.minus(f);

        assertEquals(Money.of("83", CurrencyUnitEnum.JPY), result1);
        assertEquals(Money.of("-17", CurrencyUnitEnum.JPY), result2);
        assertEquals(Money.of("-83", CurrencyUnitEnum.JPY), result3);
    }

    @Test
    public void subtractDifferentCurrencies() {
        Money naira = Money.of("250.0", CurrencyUnitEnum.NGN);
        Money yen = Money.of("24.0", CurrencyUnitEnum.JPY);

        assertThrows(IllegalArgumentException.class, () -> {
            naira.minus(yen);
        });
    }

    @Test
    public void testNullCases() {
        Money naira = Money.of("120000.100", CurrencyUnitEnum.NGN);
        assertThrows(NullPointerException.class, () -> {
            Money.of((BigDecimal) null, CurrencyUnitEnum.NGN);
        });

        assertThrows(NullPointerException.class, () -> {
            Money.of((String) null, CurrencyUnitEnum.NGN);
        });

        assertThrows(NullPointerException.class, () -> {
            Money.of("2000", null);
        });

        assertThrows(NullPointerException.class, () -> {
            naira.plus(null);
        });

        assertThrows(NullPointerException.class, () -> {
            naira.minus(null);
        });
    }

    @Test
    public void testPlusMinus() {
        Money larger = Money.of("1200000.100", CurrencyUnitEnum.NGN);
        Money smaller = Money.of("50000.0", CurrencyUnitEnum.NGN);

        assertEquals(larger, larger.plus(smaller).minus(smaller));
    }

    @Test
    public void testMalformedStringAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            Money.of("abntu*-", CurrencyUnitEnum.USD);
        });
    }

    //    Test isPositive, isNegative, isZero
    @Test
    public void testIsZero() {
        Money normalZero = Money.of("0", CurrencyUnitEnum.NGN);
        Money decimalZero = Money.of("0.000", CurrencyUnitEnum.NGN);
        Money negativeZero = Money.of("-0.00", CurrencyUnitEnum.NGN);
        Money moreThanZeroNaira = Money.of("0.01", CurrencyUnitEnum.NGN);
        Money moreThanZeroYen = Money.of("2.00", CurrencyUnitEnum.JPY);
        Money lessThanZeroNaira = Money.of("-2.00", CurrencyUnitEnum.NGN);

        assertTrue(normalZero.isZero());
        assertTrue(decimalZero.isZero());
        assertTrue(negativeZero.isZero());
        assertFalse(moreThanZeroNaira.isZero());
        assertFalse(moreThanZeroYen.isZero());
        assertFalse(lessThanZeroNaira.isZero());
        assertEquals(decimalZero, normalZero);
        assertEquals(normalZero, negativeZero);
    }

    @Test
    public void testIsPositive() {
        Money naira = Money.of("0.1100", CurrencyUnitEnum.NGN);
        Money yen = Money.of("1200", CurrencyUnitEnum.JPY);
        Money dollars = Money.of("-250000", CurrencyUnitEnum.USD);
        Money zeroNaira = Money.of("0.00", CurrencyUnitEnum.NGN);

        assertTrue(naira.isPositive());
        assertTrue(yen.isPositive());
        assertFalse(dollars.isPositive());
        assertFalse(zeroNaira.isPositive());
    }

    @Test
    public void testIsNegative() {
        Money naira = Money.of("0.1100", CurrencyUnitEnum.NGN);
        Money yen = Money.of("1200", CurrencyUnitEnum.JPY);
        Money dollars = Money.of("-250000", CurrencyUnitEnum.USD);
        Money zeroNaira = Money.of("0.00", CurrencyUnitEnum.NGN);

        assertFalse(naira.isNegative());
        assertFalse(yen.isNegative());
        assertTrue(dollars.isNegative());
        assertFalse(zeroNaira.isNegative());
    }

    @Test
    public void testPositiveNegativeZeroChecks() {
        Money naira = Money.of("0.1100", CurrencyUnitEnum.NGN);
        Money yen = Money.of("0.00", CurrencyUnitEnum.JPY);
        Money dollar = Money.of("-100000.00", CurrencyUnitEnum.USD);

        boolean[] nairaChecks = {naira.isZero(), naira.isPositive(), naira.isNegative()};
        boolean[] yenChecks = {yen.isZero(), yen.isPositive(), yen.isNegative()};
        boolean[] dollarChecks = {dollar.isZero(), dollar.isPositive(), dollar.isNegative()};

        int countNairaTrue = 0;
        int countYenTrue = 0;
        int countDollarTrue = 0;

        for (boolean result : nairaChecks) {
            if (result) {
                countNairaTrue++;
            }
        }

        for (boolean result : yenChecks) {
            if (result) {
                countYenTrue++;
            }
        }

        for (boolean result : dollarChecks) {
            if (result) {
                countDollarTrue++;
            }
        }

        assertEquals(1, countNairaTrue);
        assertEquals(1, countYenTrue);
        assertEquals(1, countDollarTrue);
    }

    @Test
    public void testNegate() {
        Money dollar = Money.of("1200000", CurrencyUnitEnum.USD);
        Money zeroDollar = Money.of("0.000", CurrencyUnitEnum.USD);
        Money negativeDollar = Money.of("-123430.000", CurrencyUnitEnum.USD);

        assertEquals(dollar.negate(), Money.of("-1200000", CurrencyUnitEnum.USD));
        assertEquals(zeroDollar.negate(), Money.of("0.00", CurrencyUnitEnum.USD));
        assertEquals(negativeDollar.negate(), Money.of("123430.000", CurrencyUnitEnum.USD));
        assertEquals(dollar, Money.of("1200000", CurrencyUnitEnum.USD));
        assertEquals(zeroDollar, Money.of("0.00", CurrencyUnitEnum.USD));
        assertEquals(negativeDollar, Money.of("-123430.00", CurrencyUnitEnum.USD));
    }

    @Test
    public void testAbs() {
        Money dollar = Money.of("1200000", CurrencyUnitEnum.USD);
        Money zeroDollar = Money.of("0.000", CurrencyUnitEnum.USD);
        Money negativeDollar = Money.of("-123430.000", CurrencyUnitEnum.USD);

        assertEquals(dollar.abs(), Money.of("1200000", CurrencyUnitEnum.USD));
        assertEquals(zeroDollar.abs(), Money.of("0.00", CurrencyUnitEnum.USD));
        assertEquals(negativeDollar.abs(), Money.of("123430.000", CurrencyUnitEnum.USD));
        assertEquals(dollar, Money.of("1200000", CurrencyUnitEnum.USD));
        assertEquals(zeroDollar, Money.of("0.00", CurrencyUnitEnum.USD));
        assertEquals(negativeDollar, Money.of("-123430.00", CurrencyUnitEnum.USD));
    }

    @Test
    public void testCompareTo() {
        Money zeroNaira = Money.of("0.00", CurrencyUnitEnum.NGN);
        Money positiveNaira = Money.of("143240.00", CurrencyUnitEnum.NGN);
        Money negativeNaira = Money.of("-1200.00", CurrencyUnitEnum.NGN);

        assertEquals(-1, zeroNaira.compareTo(positiveNaira));
        assertEquals(0, zeroNaira.compareTo(zeroNaira));
        assertEquals(1, zeroNaira.compareTo(negativeNaira));
    }

    @Test
    public void testMin() {
        Money zeroNaira = Money.of("0.00", CurrencyUnitEnum.NGN);
        Money positiveNaira = Money.of("143240.00", CurrencyUnitEnum.NGN);
        Money negativeNaira = Money.of("-1200.00", CurrencyUnitEnum.NGN);

        assertEquals(Money.min(zeroNaira, positiveNaira), zeroNaira);
        assertEquals(Money.min(zeroNaira, negativeNaira), negativeNaira);
        assertEquals(Money.min(positiveNaira, positiveNaira), positiveNaira);
        assertEquals(Money.min(positiveNaira, negativeNaira), negativeNaira);
        assertThrows(NullPointerException.class, () -> {
            Money.min(null, negativeNaira);
        });
        assertThrows(NullPointerException.class, () -> {
            Money.min(negativeNaira, null);
        });
    }

    @Test
    public void testMax() {
        Money zeroNaira = Money.of("0.00", CurrencyUnitEnum.NGN);
        Money positiveNaira = Money.of("143240.00", CurrencyUnitEnum.NGN);
        Money negativeNaira = Money.of("-1200.00", CurrencyUnitEnum.NGN);

        assertEquals(Money.max(zeroNaira, positiveNaira), positiveNaira);
        assertEquals(Money.max(zeroNaira, negativeNaira), zeroNaira);
        assertEquals(Money.max(positiveNaira, positiveNaira), positiveNaira);
        assertEquals(Money.max(positiveNaira, negativeNaira), positiveNaira);
        assertThrows(NullPointerException.class, () -> {
            Money.max(null, negativeNaira);
        });
        assertThrows(NullPointerException.class, () -> {
            Money.max(negativeNaira, null);
        });
    }

    @Test
    public void testTimes() {
        Money money = Money.of("200000", CurrencyUnitEnum.NGN);
        BigDecimal multiplier = new BigDecimal("2");

        assertEquals(Money.of("400000", CurrencyUnitEnum.NGN), money.times(multiplier));
        assertEquals(money, Money.of("200000", CurrencyUnitEnum.NGN));
        assertThrows(NullPointerException.class, () -> {
            money.times(null);
        });
    }

    @Test
    public void testDivide() {
        Money money = Money.of("200000", CurrencyUnitEnum.USD);
        BigDecimal quotient = new BigDecimal("2");

        assertEquals(Money.of("100000", CurrencyUnitEnum.USD), money.divide(quotient));
        assertEquals(money, Money.of("200000", CurrencyUnitEnum.USD));
        assertThrows(NullPointerException.class, () -> {
            money.divide(null);
        });
    }

    //    Percentage
    @Test
    public void testPercentage() {
        Money money = Money.of("200000", CurrencyUnitEnum.USD);
        BigDecimal rate = new BigDecimal("0.75");

        assertEquals(Money.of("1500", CurrencyUnitEnum.USD), money.percentage(rate));
        assertEquals(Money.of("200000", CurrencyUnitEnum.USD), money);
        assertThrows(NullPointerException.class, () -> {
            money.percentage(null);
        });
    }

    @Test
    public void testPercentageWithDifferentRoundingModes() {
        Money money = Money.of("100000.10", CurrencyUnitEnum.USD);
        Money money2 = Money.of("100000.11", CurrencyUnitEnum.USD);
        BigDecimal rate = new BigDecimal("5");

        Money halfUpRounding = money.percentage(rate, RoundingMode.HALF_UP);
        Money halfEvenRounding = money.percentage(rate, RoundingMode.HALF_EVEN);

        Money halfUpRounding2 = money2.percentage(rate, RoundingMode.HALF_UP);
        Money halfEvenRounding2 = money2.percentage(rate, RoundingMode.HALF_EVEN);

        assertNotEquals(halfEvenRounding, halfUpRounding);
        assertEquals(halfUpRounding2, halfEvenRounding2);
    }

    //    Allocate
    private static Money sum(Money[] parts) {
        Money total = parts[0];
        for (int i = 1; i < parts.length; i++) {
            total = total.plus(parts[i]);
        }
        return total;
    }

    private static Money sum(List<Money> parts) {
        Money total = parts.get(0);
        for (int i = 1; i < parts.size(); i++) {
            total = total.plus(parts.get(i));
        }
        return total;
    }

    @Test
    public void testAllocateEqualSplitNGN() {
        Money naira = Money.of("100", CurrencyUnitEnum.NGN);
        Money[] expected = {
                Money.of("33.34", CurrencyUnitEnum.NGN),
                Money.of("33.33", CurrencyUnitEnum.NGN),
                Money.of("33.33", CurrencyUnitEnum.NGN)
        };

        assertEquals(List.of(expected), naira.allocate(1, 1, 1));
    }

    @Test
    public void testAllocateEqualSplitNGNBigInt() {
        Money naira = Money.of("100000000000000000", CurrencyUnitEnum.NGN);
        Money[] expected = {
                Money.of("33333333333333333.34", CurrencyUnitEnum.NGN),
                Money.of("33333333333333333.33", CurrencyUnitEnum.NGN),
                Money.of("33333333333333333.33", CurrencyUnitEnum.NGN)
        };

        assertEquals(List.of(expected), naira.allocate(1, 1, 1));
    }

    @Test
    public void testAllocateEqualSplitNGNSumsToOriginal() {
        Money naira = Money.of("100", CurrencyUnitEnum.NGN);

        assertEquals(naira, sum(naira.allocate(1, 1, 1)));
    }

    @Test
    public void testAllocateRatioSplitNGN() {
        Money naira = Money.of("0.05", CurrencyUnitEnum.NGN);
        Money[] expected = {
                Money.of("0.04", CurrencyUnitEnum.NGN),
                Money.of("0.01", CurrencyUnitEnum.NGN),
                Money.of("0.00", CurrencyUnitEnum.NGN)
        };

        assertEquals(List.of(expected), naira.allocate(70, 20, 10));
    }

    @Test
    public void testAllocateRatioSplitNGNSumsToOriginal() {
        Money naira = Money.of("0.05", CurrencyUnitEnum.NGN);

        assertEquals(naira, sum(naira.allocate(70, 20, 10)));
    }

    @Test
    public void testAllocateEqualSplitJPY() {
        Money yen = Money.of("100", CurrencyUnitEnum.JPY);
        Money[] expected = {
                Money.of("34", CurrencyUnitEnum.JPY),
                Money.of("33", CurrencyUnitEnum.JPY),
                Money.of("33", CurrencyUnitEnum.JPY)
        };

        assertEquals(List.of(expected), yen.allocate(1, 1, 1));
    }

    @Test
    public void testAllocateEqualSplitJPYSumsToOriginal() {
        Money yen = Money.of("100", CurrencyUnitEnum.JPY);

        assertEquals(yen, sum(yen.allocate(1, 1, 1)));
    }

    @Test
    public void testAllocateEquivalentRatiosGiveSameResult() {
        Money yen = Money.of("100", CurrencyUnitEnum.JPY);

        assertEquals(yen.allocate(1, 1, 1), yen.allocate(25, 25, 25));
    }

    @Test
    public void testAllocateDoesNotMutateOriginal() {
        Money naira = Money.of("100", CurrencyUnitEnum.NGN);
        naira.allocate(1, 1, 1);

        assertEquals(Money.of("100.00", CurrencyUnitEnum.NGN), naira);
    }

    @Test
    public void testAllocateNullRatios() {
        Money yen = Money.of("100", CurrencyUnitEnum.JPY);

        assertThrows(NullPointerException.class, () -> {
            yen.allocate((int[]) null);
        });
    }

    @Test
    public void testAllocateWithZeroInRatios() {
        Money yen = Money.of("100", CurrencyUnitEnum.JPY);

        Money[] yenResult = {
                Money.of("50", CurrencyUnitEnum.JPY),
                Money.of("0", CurrencyUnitEnum.JPY),
                Money.of("50", CurrencyUnitEnum.JPY)
        };

        assertEquals(List.of(yenResult), yen.allocate(1, 0, 1));
    }

    @Test
    public void testAllocateNonPositiveRatios() {
        Money yen = Money.of("100", CurrencyUnitEnum.JPY);

        assertThrows(IllegalArgumentException.class, () -> {
            yen.allocate(1, -1, 1);
        });
    }
}