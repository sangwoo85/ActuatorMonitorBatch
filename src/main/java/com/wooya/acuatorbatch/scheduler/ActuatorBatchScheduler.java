package com.wooya.acuatorbatch.scheduler;

import com.wooya.acuatorbatch.batch.ServerStatusCollectBatch;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ActuatorBatchScheduler {

    private static final Logger log = LoggerFactory.getLogger(ActuatorBatchScheduler.class);

    private final ServerStatusCollectBatch serverStatusCollectBatch;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public ActuatorBatchScheduler(ServerStatusCollectBatch serverStatusCollectBatch) {
        this.serverStatusCollectBatch = serverStatusCollectBatch;
    }

    @Scheduled(fixedDelayString = "${batch.polling.fixed-delay-millis:5000}")
    public void schedule() {
        // 단일 인스턴스 기준으로 이전 배치가 끝나지 않았으면 이번 실행은 건너뛴다.
        if (!running.compareAndSet(false, true)) {
            log.warn("Previous batch is still running. skipping current schedule.");
            return;
        }

        try {
            serverStatusCollectBatch.execute();
        } finally {
            running.set(false);
        }
    }
}
