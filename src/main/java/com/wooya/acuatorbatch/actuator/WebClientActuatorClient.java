package com.wooya.acuatorbatch.actuator;

import com.wooya.acuatorbatch.server.ServerInfo;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class WebClientActuatorClient implements ActuatorClient {

    private final WebClient actuatorWebClient;

    public WebClientActuatorClient(WebClient actuatorWebClient) {
        this.actuatorWebClient = actuatorWebClient;
    }

    @Override
    public List<ActuatorEndpointResult> fetch(ServerInfo serverInfo) {
        // 한 서버 안에서는 필요한 actuator endpoint를 동시에 조회한다.
        return Flux.fromIterable(Arrays.asList(ActuatorEndpointType.values()))
                .flatMap(endpointType -> requestEndpoint(serverInfo, endpointType), ActuatorEndpointType.values().length)
                .collectList()
                .blockOptional()
                .orElse(List.of());
    }

    private Mono<ActuatorEndpointResult> requestEndpoint(ServerInfo serverInfo, ActuatorEndpointType endpointType) {
        String baseUrl = buildBaseUrl(serverInfo);
        String path = endpointPath(endpointType);
        Instant startedAt = Instant.now();

        // endpoint 단위 실패는 전체 배치를 끊지 않고 결과 객체로 흡수한다.
        return actuatorWebClient.get()
                .uri(baseUrl + path)
                .exchangeToMono(response -> response.bodyToMono(String.class)
                        .defaultIfEmpty("")
                        .map(body -> toSuccessResult(endpointType, response.statusCode(), body, startedAt)))
                .onErrorResume(exception -> Mono.just(new ActuatorEndpointResult(
                        endpointType,
                        false,
                        0,
                        null,
                        exception.getMessage(),
                        Duration.between(startedAt, Instant.now())
                )));
    }

    private ActuatorEndpointResult toSuccessResult(
            ActuatorEndpointType endpointType,
            HttpStatusCode statusCode,
            String body,
            Instant startedAt
    ) {
        boolean success = statusCode.is2xxSuccessful();
        return new ActuatorEndpointResult(
                endpointType,
                success,
                statusCode.value(),
                body,
                success ? null : body,
                Duration.between(startedAt, Instant.now())
        );
    }

    private String buildBaseUrl(ServerInfo serverInfo) {
        String serverUrl = serverInfo.serverUrl();
        if (serverUrl.endsWith("/")) {
            serverUrl = serverUrl.substring(0, serverUrl.length() - 1);
        }
        return serverUrl + ":" + serverInfo.serverPort();
    }

    private String endpointPath(ActuatorEndpointType endpointType) {
        // 외부 저장 구조를 단순하게 유지하기 위해 수집 대상 endpoint를 고정한다.
        return switch (endpointType) {
            case LIVENESS -> "/actuator/health/liveness";
            case HEALTH -> "/actuator/health";
            case MEMORY -> "/actuator/metrics/jvm.memory.used";
            case TRAFFIC -> "/actuator/metrics/http.server.requests";
        };
    }
}
