package com.popq.platform.coupon.dto;

import com.popq.platform.coupon.entity.Coupon;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AdminCouponResponse {

    private Long couponId;
    private String name;
    private int discountAmount;
    private int stock;
    private LocalDateTime expiredAt;

    public static AdminCouponResponse from(Coupon coupon) {
        return AdminCouponResponse.builder()
                .couponId(coupon.getId())
                .name(coupon.getName())
                .discountAmount(coupon.getDiscountAmount())
                .stock(coupon.getStock())
                .expiredAt(coupon.getExpiredAt())
                .build();
    }
}