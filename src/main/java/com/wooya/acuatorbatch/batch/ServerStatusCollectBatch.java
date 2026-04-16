package com.wooya.acuatorbatch.batch;

import com.wooya.acuatorbatch.actuator.ActuatorCollector;
import com.wooya.acuatorbatch.redis.RedisStatusWriter;
import com.wooya.acuatorbatch.redis.ServerStatusSnapshot;
import com.wooya.acuatorbatch.redis.ServerStatusSnapshotMapper;
import com.wooya.acuatorbatch.server.ServerInfo;
import com.wooya.acuatorbatch.server.ServerReader;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import org.springframework.stereotype.Service;

@Service
public class ServerStatusCollectBatch {

    private final ServerReader serverReader;
    private final ActuatorCollector actuatorCollector;
    private final ServerStatusSnapshotMapper snapshotMapper;
    private final RedisStatusWriter redisStatusWriter;
    private final ExecutorService batchExecutorService;

    public ServerStatusCollectBatch(
            ServerReader serverReader,
            ActuatorCollector actuatorCollector,
            ServerStatusSnapshotMapper snapshotMapper,
            RedisStatusWriter redisStatusWriter,
            ExecutorService batchExecutorService
    ) {
        this.serverReader = serverReader;
        this.actuatorCollector = actuatorCollector;
        this.snapshotMapper = snapshotMapper;
        this.redisStatusWriter = redisStatusWriter;
        this.batchExecutorService = batchExecutorService;
    }

    public void execute() {
        // 서버별 수집 작업을 독립 태스크로 분리해서 병렬 실행한다.
        List<Future<ServerStatusSnapshot>> futures = serverReader.readTargets().stream()
                .map(this::newCollectTask)
                .map(batchExecutorService::submit)
                .toList();

        // Future 완료를 모두 기다린 뒤 한 번에 Redis에 적재한다.
        List<ServerStatusSnapshot> snapshots = futures.stream()
                .map(this::awaitResult)
                .toList();

        redisStatusWriter.writeAll(snapshots);
    }

    private Callable<ServerStatusSnapshot> newCollectTask(ServerInfo serverInfo) {
        return () -> snapshotMapper.map(actuatorCollector.collect(serverInfo));
    }

    private ServerStatusSnapshot awaitResult(Future<ServerStatusSnapshot> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Batch execution interrupted", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Failed to collect actuator status", exception.getCause());
        }
    }
}
