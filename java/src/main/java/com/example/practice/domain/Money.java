package com.example.practice.domain;

import java.text.NumberFormat;
import java.util.Locale;

public class Money {
    private final long money;

    // construct
    public Money(long inputMoney) {
        if (inputMoney < 0) {
            throw new IllegalArgumentException("금액은 음수일 수 없습니다.");
        }

        this.money = inputMoney;
    }

    public long amount() {
        return money;
    }

    public Money plus(Money shippingFee) {
        return new Money(money + shippingFee.amount());
    }

    public Money times(int i) {
        if (i < 0) {
            throw new IllegalArgumentException("음수를 곱할 수 없습니다.");
        }

        return new Money(money * i);
    }

    @Override
    public String toString() {
        String formattedMoney = NumberFormat.getNumberInstance(Locale.KOREA).format(money);

        return formattedMoney + "원";
    }

    public long vat() {
        return (long) (money * 1.1);
    }
}
