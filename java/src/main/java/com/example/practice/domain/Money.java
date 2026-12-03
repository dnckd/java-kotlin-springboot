package com.example.practice.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public class Money {
    private final long amount;

    // construct
    public Money(long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("금액은 음수일 수 없습니다.");
        }

        this.amount = amount;
    }

    public long amount() {
        return amount;
    }

    public Money plus(Money otherAmount) {
        return new Money(amount + otherAmount.amount());
    }

    public Money times(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("음수를 곱할 수 없습니다.");
        }

        return new Money(amount * quantity);
    }

    @Override
    public String toString() {
        String formattedPrice = NumberFormat.getNumberInstance(Locale.KOREA).format(amount);

        return formattedPrice + "원";
    }

    public Money plusVat() {
        BigDecimal bigDecimalPrice = BigDecimal.valueOf(amount);
        BigDecimal vatRate = new BigDecimal("1.1");
        BigDecimal totalPrice = bigDecimalPrice.multiply(vatRate);
        BigDecimal downPrice = totalPrice.setScale(0, RoundingMode.DOWN);

        return new Money(downPrice.longValueExact());
    }

    public Money discountByPercent(int discountRate) {
        if (discountRate < 0) {
            throw new IllegalArgumentException("할인율은 음수일 수 없습니다.");
        }

        if (discountRate > 100) {
            throw new IllegalArgumentException("할인율은 100%를 넘을 수 없습니다.");
        }

        Money calculatedPrice = new Money(amount * (100 - discountRate) / 100);
        return calculatedPrice;
    }
}
