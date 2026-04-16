package com.wooya.acuatorbatch.actuator;

import com.wooya.acuatorbatch.server.ServerInfo;
import java.time.Instant;
import java.util.List;

public record ActuatorResult(
        ServerInfo serverInfo,
        Instant collectedAt,
        ActuatorStatus status,
        List<ActuatorEndpointResult> endpointResults
) {
}
