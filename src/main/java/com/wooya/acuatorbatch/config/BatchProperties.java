package com.wooya.acuatorbatch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "batch")
public record BatchProperties(
        Polling polling
) {

    public record Polling(
            long fixedDelayMillis,
            int maxConcurrency
    ) {
    }
}
