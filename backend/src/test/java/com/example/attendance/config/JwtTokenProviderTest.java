package com.example.attendance.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(
                "test-secret-key-for-unit-tests-only-32bytes!!",
                3600000L
        );
    }

    @Test
    @DisplayName("有効なトークンを生成し、ユーザー情報を取得できる")
    void generateToken_validInput_canExtractClaims() {
        String token = jwtTokenProvider.generateToken(1L, "test@example.com", "EMPLOYEE", 10L);

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getEmployeeId(token)).isEqualTo(1L);
        assertThat(jwtTokenProvider.getRole(token)).isEqualTo("EMPLOYEE");
        assertThat(jwtTokenProvider.getCompanyId(token)).isEqualTo(10L);
    }

    @Test
    @DisplayName("不正なトークンはバリデーション失敗する")
    void validateToken_invalidToken_returnsFalse() {
        assertThat(jwtTokenProvider.validateToken("invalid-token")).isFalse();
    }

    @Test
    @DisplayName("期限切れトークンはバリデーション失敗する")
    void validateToken_expiredToken_returnsFalse() {
        var expiredProvider = new JwtTokenProvider(
                "test-secret-key-for-unit-tests-only-32bytes!!",
                -1000L
        );
        String token = expiredProvider.generateToken(1L, "test@example.com", "EMPLOYEE", 10L);

        assertThat(jwtTokenProvider.validateToken(token)).isFalse();
    }
}
