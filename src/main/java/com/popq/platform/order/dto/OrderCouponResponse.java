package com.popq.platform.order.dto;

import com.popq.platform.order.entity.Order;
import com.popq.platform.order.entity.OrderItem;

public record OrderCouponResponse(
        String name,
        int discountAmount
) {

    public static OrderCouponResponse from(Order order) {

        if (order.getUserCoupon() == null) {
            return null;
        }

        int originalPrice = order.getOrderItems().stream()
                .mapToInt(OrderItem::getPrice)
                .sum();

        int discountAmount = originalPrice - order.getTotalPrice();

        return new OrderCouponResponse(
                order.getUserCoupon().getCoupon().getName(),
                discountAmount
        );
    }
}
