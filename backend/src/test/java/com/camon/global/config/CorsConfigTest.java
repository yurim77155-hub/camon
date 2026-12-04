package com.camon.global.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.camon.domain.room.config.RoomProperties;
import org.junit.jupiter.api.Test;

class CorsConfigTest {

    private static final String DEPLOY_ORIGIN = "https://camon.tail1ec1d2.ts.net";

    // REST가 허용하는데 WS가 막는 오리진이 생기면, 상태 변경 요청은 전부 성공하면서 전파만
    // 조용히 끊긴다(게임은 시작됐는데 화면이 안 넘어감). 두 설정이 같은 목록을 쓰는지 고정한다.
    @Test
    void restAndWebSocketShareTheSameAllowedOrigins() {
        RoomProperties roomProperties = mock(RoomProperties.class);
        when(roomProperties.frontendBaseUrl()).thenReturn(DEPLOY_ORIGIN);

        var configurationSource = new CorsConfig()
            .corsConfigurationSource(roomProperties, true);
        var patterns = configurationSource
            .getCorsConfigurations()
            .get("/**")
            .getAllowedOriginPatterns();

        assertThat(patterns)
            .isEqualTo(AllowedOrigins.withDeployOrigin(DEPLOY_ORIGIN, true));
    }

    // LAN IP로 접속하는 경우(폰 카메라 테스트 등)가 실제 사용 방식이라 반드시 포함돼야 한다.
    @Test
    void allowsLanIpOriginOnTheViteDevPort() {
        assertThat(AllowedOrigins.withDeployOrigin(DEPLOY_ORIGIN, true))
            .contains("http://*:5173", "http://localhost:*", DEPLOY_ORIGIN);
    }

    // 공개 배포에서는 호스트를 통째로 허용하는 개발 패턴이 남으면 안 된다 — 누구든 자기 페이지를
    // 5173 포트로 띄우면 http://*:5173에 걸려 이 API를 부를 수 있다.
    @Test
    void dropsLocalDevPatternsWhenDisabled() {
        assertThat(AllowedOrigins.withDeployOrigin(DEPLOY_ORIGIN, false))
            .containsExactly(DEPLOY_ORIGIN);
    }
}
