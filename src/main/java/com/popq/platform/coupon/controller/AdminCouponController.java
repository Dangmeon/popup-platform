package com.popq.platform.coupon.controller;

import com.popq.platform.coupon.dto.AdminCouponResponse;
import com.popq.platform.coupon.dto.CouponCreateRequest;
import com.popq.platform.coupon.dto.AdminCouponResponse;
import com.popq.platform.coupon.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 관리자 쿠폰 API (ADMIN만 접근, SecurityConfig에서 제한)
@RestController
@RequestMapping("/api/admin/coupons")
@RequiredArgsConstructor
public class AdminCouponController {

    private final CouponService couponService;

    // 관리자 쿠폰 생성 API
    @PostMapping
    public ResponseEntity<String> createCoupon(@RequestBody CouponCreateRequest requestDto) {
        couponService.createCoupon(requestDto);
        return ResponseEntity.ok("쿠폰이 성공적으로 생성되었습니다.");
    }

    // 관리자 쿠폰 목록 조회 API
    @GetMapping
    public ResponseEntity<List<AdminCouponResponse>> getAllCoupons() {
        return ResponseEntity.ok(couponService.getAllCoupons());
    }

    // 관리자 전체 회원 쿠폰 일괄 지급 API
    @PostMapping("/{couponId}/issue-all")
    public ResponseEntity<String> issueCouponToAllUsers(@PathVariable Long couponId) {
        int issuedCount = couponService.issueCouponToAllUsers(couponId);
        return ResponseEntity.ok(issuedCount + "명에게 쿠폰이 발급되었습니다.");
    }
}