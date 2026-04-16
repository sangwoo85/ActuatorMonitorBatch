package com.wooya.acuatorbatch.actuator;

import java.time.Duration;

public record ActuatorEndpointResult(
        ActuatorEndpointType endpointType,
        boolean success,
        int statusCode,
        String payload,
        String errorMessage,
        Duration latency
) {
}
