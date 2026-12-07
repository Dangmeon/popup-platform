package com.popq.platform.auth.scheduler;

import com.popq.platform.auth.entity.User;
import com.popq.platform.auth.repository.UserRepository;
import com.popq.platform.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserDeleteScheduler {

    private final UserRepository userRepository;
    private final UserService userService;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void cleanupExpiredWithdrawnUsers() {
        LocalDateTime targetDate = LocalDateTime.now().minusDays(30);

        List<User> expiredUsers = userRepository.findExpiredUsers(User.UserStatus.WITHDRAWN, targetDate);

        if (!expiredUsers.isEmpty()) {
            for (User user : expiredUsers) {
                userService.anonymizeWithdrawnUser(user);
            }
            log.info("[회원 정리 스케줄러] 유예 기간이 지난 탈퇴 회원 {}명의 개인정보를 마스킹 처리했습니다.", expiredUsers.size());
        } else {
            log.info("[회원 정리 스케줄러] 조건에 맞는 유예 만료 회원이 없습니다. (대상 0명)");
        }
    }
}