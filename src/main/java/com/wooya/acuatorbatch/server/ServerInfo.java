package com.wooya.acuatorbatch.server;

import java.util.Objects;

public record ServerInfo(
        String serverId,
        String serverUrl,
        int serverPort
) {

    public ServerInfo {
        Objects.requireNonNull(serverId, "serverId must not be null");
        Objects.requireNonNull(serverUrl, "serverUrl must not be null");
    }
}
