package com.example.practice.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

// 2회 과제 테스트: 상품 Product (과제 설명: docs/days/02-task.md)
// Product 클래스를 아직 만들지 않았다면 컴파일 에러가 나는 것이 정상이다.
class ProductTest {

    private static final Money PRICE = new Money(30_000);

    @Test
    void 상품을_만들면_id와_이름과_가격을_돌려준다() {
        Product keyboard = new Product(1L, "키보드", new Money(30_000));

        assertEquals(1L, keyboard.getId());
        assertEquals("키보드", keyboard.getName());
        assertEquals(new Money(30_000), keyboard.getPrice());
    }

    @Test
    void 상품_id가_0_이하면_만들_수_없다() {
        assertThrows(IllegalArgumentException.class, () -> new Product(0L, "키보드", PRICE));
        assertThrows(IllegalArgumentException.class, () -> new Product(-1L, "키보드", PRICE));
    }

    @Test
    void 상품_이름이_없거나_공백뿐이면_만들_수_없다() {
        assertThrows(IllegalArgumentException.class, () -> new Product(1L, null, PRICE));
        assertThrows(IllegalArgumentException.class, () -> new Product(1L, "", PRICE));
        assertThrows(IllegalArgumentException.class, () -> new Product(1L, "   ", PRICE));
    }

    @Test
    void 상품_이름은_100자까지_쓸_수_있다() {
        String name = "가".repeat(100);

        Product product = new Product(1L, name, PRICE);

        assertEquals(name, product.getName());
    }

    @Test
    void 상품_이름이_100자를_넘으면_만들_수_없다() {
        String name = "가".repeat(101);

        assertThrows(IllegalArgumentException.class, () -> new Product(1L, name, PRICE));
    }

    @Test
    void 가격이_없으면_상품을_만들_수_없다() {
        assertThrows(IllegalArgumentException.class, () -> new Product(1L, "키보드", null));
    }

    @Test
    void id가_같으면_이름과_가격이_달라도_같은_상품이다() {
        Product before = new Product(1L, "키보드", new Money(30_000));
        Product after = new Product(1L, "무선 키보드", new Money(25_000));

        assertEquals(before, after);
    }

    @Test
    void 같은_상품이면_hashCode도_같다() {
        Product before = new Product(1L, "키보드", new Money(30_000));
        Product after = new Product(1L, "무선 키보드", new Money(25_000));

        assertEquals(before.hashCode(), after.hashCode());
    }

    @Test
    void id가_다르면_이름과_가격이_같아도_다른_상품이다() {
        Product keyboard = new Product(1L, "키보드", PRICE);
        Product anotherKeyboard = new Product(2L, "키보드", PRICE);

        assertNotEquals(keyboard, anotherKeyboard);
    }

    @Test
    void 같은_상품은_HashSet에_하나만_들어간다() {
        Set<Product> products = new HashSet<>(List.of(
                new Product(1L, "키보드", new Money(30_000)),
                new Product(1L, "무선 키보드", new Money(25_000)),
                new Product(2L, "마우스", new Money(15_000))));

        assertEquals(2, products.size());
    }

    @Test
    void 상품은_null이나_다른_타입의_값과_같지_않다() {
        Product keyboard = new Product(1L, "키보드", PRICE);

        assertFalse(keyboard.equals(null));
        assertFalse(keyboard.equals("키보드"));
    }
}
