package com.wooya.acuatorbatch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "batch.actuator")
public record ActuatorProperties(
        int connectTimeoutMillis,
        int responseTimeoutMillis,
        String latestKey
) {
}
