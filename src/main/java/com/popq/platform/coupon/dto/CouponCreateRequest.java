package com.popq.platform.coupon.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class CouponCreateRequest {

    @NotBlank(message = "쿠폰 이름은 필수 입력 값입니다.")
    private String name;          // 쿠폰 이름

    @Positive(message = "할인 금액은 0보다 커야 합니다.")
    private int discountAmount;   // 할인 금액

    @Positive(message = "발급 가능 수량은 0보다 커야 합니다.")
    private int stock;            // 발급 가능 수량

    @Future(message = "만료 일시는 현재 시각 이후여야 합니다.")
    private LocalDateTime expiredAt; // 쿠폰 만료 일시
}