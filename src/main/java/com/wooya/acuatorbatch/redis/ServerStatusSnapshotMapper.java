package com.wooya.acuatorbatch.redis;

import com.wooya.acuatorbatch.actuator.ActuatorResult;
import org.springframework.stereotype.Component;

@Component
public class ServerStatusSnapshotMapper {

    public ServerStatusSnapshot map(ActuatorResult actuatorResult) {
        return new ServerStatusSnapshot(
                actuatorResult.serverInfo().serverId(),
                actuatorResult.collectedAt(),
                actuatorResult.status(),
                actuatorResult.endpointResults()
        );
    }
}
