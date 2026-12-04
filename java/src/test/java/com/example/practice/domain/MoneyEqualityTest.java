package com.example.practice.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

// 2회 과제 테스트: 금액이 같으면 같은 Money로 보기 (과제 설명: docs/days/02-task.md)
// Money가 equals와 hashCode를 갖추기 전에는 이 파일의 테스트가 대부분 실패하는 것이 정상이다.
class MoneyEqualityTest {

    @Test
    void 금액이_같으면_같은_Money다() {
        assertEquals(new Money(1_000), new Money(1_000));
    }

    @Test
    void 금액이_다르면_다른_Money다() {
        assertNotEquals(new Money(1_000), new Money(1_001));
    }

    @Test
    void 금액이_같으면_hashCode도_같다() {
        assertEquals(new Money(1_000).hashCode(), new Money(1_000).hashCode());
    }

    @Test
    void 계산한_결과도_금액이_같으면_같은_Money다() {
        Money price = new Money(1_000);

        assertEquals(new Money(1_500), price.plus(new Money(500)));
        assertEquals(new Money(3_000), price.times(3));
    }

    @Test
    void 금액이_같은_Money는_HashSet에_하나만_들어간다() {
        Set<Money> amounts = new HashSet<>(List.of(new Money(1_000), new Money(1_000), new Money(2_000)));

        assertEquals(2, amounts.size());
    }
}
