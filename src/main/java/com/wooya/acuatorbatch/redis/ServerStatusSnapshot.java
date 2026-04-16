package com.wooya.acuatorbatch.redis;

import com.wooya.acuatorbatch.actuator.ActuatorEndpointResult;
import com.wooya.acuatorbatch.actuator.ActuatorStatus;
import java.time.Instant;
import java.util.List;

public record ServerStatusSnapshot(
        String serverId,
        Instant collectedAt,
        ActuatorStatus status,
        List<ActuatorEndpointResult> endpointResults
) {
}
