package com.example.practice.domain;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class Money {
    private final long price;

    // construct
    public Money(long inputMoney) {
        if (inputMoney < 0) {
            throw new IllegalArgumentException("금액은 음수일 수 없습니다.");
        }

        this.price = inputMoney;
    }

    public long amount() {
        return price;
    }

    public Money plus(Money otherPrice) {
        return new Money(price + otherPrice.amount());
    }

    public Money times(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("음수를 곱할 수 없습니다.");
        }

        return new Money(price * quantity);
    }

    @Override
    public String toString() {
        String formattedPrice = NumberFormat.getNumberInstance(Locale.KOREA).format(price);

        return formattedPrice + "원";
    }

    public Money excludeVat() {
        BigDecimal bigDecimalPrice = BigDecimal.valueOf(price);
        BigDecimal rate = new BigDecimal("1.1");
        BigDecimal totalPrice = bigDecimalPrice.multiply(rate);

        return new Money(totalPrice.longValueExact());
    }

    public Money discountByPercent(int discountRate) {
        if (discountRate < 0) {
            throw new IllegalArgumentException("할인율은 음수일 수 없습니다.");
        }

        Money calculratedPrice = new Money(price * (100 - discountRate) / 100);
        return calculratedPrice;
    }
}
