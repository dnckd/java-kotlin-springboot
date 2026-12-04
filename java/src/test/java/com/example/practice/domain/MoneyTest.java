package com.example.practice.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

// 1회 과제 테스트: 금액을 다루는 값 객체 Money (과제 설명: docs/days/01-task.md)
// Money 클래스를 아직 만들지 않았다면 컴파일 에러가 나는 것이 정상이다.
class MoneyTest {

    @Test
    void 금액을_만들면_그_금액을_돌려준다() {
        Money money = new Money(1_000);

        assertEquals(1_000L, money.amount());
    }

    @Test
    void 금액이_0원이어도_만들_수_있다() {
        Money money = new Money(0);

        assertEquals(0L, money.amount());
    }

    @Test
    void 음수_금액은_만들_수_없다() {
        assertThrows(IllegalArgumentException.class, () -> new Money(-1));
    }

    @Test
    void 두_금액을_더하면_합한_금액이_된다() {
        Money price = new Money(1_000);
        Money shippingFee = new Money(2_500);

        Money total = price.plus(shippingFee);

        assertEquals(3_500L, total.amount());
    }

    @Test
    void 금액에_수량을_곱하면_곱한_금액이_된다() {
        Money price = new Money(1_500);

        Money total = price.times(3);

        assertEquals(4_500L, total.amount());
    }

    @Test
    void 수량이_0이면_0원이_된다() {
        Money price = new Money(1_500);

        Money total = price.times(0);

        assertEquals(0L, total.amount());
    }

    @Test
    void 수량이_음수면_곱할_수_없다() {
        Money price = new Money(1_500);

        assertThrows(IllegalArgumentException.class, () -> price.times(-2));
    }

    @Test
    void 금액이_0원이어도_음수_수량은_곱할_수_없다() {
        Money zero = new Money(0);

        assertThrows(IllegalArgumentException.class, () -> zero.times(-1));
    }

    @Test
    void 더해도_원래_금액들은_바뀌지_않는다() {
        Money price = new Money(1_000);
        Money shippingFee = new Money(2_500);

        price.plus(shippingFee);

        assertEquals(1_000L, price.amount());
        assertEquals(2_500L, shippingFee.amount());
    }

    @Test
    void 곱해도_원래_금액은_바뀌지_않는다() {
        Money price = new Money(1_000);

        price.times(5);

        assertEquals(1_000L, price.amount());
    }

    @Test
    void 금액이_int_범위를_넘어도_계산할_수_있다() {
        Money big = new Money(3_000_000_000L);

        assertEquals(3_000_000_000L, big.amount());
        assertEquals(6_000_000_000L, big.times(2).amount());
        assertEquals(4_000_000_000L, new Money(2_000_000_000).plus(new Money(2_000_000_000)).amount());
    }

    @Test
    void 세_자리마다_쉼표를_찍고_원을_붙인_문자열로_보여준다() {
        assertEquals("0원", new Money(0).toString());
        assertEquals("999원", new Money(999).toString());
        assertEquals("1,000원", new Money(1_000).toString());
        assertEquals("1,234,567원", new Money(1_234_567).toString());
    }

    // 직접 만든 테스트는 이 아래에 추가한다.

    // 금액 입력 시 vat 포함 금액 반환
    @Test
    void vat는_별도입니다_고객님() {
        Money price = new Money(10000);

        assertEquals(11000L, price.plusVat().amount());
    }

    @Test
    void 부가세를_더할_때_원_미만은_버린다() {
        assertEquals(16L, new Money(15).plusVat().amount()); // 16.5원 → 16원
        assertEquals(20L, new Money(19).plusVat().amount()); // 20.9원 → 20원
    }

    @Test
    void 할인할_때도_원_미만은_버린다() {
        assertEquals(10L, new Money(15).discountByPercent(30).amount()); // 10.5원 → 10원
        assertEquals(12L, new Money(18).discountByPercent(30).amount()); // 12.6원 → 12원
    }

    @Test
    void 할인율이_30퍼센트면_700원은_490원이_된다() {
        Money price = new Money(700);
        Money discounted = price.discountByPercent(30);

        assertEquals(490L, discounted.amount());
    }

    @Test
    void 할인율은_100퍼센트를_넘을_수_없다() {
        Money price = new Money(0);

        assertThrows(IllegalArgumentException.class, () -> price.discountByPercent(150));
    }

    @Test
    void 금액이_long_범위를_넘게_곱하면_예외가_난다() {
        Money price = new Money(Long.MAX_VALUE);

        assertThrows(ArithmeticException.class, () -> price.times(3));
    }

    @Test
    void long_범위를_넘게_더하면_예외가_난다() {
        Money maxValue = new Money(Long.MAX_VALUE);
        Money one = new Money(1);

        assertThrows(ArithmeticException.class, () -> maxValue.plus(one));
    }

    @Test
    void long_최댓값을_30퍼센트_할인해도_정확한_금액이_나온다() {
        Money maxValue = new Money(Long.MAX_VALUE);
        Money discounted = maxValue.discountByPercent(30);

        assertEquals(6_456_360_425_798_343_064L, discounted.amount());
    }
}
