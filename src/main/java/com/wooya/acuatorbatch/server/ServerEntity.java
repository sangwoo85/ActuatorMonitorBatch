package com.wooya.acuatorbatch.server;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Server")
public class ServerEntity {

    @Id
    @Column(name = "serverId", nullable = false, length = 100)
    private String serverId;

    @Column(name = "serverUrl", nullable = false, length = 500)
    private String serverUrl;

    @Column(name = "serverPort", nullable = false)
    private int serverPort;

    protected ServerEntity() {
    }

    public String getServerId() {
        return serverId;
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public int getServerPort() {
        return serverPort;
    }
}
