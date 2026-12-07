package com.popq.platform.coupon.service;

import com.popq.platform.auth.entity.User;
import com.popq.platform.auth.repository.UserRepository;
import com.popq.platform.coupon.dto.AdminCouponResponse;
import com.popq.platform.coupon.dto.CouponCreateRequest;
import com.popq.platform.coupon.dto.UserCouponResponse;
import com.popq.platform.coupon.entity.Coupon;
import com.popq.platform.coupon.entity.UserCoupon;
import com.popq.platform.coupon.repository.CouponRepository;
import com.popq.platform.coupon.repository.UserCouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final UserCouponRepository userCouponRepository;
    private final UserRepository userRepository;

    // 관리자 쿠폰 생성
    @Transactional
    public Long createCoupon(CouponCreateRequest requestDto) {
        validateCouponCreateRequest(requestDto);

        Coupon coupon = Coupon.builder()
                .name(requestDto.getName().trim())
                .discountAmount(requestDto.getDiscountAmount())
                .stock(requestDto.getStock())
                .expiredAt(requestDto.getExpiredAt())
                .build();

        return couponRepository.save(coupon).getId();
    }

    // 관리자 쿠폰 목록 조회
    @Transactional(readOnly = true)
    public List<AdminCouponResponse> getAllCoupons() {
        return couponRepository.findAll().stream()
                .map(AdminCouponResponse::from)
                .toList();
    }

    // 사용자 발급 가능 쿠폰 목록 조회
    @Transactional(readOnly = true)
    public List<AdminCouponResponse> getAvailableCoupons() {
        return couponRepository.findAvailableCoupons(LocalDateTime.now()).stream()
                .map(AdminCouponResponse::from)
                .toList();
    }

    // 사용자 쿠폰 발급
    @Transactional
    public void issueCoupon(String username, Long couponId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));

        // 재고 차감과 중복 확인이 동시에 일어나지 않도록 쿠폰 행을 잠그고 조회
        Coupon coupon = couponRepository.findByIdForUpdate(couponId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 쿠폰입니다."));

        if (coupon.isExpired()) {
            throw new IllegalArgumentException("만료된 쿠폰입니다.");
        }

        // 중복 발급 방어
        if (userCouponRepository.existsByUserAndCoupon(user, coupon)) {
            throw new IllegalArgumentException("이미 발급받은 쿠폰입니다.");
        }

        // 재고 차감
        coupon.decreaseStock();

        // 발급 내역 저장
        UserCoupon userCoupon = UserCoupon.builder()
                .user(user)
                .coupon(coupon)
                .build();

        userCouponRepository.save(userCoupon);
    }

    // 관리자 전체 회원 쿠폰 일괄 지급
    @Transactional
    public int issueCouponToAllUsers(Long couponId) {
        Coupon coupon = couponRepository.findByIdForUpdate(couponId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 쿠폰입니다."));

        if (coupon.isExpired()) {
            throw new IllegalArgumentException("만료된 쿠폰입니다.");
        }

        List<User> users = userRepository.findAll();
        int issuedCount = 0;

        for (User user : users) {
            if (userCouponRepository.existsByUserAndCoupon(user, coupon)) {
                continue;
            }
            coupon.decreaseStock();
            userCouponRepository.save(UserCoupon.builder()
                    .user(user)
                    .coupon(coupon)
                    .build());
            issuedCount++;
        }

        return issuedCount;
    }

    // 내 쿠폰 목록 조회 (마이페이지)
    @Transactional(readOnly = true)
    public List<UserCouponResponse> getMyCoupons(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));

        return userCouponRepository.findAllByUserWithCoupon(user).stream()
                .map(UserCouponResponse::from)
                .toList();
    }

    // 주문 적용
    @Transactional(readOnly = true)
    public int calculateDiscountedPrice(String username, Long userCouponId, int totalPrice) {
        UserCoupon userCoupon = validateAndGetUserCoupon(username, userCouponId);

        int discountedPrice = totalPrice - userCoupon.getCoupon().getDiscountAmount();
        return Math.max(0, discountedPrice);
    }

    // 결제 성공 시 호출
    @Transactional
    public void useCoupon(String username, Long userCouponId) {
        UserCoupon userCoupon = validateAndGetUserCoupon(username, userCouponId);
        userCoupon.markAsUsed();
    }

    // 주문 취소 시 쿠폰 사용 복구
    @Transactional
    public void cancelUseCoupon(String username, Long userCouponId) {
        UserCoupon userCoupon = userCouponRepository.findById(userCouponId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 발급 쿠폰입니다."));

        if (!userCoupon.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("본인 소유의 쿠폰이 아닙니다.");
        }

        userCoupon.cancelUse();
    }

    // 공통 검증 로직
    private UserCoupon validateAndGetUserCoupon(String username, Long userCouponId) {
        UserCoupon userCoupon = userCouponRepository.findById(userCouponId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 발급 쿠폰입니다."));

        if (!userCoupon.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("본인 소유의 쿠폰이 아닙니다.");
        }

        if (userCoupon.isUsed()) {
            throw new IllegalArgumentException("이미 사용한 쿠폰입니다.");
        }

        LocalDateTime expiredAt = userCoupon.getCoupon().getExpiredAt();
        if (expiredAt != null && LocalDateTime.now().isAfter(expiredAt)) {
            throw new IllegalArgumentException("만료된 쿠폰입니다.");
        }

        return userCoupon;
    }

    private void validateCouponCreateRequest(CouponCreateRequest requestDto) {
        if (requestDto.getName() == null || requestDto.getName().isBlank()) {
            throw new IllegalArgumentException("쿠폰 이름은 필수 입력 값입니다.");
        }
        if (requestDto.getDiscountAmount() <= 0) {
            throw new IllegalArgumentException("할인 금액은 0보다 커야 합니다.");
        }
        if (requestDto.getStock() <= 0) {
            throw new IllegalArgumentException("발급 가능 수량은 0보다 커야 합니다.");
        }
        if (requestDto.getExpiredAt() != null && !requestDto.getExpiredAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("만료 일시는 현재 시각 이후여야 합니다.");
        }
    }

    @Transactional(readOnly = true)
    public UserCoupon getValidUserCoupon(
            String username,
            Long userCouponId
    ) {
        return validateAndGetUserCoupon(username, userCouponId);
    }
}