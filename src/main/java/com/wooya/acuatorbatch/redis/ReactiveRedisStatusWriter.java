package com.wooya.acuatorbatch.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wooya.acuatorbatch.common.BatchException;
import com.wooya.acuatorbatch.config.ActuatorProperties;
import java.time.Duration;
import java.util.List;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ReactiveRedisStatusWriter implements RedisStatusWriter {

    private static final Duration SNAPSHOT_TTL = Duration.ofMinutes(5);

    private final ReactiveStringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final ActuatorProperties actuatorProperties;

    public ReactiveRedisStatusWriter(
            ReactiveStringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            ActuatorProperties actuatorProperties
    ) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.actuatorProperties = actuatorProperties;
    }

    @Override
    public void writeAll(List<ServerStatusSnapshot> snapshots) {
        // 서버별 최신 상태를 개별 key로 저장하고, 최신순 조회용 인덱스를 함께 갱신한다.
        Flux.fromIterable(snapshots)
                .flatMap(this::writeSnapshot)
                .then()
                .block();
    }

    private Mono<Void> writeSnapshot(ServerStatusSnapshot snapshot) {
        String key = snapshotKey(snapshot.serverId());
        String value = toJson(snapshot);

        return redisTemplate.opsForValue()
                .set(key, value, SNAPSHOT_TTL)
                // 다른 서버가 최신 상태를 시간순으로 읽을 수 있도록 ZSET 인덱스를 유지한다.
                .then(redisTemplate.opsForZSet()
                        .add(actuatorProperties.latestKey(), snapshot.serverId(), snapshot.collectedAt().toEpochMilli()))
                .then();
    }

    private String snapshotKey(String serverId) {
        return "server:status:" + serverId;
    }

    private String toJson(ServerStatusSnapshot snapshot) {
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException exception) {
            throw new BatchException("Failed to serialize server status snapshot", exception);
        }
    }
}
