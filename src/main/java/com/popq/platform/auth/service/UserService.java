package com.popq.platform.auth.service;

import com.popq.platform.auth.config.JwtTokenProvider;
import com.popq.platform.auth.dto.LoginRequest;
import com.popq.platform.auth.dto.MemberInfoResponse;
import com.popq.platform.auth.dto.MemberUpdateRequest;
import com.popq.platform.auth.dto.SignupRequest;
import com.popq.platform.auth.entity.Role;
import com.popq.platform.auth.entity.User;
import com.popq.platform.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public void signup(SignupRequest requestDto) {
        String username = requestDto.getUsername();

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 아이디입니다.");
        }

        String encodedPassword = passwordEncoder.encode(requestDto.getPassword());

        User user = User.builder()
                .username(username)
                .password(encodedPassword)
                .name(requestDto.getName())
                .phone(requestDto.getPhone())
                .role(Role.USER)
                .build();

        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public String login(LoginRequest requestDto) {
        User user = userRepository.findByUsername(requestDto.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 이메일(아이디)입니다."));

        if (user.getStatus() == User.UserStatus.WITHDRAWN) {
            throw new IllegalArgumentException("탈퇴한 회원입니다.");
        }

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        String roleName = (user.getRole() != null) ? user.getRole().name() : Role.USER.name();

        return jwtTokenProvider.createToken(user.getUsername(), roleName);
    }

    @Transactional(readOnly = true)
    public Page<MemberInfoResponse> getAllMembers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(MemberInfoResponse::from);
    }

    @Transactional(readOnly = true)
    public MemberInfoResponse getMyInfo(String email) {
        User user = userRepository.findByUsername(email)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));

        return MemberInfoResponse.from(user);
    }

    @Transactional
    public MemberInfoResponse updateMyInfo(String email, MemberUpdateRequest requestDto) {
        User user = userRepository.findByUsername(email)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));

        user.updateMemberInfo(requestDto.getName(), requestDto.getPhone());

        if (requestDto.getPassword() != null && !requestDto.getPassword().isBlank()) {
            String encodedPassword = passwordEncoder.encode(requestDto.getPassword());
            user.updatePassword(encodedPassword);
        }

        return MemberInfoResponse.from(user);
    }

    // 회원탈퇴 로직 (Soft Delete)
    @Transactional
    public void withdraw(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));

        if (user.getStatus() == User.UserStatus.WITHDRAWN) {
            throw new IllegalArgumentException("이미 탈퇴 처리된 회원입니다.");
        }

        user.withdraw();


    }

    // 30일 경과 탈퇴 회원 개인정보 마스킹
    @Transactional
    public void anonymizeWithdrawnUser(User user) {
        if (user.getStatus() != User.UserStatus.WITHDRAWN) {
            return;
        }
        String maskedEmail = "withdrawn_" + user.getId() + "_" + UUID.randomUUID().toString().substring(0, 8) + "@deleted.local";
        String randomPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());


        user.anonymizePersonalInfo(maskedEmail, "탈퇴회원", "000-0000-0000", randomPasswordHash);
    }
}