package com.popq.platform.order.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.popq.platform.order.entity.Order;
import com.popq.platform.order.entity.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public record OrderDetailResponse(
        Long orderId,
        int totalPrice,
        OrderStatus orderStatus,
        LocalDateTime orderedAt,
        LocalDateTime paymentAt,
        LocalDateTime expiresAt,
        List<OrderItemResponse> items,

        @JsonInclude(JsonInclude.Include.ALWAYS) // 전역 Jackson 설정에서 null 필드를 제외하고 있더라도 coupon: null을 반환하도록 명시
        OrderCouponResponse coupon
) {

    public static OrderDetailResponse from(Order order) {
        List<OrderItemResponse> items = order.getOrderItems().stream()
                .map(OrderItemResponse::from)
                .toList();

        return new OrderDetailResponse(
                order.getOrderId(),
                order.getTotalPrice(),
                order.getOrderStatus(),
                order.getOrderedAt(),
                order.getPaymentAt(),
                order.getExpiresAt(),
                items,
                OrderCouponResponse.from(order)
        );
    }
}