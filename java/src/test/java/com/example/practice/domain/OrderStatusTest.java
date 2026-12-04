package com.example.practice.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// 2회 과제 테스트: 주문 상태 OrderStatus와 상태 변경 규칙 (과제 설명: docs/days/02-task.md)
// OrderStatus를 아직 만들지 않았다면 컴파일 에러가 나는 것이 정상이다.
//
// 상태 변경 규칙
//   CREATED(주문 접수) → PAID(결제 완료) → SHIPPING(배송 중) → DELIVERED(배송 완료)
//   CREATED, PAID → CANCELED(주문 취소)
//   이 밖의 변경은 모두 막는다.
class OrderStatusTest {

    @Test
    void 상태마다_화면에_보여_줄_이름이_있다() {
        assertEquals("주문 접수", OrderStatus.CREATED.getDescription());
        assertEquals("결제 완료", OrderStatus.PAID.getDescription());
        assertEquals("배송 중", OrderStatus.SHIPPING.getDescription());
        assertEquals("배송 완료", OrderStatus.DELIVERED.getDescription());
        assertEquals("주문 취소", OrderStatus.CANCELED.getDescription());
    }

    @Test
    void 주문은_접수_결제_배송_배송_완료_순서로_바꿀_수_있다() {
        assertCanChange(OrderStatus.CREATED, OrderStatus.PAID);
        assertCanChange(OrderStatus.PAID, OrderStatus.SHIPPING);
        assertCanChange(OrderStatus.SHIPPING, OrderStatus.DELIVERED);
    }

    @Test
    void 배송이_시작되기_전에는_취소할_수_있다() {
        assertCanChange(OrderStatus.CREATED, OrderStatus.CANCELED);
        assertCanChange(OrderStatus.PAID, OrderStatus.CANCELED);
    }

    @Test
    void 배송이_시작되면_취소할_수_없다() {
        assertCannotChange(OrderStatus.SHIPPING, OrderStatus.CANCELED);
    }

    @Test
    void 이전_단계로_되돌릴_수_없다() {
        assertCannotChange(OrderStatus.PAID, OrderStatus.CREATED);
        assertCannotChange(OrderStatus.SHIPPING, OrderStatus.CREATED);
        assertCannotChange(OrderStatus.SHIPPING, OrderStatus.PAID);
    }

    @Test
    void 단계를_건너뛸_수_없다() {
        assertCannotChange(OrderStatus.CREATED, OrderStatus.SHIPPING);
        assertCannotChange(OrderStatus.CREATED, OrderStatus.DELIVERED);
        assertCannotChange(OrderStatus.PAID, OrderStatus.DELIVERED);
    }

    @Test
    void 같은_상태로는_바꿀_수_없다() {
        for (OrderStatus status : OrderStatus.values()) {
            assertCannotChange(status, status);
        }
    }

    @Test
    void 배송이_끝난_주문은_상태를_바꿀_수_없다() {
        for (OrderStatus next : OrderStatus.values()) {
            assertCannotChange(OrderStatus.DELIVERED, next);
        }
    }

    @Test
    void 취소된_주문은_상태를_바꿀_수_없다() {
        for (OrderStatus next : OrderStatus.values()) {
            assertCannotChange(OrderStatus.CANCELED, next);
        }
    }

    // 바꿀 수 있는지 묻는 canChangeTo와 실제로 바꾸는 changeTo가 같은 답을 내는지 함께 확인한다.
    // 실패하면 메시지에 어떤 변경(예: SHIPPING → CANCELED)이었는지 나온다.
    private static void assertCanChange(OrderStatus current, OrderStatus next) {
        String change = current + " → " + next;

        assertTrue(current.canChangeTo(next), change);
        assertEquals(next, current.changeTo(next), change);
    }

    private static void assertCannotChange(OrderStatus current, OrderStatus next) {
        String change = current + " → " + next;

        assertFalse(current.canChangeTo(next), change);
        assertThrows(IllegalStateException.class, () -> current.changeTo(next), change);
    }
}
